package com.austin.taskdashboard.ui;

import com.austin.taskdashboard.data.BountyRepository;
import com.austin.taskdashboard.data.CurrencyRepository;
import com.austin.taskdashboard.data.PantryRepository;
import com.austin.taskdashboard.data.RewardRepository;
import com.austin.taskdashboard.data.TaskRepository;
import com.austin.taskdashboard.logic.BountyProgressService;
import com.austin.taskdashboard.logic.CurrencyCalculator;
import com.austin.taskdashboard.logic.RedemptionService;
import com.austin.taskdashboard.ui.dialogs.AddRewardDialog;
import com.austin.taskdashboard.ui.dialogs.AddTaskDialog;
import com.austin.taskdashboard.ui.dialogs.HistoryDialog;

import javafx.scene.Scene;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.RowConstraints;

import java.sql.SQLException;

public class MainWindow extends GridPane {

    private final TaskRepository taskRepository = new TaskRepository();
    private final CurrencyCalculator currencyCalculator = new CurrencyCalculator();
    private final RewardRepository rewardRepository = new RewardRepository();
    private final BountyRepository bountyRepository = new BountyRepository();
    private final CurrencyRepository currencyRepository = new CurrencyRepository();
    private final PantryRepository pantryRepository = new PantryRepository();
    private final RedemptionService redemptionService = new RedemptionService(rewardRepository, bountyRepository);
    private final BountyProgressService bountyProgressService = new BountyProgressService(bountyRepository);

    private TaskListView taskListView;
    private RewardShelfView rewardShelfView;
    private BountyView bountyView;
    private StatusBarView statusBarView;

    public MainWindow() {
        setPadding(new Insets(20));
        setHgap(12);
        setVgap(16);

        setupColumnConstraints();
        setupRowConstraints();

        add(new ClockView(), 0, 0, 2, 1);

        rewardShelfView = new RewardShelfView(rewardRepository, redemptionService, this::refreshSharedState);
        add(rewardShelfView, 0, 1);

        bountyView = new BountyView(bountyRepository, redemptionService, this::refreshSharedState);
        add(bountyView, 1, 1);

        taskListView = new TaskListView(taskRepository, currencyCalculator, bountyProgressService, this::refreshSharedState);
        add(taskListView, 0, 2, 2, 1);

        add(buildCountertopSection(), 0, 3, 2, 1);

        statusBarView = new StatusBarView(currencyRepository, pantryRepository);
        add(statusBarView, 0, 4, 2, 1);
    }

    public void bindToSceneSize(Scene scene) {
        scene.widthProperty().addListener((obs, oldVal, newVal) -> updateTaskAreaSize(scene));
        scene.heightProperty().addListener((obs, oldVal, newVal) -> updateTaskAreaSize(scene));
        updateTaskAreaSize(scene);
    }

    private void updateTaskAreaSize(Scene scene) {
        double outerPaddingTotal = 40;
        double vgapTotal = 16 * 4;
        double wallRowFraction = 0.44;

        double width = scene.getWidth() - outerPaddingTotal;
        double height = (scene.getHeight() - outerPaddingTotal - vgapTotal) * wallRowFraction;

        System.out.println("updateTaskAreaSize: sceneW=" + scene.getWidth() + " sceneH=" + scene.getHeight() + " computedW=" + width + " computedH=" + height);

        taskListView.setAvailableSize(width, height);
    }

    private void refreshSharedState() {
        taskListView.refresh();
        rewardShelfView.refresh();
        bountyView.refresh();
        statusBarView.refresh();
    }

    private void setupColumnConstraints() {
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setMinWidth(0);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setMinWidth(0);
        getColumnConstraints().addAll(col1, col2);
    }

    private void setupRowConstraints() {
        RowConstraints clockRow = new RowConstraints();
        clockRow.setPercentHeight(10);
        clockRow.setMinHeight(0);

        RowConstraints shelfRow = new RowConstraints();
        shelfRow.setPercentHeight(20);
        shelfRow.setMinHeight(0);

        RowConstraints wallRow = new RowConstraints();
        wallRow.setPercentHeight(44);
        wallRow.setMinHeight(0);

        RowConstraints countertopRow = new RowConstraints();
        countertopRow.setPercentHeight(16);
        countertopRow.setMinHeight(0);

        RowConstraints statusRow = new RowConstraints();
        statusRow.setPercentHeight(10);
        statusRow.setMinHeight(0);

        getRowConstraints().addAll(clockRow, shelfRow, wallRow, countertopRow, statusRow);
    }

    private HBox buildCountertopSection() {
        HBox section = new HBox(16);
        section.setAlignment(Pos.CENTER);

        Button createTaskBook = new Button("Create Task");
        createTaskBook.setOnAction(event -> {
            AddTaskDialog dialog = new AddTaskDialog();
            dialog.showAndWait().ifPresent(task -> {
                try {
                    taskRepository.create(task);
                    taskListView.refresh();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });
        });

        Button createRewardBook = new Button("Create Reward");
        createRewardBook.setOnAction(event -> {
            AddRewardDialog dialog = new AddRewardDialog();
            dialog.showAndWait().ifPresent(reward -> {
                try {
                    rewardRepository.create(reward);
                    rewardShelfView.refresh();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });
        });

        Button historyBook = new Button("History");
        historyBook.setOnAction(event -> new HistoryDialog(taskRepository).showAndWait());

        section.getChildren().addAll(createTaskBook, createRewardBook, historyBook);
        return section;
    }
}