package com.austin.taskdashboard.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClockView extends VBox {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMMM d");

    private final Label timeLabel;
    private final Label dateLabel;

    public ClockView() {
        setAlignment(Pos.CENTER);
        setSpacing(4);

        timeLabel = new Label();
        timeLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: 500;");

        dateLabel = new Label();
        dateLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: gray;");

        getChildren().addAll(timeLabel, dateLabel);

        updateClock();
        startTicking();
    }

    private void startTicking() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> updateClock())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        timeLabel.setText(now.format(TIME_FORMAT));
        dateLabel.setText(now.format(DATE_FORMAT));
    }
}