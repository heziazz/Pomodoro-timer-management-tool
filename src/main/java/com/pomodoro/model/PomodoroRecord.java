package com.pomodoro.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class PomodoroRecord {
    private String id;
    private String taskId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int durationMinutes;
    private boolean completed;

    public PomodoroRecord() {
        this.id = UUID.randomUUID().toString();
    }

    public PomodoroRecord(String taskId, int durationMinutes) {
        this();
        this.taskId = taskId;
        this.durationMinutes = durationMinutes;
        this.startTime = LocalDateTime.now();
        this.completed = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) {
        this.completed = completed;
        if (completed) {
            this.endTime = LocalDateTime.now();
        }
    }
}
