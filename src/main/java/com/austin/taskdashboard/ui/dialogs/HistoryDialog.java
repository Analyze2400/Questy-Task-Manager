package com.austin.taskdashboard.ui.dialogs;

import com.austin.taskdashboard.data.TaskRepository;
import com.austin.taskdashboard.model.Task;

import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryDialog extends Dialog<Void> {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    public HistoryDialog(TaskRepository taskRepository) {
        setTitle("History");
        setHeaderText("Completed tasks");

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        ListView<String> listView = new ListView<>();
        listView.setPrefSize(320, 300);

        try {
            List<Task> allTasks = taskRepository.findAll();
            for (Task task : allTasks) {
                if (task.isDone()) {
                    String completedText = task.getCompletedDate() != null
                            ? task.getCompletedDate().format(FORMAT)
                            : "unknown";
                    listView.getItems().add(task.getTitle() + " — completed " + completedText);
                }
            }
            if (listView.getItems().isEmpty()) {
                listView.getItems().add("No completed tasks yet.");
            }
        } catch (SQLException e) {
            listView.getItems().add("Couldn't load history.");
            e.printStackTrace();
        }

        getDialogPane().setContent(new VBox(listView));
    }
}