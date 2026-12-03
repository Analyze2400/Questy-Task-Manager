package com.austin.taskdashboard;

import com.austin.taskdashboard.config.AppConfig;
import com.austin.taskdashboard.data.AppStateRepository;
import com.austin.taskdashboard.data.BountyRepository;
import com.austin.taskdashboard.data.Database;
import com.austin.taskdashboard.data.TaskRepository;
import com.austin.taskdashboard.logic.BountyGenerator;
import com.austin.taskdashboard.logic.TaskSelectionService;
import com.austin.taskdashboard.notify.DiscordNotifier;
import com.austin.taskdashboard.scheduler.ReminderChecker;
import com.austin.taskdashboard.ui.MainWindow;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.SQLException;

public class Main extends Application {

    private ReminderChecker reminderChecker;

    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream("/fonts/MedievalSharp-Regular.ttf"), 12);
        Font.loadFont(getClass().getResourceAsStream("/fonts/IMFellEnglish-Regular.ttf"), 12);

        try {
            Database.initializeSchema();
            System.out.println("Database initialized successfully.");

            BountyRepository bountyRepository = new BountyRepository();
            new BountyGenerator(bountyRepository).ensureBountiesGenerated();
            System.out.println("Bounties checked/generated.");

            AppConfig config = new AppConfig();
            TaskRepository taskRepository = new TaskRepository();
            AppStateRepository appStateRepository = new AppStateRepository();
            TaskSelectionService taskSelectionService = new TaskSelectionService();
            DiscordNotifier discordNotifier = new DiscordNotifier(config.getDiscordWebhookUrl());

            reminderChecker = new ReminderChecker(taskRepository, appStateRepository, taskSelectionService, discordNotifier);
            reminderChecker.start();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database:");
            e.printStackTrace();
        }

        MainWindow mainWindow = new MainWindow();
        Scene scene = new Scene(mainWindow, 340, 800);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        mainWindow.bindToSceneSize(scene);

        stage.setTitle("Questy Task Manager");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (reminderChecker != null) {
            reminderChecker.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}