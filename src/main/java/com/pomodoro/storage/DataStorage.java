package com.pomodoro.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pomodoro.model.PomodoroRecord;
import com.pomodoro.model.Statistics;
import com.pomodoro.model.Task;
import com.pomodoro.util.Constants;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStorage {
    private final ObjectMapper objectMapper;
    private final File dataDir;

    public DataStorage() {
        this.objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        this.dataDir = new File(Constants.DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    // 任务相关操作
    public void saveTasks(List<Task> tasks) {
        try {
            objectMapper.writeValue(new File(Constants.TASKS_FILE), tasks);
        } catch (IOException e) {
            System.err.println("保存任务失败: " + e.getMessage());
        }
    }

    public List<Task> loadTasks() {
        File file = new File(Constants.TASKS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(file, new TypeReference<List<Task>>() {});
        } catch (IOException e) {
            System.err.println("加载任务失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // 番茄钟记录相关操作
    public void saveRecords(List<PomodoroRecord> records) {
        try {
            objectMapper.writeValue(new File(Constants.RECORDS_FILE), records);
        } catch (IOException e) {
            System.err.println("保存记录失败: " + e.getMessage());
        }
    }

    public List<PomodoroRecord> loadRecords() {
        File file = new File(Constants.RECORDS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(file, new TypeReference<List<PomodoroRecord>>() {});
        } catch (IOException e) {
            System.err.println("加载记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // 统计数据相关操作
    public Statistics loadStatistics(LocalDate date) {
        List<PomodoroRecord> records = loadRecords();
        Statistics stats = new Statistics(date);

        for (PomodoroRecord record : records) {
            if (record.getStartTime().toLocalDate().equals(date) && record.isCompleted()) {
                stats.addPomodoro(record.getTaskId(), record.getDurationMinutes());
            }
        }

        return stats;
    }

    public Map<LocalDate, Statistics> loadWeeklyStatistics() {
        Map<LocalDate, Statistics> weeklyStats = new HashMap<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            weeklyStats.put(date, loadStatistics(date));
        }

        return weeklyStats;
    }
}