package com.pomodoro.service;

import com.pomodoro.model.Task;
import com.pomodoro.storage.DataStorage;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskService {
    private final DataStorage storage;
    private List<Task> tasks;

    public TaskService() {
        this.storage = new DataStorage();
        this.tasks = storage.loadTasks();
    }

    public Task addTask(String title, int estimatedPomodoros) {
        Task task = new Task(title, estimatedPomodoros);
        tasks.add(task);
        save();
        return task;
    }

    public boolean removeTask(String taskId) {
        boolean removed = tasks.removeIf(t -> t.getId().equals(taskId));
        if (removed) {
            save();
        }
        return removed;
    }

    public Optional<Task> findTask(String taskId) {
        return tasks.stream()
            .filter(t -> t.getId().equals(taskId))
            .findFirst();
    }

    public List<Task> getAllTasks() {
        return List.copyOf(tasks);
    }

    public List<Task> getPendingTasks() {
        return tasks.stream()
            .filter(t -> !t.isCompleted())
            .collect(Collectors.toList());
    }

    public List<Task> getCompletedTasks() {
        return tasks.stream()
            .filter(Task::isCompleted)
            .collect(Collectors.toList());
    }

    public boolean completeTask(String taskId) {
        Optional<Task> taskOpt = findTask(taskId);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setCompleted(true);
            save();
            return true;
        }
        return false;
    }

    public boolean incrementPomodoro(String taskId) {
        Optional<Task> taskOpt = findTask(taskId);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.incrementCompletedPomodoros();
            if (task.getCompletedPomodoros() >= task.getEstimatedPomodoros()) {
                task.setCompleted(true);
            }
            save();
            return true;
        }
        return false;
    }

    public boolean updateTask(String taskId, String title, int estimatedPomodoros) {
        Optional<Task> taskOpt = findTask(taskId);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setTitle(title);
            task.setEstimatedPomodoros(estimatedPomodoros);
            save();
            return true;
        }
        return false;
    }

    private void save() {
        storage.saveTasks(tasks);
    }
}