package com.austin.taskdashboard.ui.dialogs;

import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.Task;
import com.austin.taskdashboard.model.TaskType;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class EditTaskDialog extends Dialog<Task> {

    private final Task task;
    private final TextField titleField;
    private final ComboBox<Difficulty> difficultyBox;
    private final ComboBox<Priority> priorityBox;
    private final ComboBox<TaskType> typeBox;
    private final DatePicker dueDatePicker;

    public EditTaskDialog(Task task, Runnable onDelete) {
        this.task = task;

        setTitle("Edit quest");
        setHeaderText("Edit task");

        ButtonType deleteButtonType = new ButtonType("Delete", ButtonBar.ButtonData.LEFT);
        getDialogPane().getButtonTypes().addAll(deleteButtonType, ButtonType.CANCEL, ButtonType.OK);

        titleField = new TextField(task.getTitle());

        difficultyBox = new ComboBox<>();
        difficultyBox.getItems().addAll(Difficulty.values());
        difficultyBox.setValue(task.getDifficulty());

        priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setValue(task.getPriority());

        typeBox = new ComboBox<>();
        typeBox.getItems().addAll(TaskType.values());
        typeBox.setValue(task.getType());

        dueDatePicker = new DatePicker();
        if (task.getDueDate() != null) {
            dueDatePicker.setValue(task.getDueDate().toLocalDate());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 20));

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Difficulty:"), 0, 1);
        grid.add(difficultyBox, 1, 1);
        grid.add(new Label("Priority:"), 0, 2);
        grid.add(priorityBox, 1, 2);
        grid.add(new Label("Type:"), 0, 3);
        grid.add(typeBox, 1, 3);
        grid.add(new Label("Due date (optional):"), 0, 4);
        grid.add(dueDatePicker, 1, 4);

        getDialogPane().setContent(grid);

        // Intercept the delete button before the dialog closes normally,
        // so we can confirm first and prevent auto-close on "No".
        Button deleteButton = (Button) getDialogPane().lookupButton(deleteButtonType);
        deleteButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            event.consume();

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + task.getTitle() + "\"? This can't be undone.");
            confirm.setTitle("Delete task");
            confirm.setHeaderText(null);

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    onDelete.run();
                    close();
                }
            });
        });

        setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return applyChanges();
            }
            return null;
        });
    }

    private Task applyChanges() {
        String title = titleField.getText();
        if (title == null || title.isBlank()) {
            return null;
        }

        task.setTitle(title.trim());
        task.setDifficulty(difficultyBox.getValue());
        task.setPriority(priorityBox.getValue());
        task.setType(typeBox.getValue());

        LocalDate date = dueDatePicker.getValue();
        task.setDueDate(date != null ? LocalDateTime.of(date, LocalTime.of(23, 59)) : null);

        return task;
    }
}