package com.austin.taskdashboard.ui.dialogs;

import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.Task;
import com.austin.taskdashboard.model.TaskType;

import javafx.geometry.Insets;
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

public class AddTaskDialog extends Dialog<Task> {

    private final TextField titleField;
    private final ComboBox<Difficulty> difficultyBox;
    private final ComboBox<Priority> priorityBox;
    private final ComboBox<TaskType> typeBox;
    private final DatePicker dueDatePicker;

    public AddTaskDialog() {
        setTitle("New quest");
        setHeaderText("Add a new task");

        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        titleField = new TextField();
        titleField.setPromptText("Task title");

        difficultyBox = new ComboBox<>();
        difficultyBox.getItems().addAll(Difficulty.values());
        difficultyBox.setValue(Difficulty.EASY);

        priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setValue(Priority.LOW);

        typeBox = new ComboBox<>();
        typeBox.getItems().addAll(TaskType.values());
        typeBox.setValue(TaskType.PERSONAL);

        dueDatePicker = new DatePicker();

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

        setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return buildTask();
            }
            return null;
        });
    }

    private Task buildTask() {
        String title = titleField.getText();
        if (title == null || title.isBlank()) {
            return null;
        }

        LocalDateTime dueDate = null;
        LocalDate date = dueDatePicker.getValue();
        if (date != null) {
            dueDate = LocalDateTime.of(date, LocalTime.of(23, 59));
        }

        return new Task(
                title.trim(),
                difficultyBox.getValue(),
                priorityBox.getValue(),
                typeBox.getValue(),
                dueDate
        );
    }
}