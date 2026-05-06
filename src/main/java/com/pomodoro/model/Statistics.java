package com.pomodoro.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Statistics {
    private LocalDate date;
    private int totalPomodoros;
    private int completedPomodoros;
    private int totalMinutes;
    private Map<String, Integer> taskPomodoros;

    public Statistics() {
        this.date = LocalDate.now();
        this.taskPomodoros = new HashMap<>();
    }

    public Statistics(LocalDate date) {
        this();
        this.date = date;
    }

    // Getters and Setters
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getTotalPomodoros() { return totalPomodoros; }
    public void setTotalPomodoros(int totalPomodoros) { this.totalPomodoros = totalPomodoros; }

    public int getCompletedPomodoros() { return completedPomodoros; }
    public void setCompletedPomodoros(int completedPomodoros) { this.completedPomodoros = completedPomodoros; }

    public int getTotalMinutes() { return totalMinutes; }
    public void setTotalMinutes(int totalMinutes) { this.totalMinutes = totalMinutes; }

    public Map<String, Integer> getTaskPomodoros() { return taskPomodoros; }
    public void setTaskPomodoros(Map<String, Integer> taskPomodoros) { this.taskPomodoros = taskPomodoros; }

    public void addPomodoro(String taskId, int minutes) {
        totalPomodoros++;
        completedPomodoros++;
        totalMinutes += minutes;
        taskPomodoros.merge(taskId, 1, Integer::sum);
    }
}
