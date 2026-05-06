package com.pomodoro.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Task {
    private String id;
    private String title;
    private String description;
    private int estimatedPomodoros;
    private int completedPomodoros;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Task() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.completed = false;
        this.completedPomodoros = 0;
    }

    public Task(String title, int estimatedPomodoros) {
        this();
        this.title = title;
        this.estimatedPomodoros = estimatedPomodoros;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getEstimatedPomodoros() { return estimatedPomodoros; }
    public void setEstimatedPomodoros(int estimatedPomodoros) { this.estimatedPomodoros = estimatedPomodoros; }

    public int getCompletedPomodoros() { return completedPomodoros; }
    public void setCompletedPomodoros(int completedPomodoros) { this.completedPomodoros = completedPomodoros; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) {
        this.completed = completed;
        if (completed) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public void incrementCompletedPomodoros() {
        this.completedPomodoros++;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%d/%d)", 
            completed ? "✓" : "○", 
            title, 
            completedPomodoros, 
            estimatedPomodoros);
    }
}
