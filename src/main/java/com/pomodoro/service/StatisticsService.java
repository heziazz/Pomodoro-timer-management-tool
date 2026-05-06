package com.pomodoro.service;

import com.pomodoro.model.PomodoroRecord;
import com.pomodoro.model.Statistics;
import com.pomodoro.storage.DataStorage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class StatisticsService {
    private final DataStorage storage;
    private final TaskService taskService;

    public StatisticsService(TaskService taskService) {
        this.storage = new DataStorage();
        this.taskService = taskService;
    }

    public void recordPomodoro(String taskId, int durationMinutes) {
        List<PomodoroRecord> records = storage.loadRecords();
        PomodoroRecord record = new PomodoroRecord(taskId, durationMinutes);
        record.setCompleted(true);
        records.add(record);
        storage.saveRecords(records);

        // 更新任务的完成番茄数
        taskService.incrementPomodoro(taskId);
    }

    public Statistics getTodayStatistics() {
        return storage.loadStatistics(LocalDate.now());
    }

    public Map<LocalDate, Statistics> getWeeklyStatistics() {
        return storage.loadWeeklyStatistics();
    }

    public String formatDailyReport() {
        Statistics stats = getTodayStatistics();
        StringBuilder sb = new StringBuilder();
        sb.append("=== 今日统计 ===\n");
        sb.append("完成番茄数: ").append(stats.getCompletedPomodoros()).append("\n");
        sb.append("总专注时间: ").append(stats.getTotalMinutes()).append(" 分钟\n");

        if (!stats.getTaskPomodoros().isEmpty()) {
            sb.append("\n各任务完成情况:\n");
            stats.getTaskPomodoros().forEach((taskId, count) -> {
                taskService.findTask(taskId).ifPresent(task -> {
                    sb.append("  ").append(task.getTitle()).append(": ").append(count).append(" 个\n");
                });
            });
        }

        return sb.toString();
    }

    public String formatWeeklyReport() {
        Map<LocalDate, Statistics> weeklyStats = getWeeklyStatistics();
        StringBuilder sb = new StringBuilder();
        sb.append("=== 本周统计 ===\n");

        int totalPomodoros = 0;
        int totalMinutes = 0;

        for (Map.Entry<LocalDate, Statistics> entry : weeklyStats.entrySet()) {
            LocalDate date = entry.getKey();
            Statistics stats = entry.getValue();
            totalPomodoros += stats.getCompletedPomodoros();
            totalMinutes += stats.getTotalMinutes();

            sb.append(String.format("%s: %d 个番茄, %d 分钟\n",
                date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.CHINA),
                stats.getCompletedPomodoros(),
                stats.getTotalMinutes()));
        }

        sb.append("\n本周总计: ").append(totalPomodoros).append(" 个番茄, ");
        sb.append(totalMinutes).append(" 分钟");

        return sb.toString();
    }
}