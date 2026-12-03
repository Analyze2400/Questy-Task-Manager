package com.austin.taskdashboard.ui;

import com.austin.taskdashboard.data.TaskRepository;
import com.austin.taskdashboard.logic.BountyProgressService;
import com.austin.taskdashboard.logic.CurrencyCalculator;
import com.austin.taskdashboard.model.Task;
import com.austin.taskdashboard.ui.dialogs.EditTaskDialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.sql.SQLException;
import java.util.List;
import java.util.Random;

public class TaskListView extends VBox {

    private static final double HGAP = 14;
    private static final double VGAP = 14;
    private static final double CONTAINER_PADDING = 20;
    private static final double MIN_CARD_SIZE = 60;

    private final TaskRepository taskRepository;
    private final CurrencyCalculator currencyCalculator;
    private final BountyProgressService bountyProgressService;
    private final Runnable onTaskCompleted;
    private final FlowPane taskContainer;
    private final Random random = new Random();

    private int currentTaskCount = 0;
    private double availableWidth = 300;
    private double availableHeight = 300;

    public TaskListView(TaskRepository taskRepository, CurrencyCalculator currencyCalculator,
                        BountyProgressService bountyProgressService, Runnable onTaskCompleted) {
        this.taskRepository = taskRepository;
        this.currencyCalculator = currencyCalculator;
        this.bountyProgressService = bountyProgressService;
        this.onTaskCompleted = onTaskCompleted;

        setSpacing(8);

        taskContainer = new FlowPane();
        taskContainer.setHgap(HGAP);
        taskContainer.setVgap(VGAP);
        taskContainer.setPadding(new Insets(10));

        VBox.setVgrow(taskContainer, Priority.ALWAYS);
        getChildren().add(taskContainer);

        refresh();
    }

    /**
     * Called by MainWindow with the task area's actual allotted size,
     * derived directly from the window's dimensions — never from this
     * view's own container, which avoids the card-size-affects-container
     * -size-affects-card-size feedback loop entirely.
     */
    public void setAvailableSize(double width, double height) {
        this.availableWidth = width;
        this.availableHeight = height;
        relayoutCards();
    }

    public void refresh() {
        taskContainer.getChildren().clear();

        try {
            List<Task> incomplete = taskRepository.findIncomplete();
            currentTaskCount = incomplete.size();

            if (incomplete.isEmpty()) {
                taskContainer.getChildren().add(new Label("Nothing on the board — nice work."));
                return;
            }

            for (Task task : incomplete) {
                taskContainer.getChildren().add(buildTaskCard(task));
            }

            relayoutCards();
        } catch (SQLException e) {
            taskContainer.getChildren().add(new Label("Couldn't load tasks."));
            e.printStackTrace();
        }
    }

    private void relayoutCards() {
        if (currentTaskCount == 0) {
            return;
        }

        double usableWidth = availableWidth - CONTAINER_PADDING;
        double usableHeight = availableHeight - CONTAINER_PADDING;

        taskContainer.setPrefSize(availableWidth, availableHeight);
        taskContainer.setMaxSize(availableWidth, availableHeight);
        taskContainer.setClip(new Rectangle(availableWidth, availableHeight));
        taskContainer.setPrefWrapLength(usableWidth);

        if (usableWidth <= 0 || usableHeight <= 0) {
            return;
        }

        double bestSize = 0;

        for (int cols = 1; cols <= currentTaskCount; cols++) {
            int rows = (int) Math.ceil((double) currentTaskCount / cols);

            double totalHGaps = HGAP * (cols - 1);
            double totalVGaps = VGAP * (rows - 1);

            double widthBasedSize = (usableWidth - totalHGaps) / cols - 4;
            double heightBasedSize = (usableHeight - totalVGaps) / rows - 4;

            double size = Math.min(widthBasedSize, heightBasedSize);

            if (size > bestSize) {
                bestSize = size;
            }
        }

        double finalSize = Math.max(MIN_CARD_SIZE, bestSize);

        for (var node : taskContainer.getChildren()) {
            if (node instanceof StackPane cardStack && !cardStack.getChildren().isEmpty()) {
                if (cardStack.getChildren().get(0) instanceof VBox card) {
                    card.setPrefSize(finalSize, finalSize);
                    card.setMaxSize(finalSize, finalSize);
                    card.setClip(new Rectangle(finalSize, finalSize));
                }
            }
        }
    }

    private StackPane buildTaskCard(Task task) {
        VBox card = new VBox(4);
        card.getStyleClass().add("sticky-note");

        double angle = (random.nextDouble() * 6) - 3;
        card.setRotate(angle);

        Label title = new Label(task.getTitle());
        title.setWrapText(true);
        title.getStyleClass().add("sticky-note-title");

        Label details = new Label(
                task.getDifficulty() + " · " + task.getType() + " · " + task.getPriority()
        );
        details.setWrapText(true);
        details.getStyleClass().add("sticky-note-detail");

        CheckBox checkBox = new CheckBox("Done");
        checkBox.getStyleClass().add("sticky-note-checkbox");
        checkBox.setOnAction(event -> {
            if (checkBox.isSelected()) {
                completeTask(task);
            }
        });

        card.getChildren().addAll(title, details, checkBox);

        Label editIcon = new Label("\u270E");
        editIcon.getStyleClass().add("edit-icon");
        editIcon.setVisible(false);
        editIcon.setOnMouseClicked(event -> {
            EditTaskDialog dialog = new EditTaskDialog(task, () -> {
                try {
                    taskRepository.delete(task.getId());
                    refresh();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });
            dialog.showAndWait().ifPresent(updatedTask -> {
                try {
                    taskRepository.update(updatedTask);
                    refresh();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });
        });

        StackPane cardStack = new StackPane(card, editIcon);
        StackPane.setAlignment(editIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(editIcon, new Insets(4, 6, 0, 0));

        cardStack.hoverProperty().addListener((obs, wasHovering, isHovering) -> editIcon.setVisible(isHovering));

        return cardStack;
    }

    private void completeTask(Task task) {
        try {
            task.markComplete();
            int earned = currencyCalculator.calculate(task);
            taskRepository.completeTask(task, earned);
            bountyProgressService.recordTaskCompletion(task, earned);
            refresh();
            if (onTaskCompleted != null) {
                onTaskCompleted.run();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}