package com.austin.taskdashboard.model;

import java.time.LocalDateTime;

public class Task {

    private int id;
    private String title;
    private Difficulty difficulty;
    private Priority priority;
    private TaskType type;
    private LocalDateTime dueDate;
    private LocalDateTime completedDate;
    private boolean done;

    public Task(String title, Difficulty difficulty, Priority priority, TaskType type, LocalDateTime dueDate) {
        this.title = title;
        this.difficulty = difficulty;
        this.priority = priority;
        this.type = type;
        this.dueDate = dueDate;
        this.done = false;
        this.completedDate = null;
    }

    public static Task fromStorage(int id, String title, Difficulty difficulty, Priority priority,
                                   TaskType type, LocalDateTime dueDate, LocalDateTime completedDate,
                                   boolean done) {
        Task task = new Task(title, difficulty, priority, type, dueDate);
        task.setId(id);
        task.completedDate = completedDate;
        task.done = done;
        return task;
    }

    public void markComplete() {
        this.done = true;
        this.completedDate = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Priority getPriority() {
        return priority;
    }

    public TaskType getType() {
        return type;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public boolean isDone() {
        return done;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setType(TaskType type) {
        this.type = type;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
}