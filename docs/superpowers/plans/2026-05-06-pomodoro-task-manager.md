# 番茄时钟任务管理工具实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个功能完整的番茄时钟任务管理工具，支持基础番茄钟、任务管理、统计报告、提醒功能和数据持久化，使用jpackage打包成exe文件。

**Architecture:** 采用MVC架构模式，分离数据模型、业务逻辑和界面展示。使用Java Swing构建GUI界面，支持命令行和系统托盘两种运行模式。数据以JSON格式持久化到本地文件。

**Tech Stack:** Java 17+, Swing (GUI), Jackson (JSON处理), jpackage (打包)

---

## 项目结构

```
番茄时钟任务管理工具/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── pomodoro/
│                   ├── App.java                    # 应用入口
│                   ├── model/                      # 数据模型
│                   │   ├── Task.java               # 任务模型
│                   │   ├── PomodoroRecord.java     # 番茄钟记录
│                   │   └── Statistics.java         # 统计数据
│                   ├── service/                    # 业务逻辑
│                   │   ├── TimerService.java       # 计时器服务
│                   │   ├── TaskService.java        # 任务管理服务
│                   │   ├── StatisticsService.java  # 统计服务
│                   │   └── ReminderService.java    # 提醒服务
│                   ├── storage/                    # 数据持久化
│                   │   └── DataStorage.java        # 数据存储
│                   ├── ui/                         # 界面层
│                   │   ├── cli/                    # 命令行界面
│                   │   │   └── CommandLineUI.java
│                   │   ├── gui/                    # GUI界面
│                   │   │   ├── MainFrame.java      # 主窗口
│                   │   │   ├── TimerPanel.java     # 计时器面板
│                   │   │   ├── TaskPanel.java      # 任务面板
│                   │   │   └── StatisticsPanel.java # 统计面板
│                   │   └── tray/                   # 系统托盘
│                   │       └── SystemTrayManager.java
│                   └── util/                       # 工具类
│                       ├── Constants.java          # 常量定义
│                       └── SoundPlayer.java        # 声音播放
├── resources/
│   └── sounds/                                     # 提醒声音文件
├── pom.xml                                         # Maven配置
└── build.gradle                                    # Gradle配置（可选）
```

---

## Task 1: 项目初始化和基础配置

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/com/pomodoro/App.java`
- Create: `src/main/java/com/pomodoro/util/Constants.java`

- [ ] **Step 1: 创建Maven项目配置文件**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.pomodoro</groupId>
    <artifactId>pomodoro-task-manager</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.15.2</version>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.datatype</groupId>
            <artifactId>jackson-datatype-jsr310</artifactId>
            <version>2.15.2</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-jar-plugin</artifactId>
                <version>3.3.0</version>
                <configuration>
                    <archive>
                        <manifest>
                            <mainClass>com.pomodoro.App</mainClass>
                        </manifest>
                    </archive>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: 创建常量定义类**

```java
package com.pomodoro.util;

public class Constants {
    // 番茄钟时间设置（分钟）
    public static final int POMODORO_DURATION = 25;
    public static final int SHORT_BREAK_DURATION = 5;
    public static final int LONG_BREAK_DURATION = 15;
    public static final int POMODOROS_BEFORE_LONG_BREAK = 4;

    // 数据文件路径
    public static final String DATA_DIR = System.getProperty("user.home") + "/.pomodoro";
    public static final String TASKS_FILE = DATA_DIR + "/tasks.json";
    public static final String RECORDS_FILE = DATA_DIR + "/records.json";
    public static final String CONFIG_FILE = DATA_DIR + "/config.json";

    // 应用信息
    public static final String APP_NAME = "番茄时钟任务管理工具";
    public static final String APP_VERSION = "1.0.0";
}
```

- [ ] **Step 3: 创建应用入口类**

```java
package com.pomodoro;

import com.pomodoro.ui.cli.CommandLineUI;
import com.pomodoro.ui.gui.MainFrame;
import com.pomodoro.ui.tray.SystemTrayManager;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--cli")) {
            // 命令行模式
            CommandLineUI cli = new CommandLineUI();
            cli.start();
        } else {
            // GUI模式
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                MainFrame frame = new MainFrame();
                frame.setVisible(true);

                // 初始化系统托盘
                if (SystemTrayManager.isSupported()) {
                    SystemTrayManager.init(frame);
                }
            });
        }
    }
}
```

- [ ] **Step 4: 验证项目结构**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 5: 提交代码**

```bash
git add .
git commit -m "feat: 初始化项目结构和基础配置"
```

---

## Task 2: 数据模型层

**Files:**
- Create: `src/main/java/com/pomodoro/model/Task.java`
- Create: `src/main/java/com/pomodoro/model/PomodoroRecord.java`
- Create: `src/main/java/com/pomodoro/model/Statistics.java`

- [ ] **Step 1: 创建任务模型**

```java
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
```

- [ ] **Step 2: 创建番茄钟记录模型**

```java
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
```

- [ ] **Step 3: 创建统计数据模型**

```java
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
```

- [ ] **Step 4: 验证模型编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 5: 提交代码**

```bash
git add .
git commit -m "feat: 添加数据模型层(Task, PomodoroRecord, Statistics)"
```

---

## Task 3: 数据持久化层

**Files:**
- Create: `src/main/java/com/pomodoro/storage/DataStorage.java`

- [ ] **Step 1: 创建数据存储类**

```java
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
```

- [ ] **Step 2: 验证数据存储编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 3: 提交代码**

```bash
git add .
git commit -m "feat: 添加数据持久化层(DataStorage)"
```

---

## Task 4: 计时器服务

**Files:**
- Create: `src/main/java/com/pomodoro/service/TimerService.java`

- [ ] **Step 1: 创建计时器服务**

```java
package com.pomodoro.service;

import com.pomodoro.util.Constants;

import javax.swing.*;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class TimerService {
    public enum TimerState {
        IDLE, RUNNING, PAUSED, BREAK
    }

    public enum TimerType {
        POMODORO, SHORT_BREAK, LONG_BREAK
    }

    private TimerState state;
    private TimerType currentType;
    private Timer timer;
    private int remainingSeconds;
    private int totalSeconds;
    private int completedPomodoros;
    private List<TimerListener> listeners;

    public interface TimerListener {
        void onTick(int remainingSeconds);
        void onStateChange(TimerState state);
        void onComplete(TimerType type);
    }

    public TimerService() {
        this.state = TimerState.IDLE;
        this.currentType = TimerType.POMODORO;
        this.listeners = new ArrayList<>();
        this.completedPomodoros = 0;
        resetTimer();
    }

    public void addListener(TimerListener listener) {
        listeners.add(listener);
    }

    public void start() {
        if (state == TimerState.IDLE || state == TimerState.PAUSED) {
            state = TimerState.RUNNING;
            notifyStateChange();

            timer = new Timer(true);
            timer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    if (remainingSeconds > 0) {
                        remainingSeconds--;
                        notifyTick();
                    } else {
                        complete();
                    }
                }
            }, 1000, 1000);
        }
    }

    public void pause() {
        if (state == TimerState.RUNNING) {
            state = TimerState.PAUSED;
            if (timer != null) {
                timer.cancel();
            }
            notifyStateChange();
        }
    }

    public void stop() {
        if (timer != null) {
            timer.cancel();
        }
        state = TimerState.IDLE;
        resetTimer();
        notifyStateChange();
    }

    private void complete() {
        if (timer != null) {
            timer.cancel();
        }

        if (currentType == TimerType.POMODORO) {
            completedPomodoros++;
        }

        notifyComplete();

        // 自动切换到下一个状态
        if (currentType == TimerType.POMODORO) {
            if (completedPomodoros % Constants.POMODOROS_BEFORE_LONG_BREAK == 0) {
                currentType = TimerType.LONG_BREAK;
            } else {
                currentType = TimerType.SHORT_BREAK;
            }
        } else {
            currentType = TimerType.POMODORO;
        }

        resetTimer();
        state = TimerState.IDLE;
        notifyStateChange();
    }

    private void resetTimer() {
        switch (currentType) {
            case POMODORO:
                totalSeconds = Constants.POMODORO_DURATION * 60;
                break;
            case SHORT_BREAK:
                totalSeconds = Constants.SHORT_BREAK_DURATION * 60;
                break;
            case LONG_BREAK:
                totalSeconds = Constants.LONG_BREAK_DURATION * 60;
                break;
        }
        remainingSeconds = totalSeconds;
    }

    public String getFormattedTime() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public int getProgress() {
        if (totalSeconds == 0) return 0;
        return (int) (((double) (totalSeconds - remainingSeconds) / totalSeconds) * 100);
    }

    // Getters
    public TimerState getState() { return state; }
    public TimerType getCurrentType() { return currentType; }
    public int getCompletedPomodoros() { return completedPomodoros; }
    public int getRemainingSeconds() { return remainingSeconds; }

    // 通知监听器
    private void notifyTick() {
        for (TimerListener listener : listeners) {
            listener.onTick(remainingSeconds);
        }
    }

    private void notifyStateChange() {
        for (TimerListener listener : listeners) {
            listener.onStateChange(state);
        }
    }

    private void notifyComplete() {
        for (TimerListener listener : listeners) {
            listener.onComplete(currentType);
        }
    }
}
```

- [ ] **Step 2: 验证计时器服务编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 3: 提交代码**

```bash
git add .
git commit -m "feat: 添加计时器服务(TimerService)"
```

---

## Task 5: 任务管理服务

**Files:**
- Create: `src/main/java/com/pomodoro/service/TaskService.java`

- [ ] **Step 1: 创建任务管理服务**

```java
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
```

- [ ] **Step 2: 验证任务服务编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 3: 提交代码**

```bash
git add .
git commit -m "feat: 添加任务管理服务(TaskService)"
```

---

## Task 6: 统计服务

**Files:**
- Create: `src/main/java/com/pomodoro/service/StatisticsService.java`

- [ ] **Step 1: 创建统计服务**

```java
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
```

- [ ] **Step 2: 验证统计服务编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 3: 提交代码**

```bash
git add .
git commit -m "feat: 添加统计服务(StatisticsService)"
```

---

## Task 7: 提醒服务

**Files:**
- Create: `src/main/java/com/pomodoro/service/ReminderService.java`
- Create: `src/main/java/com/pomodoro/util/SoundPlayer.java`

- [ ] **Step 1: 创建声音播放工具**

```java
package com.pomodoro.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class SoundPlayer {
    private static final String SOUND_DIR = "/sounds/";

    public static void playNotification() {
        try {
            // 尝试播放自定义声音文件
            InputStream soundStream = SoundPlayer.class.getResourceAsStream(SOUND_DIR + "notification.wav");
            if (soundStream != null) {
                playFromStream(soundStream);
            } else {
                // 使用系统蜂鸣声
                playBeep();
            }
        } catch (Exception e) {
            // 如果播放失败，使用系统蜂鸣声
            playBeep();
        }
    }

    private static void playFromStream(InputStream stream) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(stream);
        Clip clip = AudioSystem.getClip();
        clip.open(audioStream);
        clip.start();
    }

    private static void playBeep() {
        java.awt.Toolkit.getDefaultToolkit().beep();
    }

    public static void playMultipleBeeps(int count) {
        new Thread(() -> {
            for (int i = 0; i < count; i++) {
                playBeep();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }
}
```

- [ ] **Step 2: 创建提醒服务**

```java
package com.pomodoro.service;

import com.pomodoro.ui.gui.MainFrame;
import com.pomodoro.util.SoundPlayer;

import javax.swing.*;
import java.awt.*;

public class ReminderService {
    private final MainFrame mainFrame;
    private boolean soundEnabled;
    private boolean popupEnabled;

    public ReminderService(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.soundEnabled = true;
        this.popupEnabled = true;
    }

    public void showReminder(String title, String message) {
        if (soundEnabled) {
            SoundPlayer.playMultipleBeeps(3);
        }

        if (popupEnabled) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(mainFrame, message, title, JOptionPane.INFORMATION_MESSAGE);
            });
        }
    }

    public void showPomodoroComplete() {
        showReminder("番茄完成", "恭喜完成一个番茄！休息一下吧。");
    }

    public void showBreakComplete() {
        showReminder("休息结束", "休息时间结束，开始新的番茄吧！");
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    public void setPopupEnabled(boolean enabled) {
        this.popupEnabled = enabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public boolean isPopupEnabled() {
        return popupEnabled;
    }
}
```

- [ ] **Step 3: 验证提醒服务编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 4: 提交代码**

```bash
git add .
git commit -m "feat: 添加提醒服务(ReminderService, SoundPlayer)"
```

---

## Task 8: 主窗口GUI

**Files:**
- Create: `src/main/java/com/pomodoro/ui/gui/MainFrame.java`
- Create: `src/main/java/com/pomodoro/ui/gui/TimerPanel.java`
- Create: `src/main/java/com/pomodoro/ui/gui/TaskPanel.java`
- Create: `src/main/java/com/pomodoro/ui/gui/StatisticsPanel.java`

- [ ] **Step 1: 创建主窗口**

```java
package com.pomodoro.ui.gui;

import com.pomodoro.service.*;
import com.pomodoro.util.Constants;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final TimerService timerService;
    private final TaskService taskService;
    private final StatisticsService statisticsService;
    private final ReminderService reminderService;

    private TimerPanel timerPanel;
    private TaskPanel taskPanel;
    private StatisticsPanel statisticsPanel;

    public MainFrame() {
        setTitle(Constants.APP_NAME);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // 初始化服务
        this.timerService = new TimerService();
        this.taskService = new TaskService();
        this.statisticsService = new StatisticsService(taskService);
        this.reminderService = new ReminderService(this);

        // 设置计时器监听器
        setupTimerListener();

        // 初始化UI
        initComponents();
    }

    private void setupTimerListener() {
        timerService.addListener(new TimerService.TimerListener() {
            @Override
            public void onTick(int remainingSeconds) {
                SwingUtilities.invokeLater(() -> timerPanel.updateDisplay());
            }

            @Override
            public void onStateChange(TimerService.TimerState state) {
                SwingUtilities.invokeLater(() -> timerPanel.updateButtons());
            }

            @Override
            public void onComplete(TimerService.TimerType type) {
                SwingUtilities.invokeLater(() -> {
                    if (type == TimerService.TimerType.POMODORO) {
                        // 记录完成的番茄
                        String selectedTaskId = taskPanel.getSelectedTaskId();
                        if (selectedTaskId != null) {
                            statisticsService.recordPomodoro(selectedTaskId, Constants.POMODORO_DURATION);
                            taskPanel.refreshTaskList();
                            statisticsPanel.refresh();
                        }
                        reminderService.showPomodoroComplete();
                    } else {
                        reminderService.showBreakComplete();
                    }
                });
            }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();

        timerPanel = new TimerPanel(timerService, taskService);
        taskPanel = new TaskPanel(taskService);
        statisticsPanel = new StatisticsPanel(statisticsService);

        tabbedPane.addTab("番茄钟", timerPanel);
        tabbedPane.addTab("任务管理", taskPanel);
        tabbedPane.addTab("统计报告", statisticsPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    public TimerService getTimerService() { return timerService; }
    public TaskService getTaskService() { return taskService; }
    public StatisticsService getStatisticsService() { return statisticsService; }
    public ReminderService getReminderService() { return reminderService; }
}
```

- [ ] **Step 2: 创建计时器面板**

```java
package com.pomodoro.ui.gui;

import com.pomodoro.service.TaskService;
import com.pomodoro.service.TimerService;

import javax.swing.*;
import java.awt.*;

public class TimerPanel extends JPanel {
    private final TimerService timerService;
    private final TaskService taskService;

    private JLabel timeLabel;
    private JLabel stateLabel;
    private JLabel progressLabel;
    private JProgressBar progressBar;
    private JButton startButton;
    private JButton pauseButton;
    private JButton stopButton;
    private JComboBox<String> taskComboBox;

    public TimerPanel(TimerService timerService, TaskService taskService) {
        this.timerService = timerService;
        this.taskService = taskService;

        initComponents();
        updateDisplay();
        updateButtons();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 时间显示面板
        JPanel timePanel = new JPanel(new BorderLayout());
        timeLabel = new JLabel("25:00", SwingConstants.CENTER);
        timeLabel.setFont(new Font("Monospaced", Font.BOLD, 72));
        stateLabel = new JLabel("准备开始", SwingConstants.CENTER);
        stateLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        timePanel.add(timeLabel, BorderLayout.CENTER);
        timePanel.add(stateLabel, BorderLayout.SOUTH);

        // 进度面板
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressLabel = new JLabel("0%", SwingConstants.CENTER);
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);

        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(progressLabel, BorderLayout.EAST);

        // 控制按钮面板
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        startButton = new JButton("开始");
        pauseButton = new JButton("暂停");
        stopButton = new JButton("停止");

        startButton.addActionListener(e -> timerService.start());
        pauseButton.addActionListener(e -> timerService.pause());
        stopButton.addActionListener(e -> timerService.stop());

        controlPanel.add(startButton);
        controlPanel.add(pauseButton);
        controlPanel.add(stopButton);

        // 任务选择面板
        JPanel taskPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel taskLabel = new JLabel("当前任务:");
        taskComboBox = new JComboBox<>();
        refreshTaskComboBox();
        taskPanel.add(taskLabel);
        taskPanel.add(taskComboBox);

        // 布局
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(timePanel, BorderLayout.CENTER);
        topPanel.add(progressPanel, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.add(controlPanel, BorderLayout.CENTER);
        bottomPanel.add(taskPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void updateDisplay() {
        timeLabel.setText(timerService.getFormattedTime());
        progressBar.setValue(timerService.getProgress());
        progressLabel.setText(timerService.getProgress() + "%");

        String stateText;
        switch (timerService.getState()) {
            case RUNNING:
                stateText = timerService.getCurrentType() == TimerService.TimerType.POMODORO ? 
                    "专注中..." : "休息中...";
                break;
            case PAUSED:
                stateText = "已暂停";
                break;
            case BREAK:
                stateText = "休息时间";
                break;
            default:
                stateText = "准备开始";
        }
        stateLabel.setText(stateText);
    }

    public void updateButtons() {
        TimerService.TimerState state = timerService.getState();
        startButton.setEnabled(state == TimerService.TimerState.IDLE || state == TimerService.TimerState.PAUSED);
        pauseButton.setEnabled(state == TimerService.TimerState.RUNNING);
        stopButton.setEnabled(state != TimerService.TimerState.IDLE);
    }

    public void refreshTaskComboBox() {
        taskComboBox.removeAllItems();
        taskService.getPendingTasks().forEach(task -> {
            taskComboBox.addItem(task.getTitle() + " (" + task.getCompletedPomodoros() + "/" + task.getEstimatedPomodoros() + ")");
        });
    }
}
```

- [ ] **Step 3: 创建任务面板**

```java
package com.pomodoro.ui.gui;

import com.pomodoro.model.Task;
import com.pomodoro.service.TaskService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TaskPanel extends JPanel {
    private final TaskService taskService;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private String selectedTaskId;

    public TaskPanel(TaskService taskService) {
        this.taskService = taskService;

        initComponents();
        refreshTaskList();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 表格模型
        String[] columns = {"ID", "任务名称", "预计番茄", "已完成", "状态"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = taskTable.getSelectedRow();
                if (row >= 0) {
                    selectedTaskId = (String) tableModel.getValueAt(row, 0);
                }
            }
        });

        // 隐藏ID列
        taskTable.getColumnModel().getColumn(0).setMinWidth(0);
        taskTable.getColumnModel().getColumn(0).setMaxWidth(0);
        taskTable.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(taskTable);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addButton = new JButton("添加任务");
        JButton editButton = new JButton("编辑任务");
        JButton deleteButton = new JButton("删除任务");
        JButton completeButton = new JButton("完成任务");

        addButton.addActionListener(e -> showAddTaskDialog());
        editButton.addActionListener(e -> showEditTaskDialog());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        completeButton.addActionListener(e -> completeSelectedTask());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(completeButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void refreshTaskList() {
        tableModel.setRowCount(0);
        List<Task> tasks = taskService.getAllTasks();
        for (Task task : tasks) {
            tableModel.addRow(new Object[]{
                task.getId(),
                task.getTitle(),
                task.getEstimatedPomodoros(),
                task.getCompletedPomodoros(),
                task.isCompleted() ? "已完成" : "进行中"
            });
        }
    }

    private void showAddTaskDialog() {
        JTextField titleField = new JTextField(20);
        JSpinner pomodoroSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));

        Object[] message = {
            "任务名称:", titleField,
            "预计番茄数:", pomodoroSpinner
        };

        int option = JOptionPane.showConfirmDialog(this, message, "添加任务", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim();
            int pomodoros = (int) pomodoroSpinner.getValue();
            if (!title.isEmpty()) {
                taskService.addTask(title, pomodoros);
                refreshTaskList();
            }
        }
    }

    private void showEditTaskDialog() {
        if (selectedTaskId == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个任务");
            return;
        }

        taskService.findTask(selectedTaskId).ifPresent(task -> {
            JTextField titleField = new JTextField(task.getTitle(), 20);
            JSpinner pomodoroSpinner = new JSpinner(new SpinnerNumberModel(task.getEstimatedPomodoros(), 1, 50, 1));

            Object[] message = {
                "任务名称:", titleField,
                "预计番茄数:", pomodoroSpinner
            };

            int option = JOptionPane.showConfirmDialog(this, message, "编辑任务", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String title = titleField.getText().trim();
                int pomodoros = (int) pomodoroSpinner.getValue();
                if (!title.isEmpty()) {
                    taskService.updateTask(selectedTaskId, title, pomodoros);
                    refreshTaskList();
                }
            }
        });
    }

    private void deleteSelectedTask() {
        if (selectedTaskId == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个任务");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除这个任务吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            taskService.removeTask(selectedTaskId);
            selectedTaskId = null;
            refreshTaskList();
        }
    }

    private void completeSelectedTask() {
        if (selectedTaskId == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个任务");
            return;
        }

        taskService.completeTask(selectedTaskId);
        refreshTaskList();
    }

    public String getSelectedTaskId() {
        return selectedTaskId;
    }
}
```

- [ ] **Step 4: 创建统计面板**

```java
package com.pomodoro.ui.gui;

import com.pomodoro.service.StatisticsService;

import javax.swing.*;
import java.awt.*;

public class StatisticsPanel extends JPanel {
    private final StatisticsService statisticsService;
    private JTextArea dailyReportArea;
    private JTextArea weeklyReportArea;

    public StatisticsPanel(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;

        initComponents();
        refresh();
    }

    private void initComponents() {
        setLayout(new GridLayout(1, 2, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 每日报告
        JPanel dailyPanel = new JPanel(new BorderLayout());
        dailyPanel.setBorder(BorderFactory.createTitledBorder("今日统计"));
        dailyReportArea = new JTextArea();
        dailyReportArea.setEditable(false);
        dailyReportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        dailyPanel.add(new JScrollPane(dailyReportArea), BorderLayout.CENTER);

        // 每周报告
        JPanel weeklyPanel = new JPanel(new BorderLayout());
        weeklyPanel.setBorder(BorderFactory.createTitledBorder("本周统计"));
        weeklyReportArea = new JTextArea();
        weeklyReportArea.setEditable(false);
        weeklyReportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        weeklyPanel.add(new JScrollPane(weeklyReportArea), BorderLayout.CENTER);

        add(dailyPanel);
        add(weeklyPanel);
    }

    public void refresh() {
        dailyReportArea.setText(statisticsService.formatDailyReport());
        weeklyReportArea.setText(statisticsService.formatWeeklyReport());
    }
}
```

- [ ] **Step 5: 验证GUI编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 6: 提交代码**

```bash
git add .
git commit -m "feat: 添加GUI界面(MainFrame, TimerPanel, TaskPanel, StatisticsPanel)"
```

---

## Task 9: 系统托盘

**Files:**
- Create: `src/main/java/com/pomodoro/ui/tray/SystemTrayManager.java`

- [ ] **Step 1: 创建系统托盘管理器**

```java
package com.pomodoro.ui.tray;

import com.pomodoro.ui.gui.MainFrame;
import com.pomodoro.util.Constants;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SystemTrayManager {
    private static TrayIcon trayIcon;
    private static SystemTray systemTray;

    public static boolean isSupported() {
        return SystemTray.isSupported();
    }

    public static void init(MainFrame mainFrame) {
        if (!isSupported()) {
            return;
        }

        systemTray = SystemTray.getSystemTray();

        // 创建托盘图标
        Image image = Toolkit.getDefaultToolkit().getImage(
            SystemTrayManager.class.getResource("/icons/tray.png"));

        // 如果没有图标文件，创建一个简单的图标
        if (image == null) {
            image = createDefaultIcon();
        }

        // 创建弹出菜单
        PopupMenu popup = new PopupMenu();

        MenuItem showItem = new MenuItem("显示主窗口");
        showItem.addActionListener(e -> {
            mainFrame.setVisible(true);
            mainFrame.setState(Frame.NORMAL);
        });

        MenuItem exitItem = new MenuItem("退出");
        exitItem.addActionListener(e -> {
            systemTray.remove(trayIcon);
            System.exit(0);
        });

        popup.add(showItem);
        popup.addSeparator();
        popup.add(exitItem);

        trayIcon = new TrayIcon(image, Constants.APP_NAME, popup);
        trayIcon.setImageAutoSize(true);

        trayIcon.addActionListener(e -> {
            mainFrame.setVisible(true);
            mainFrame.setState(Frame.NORMAL);
        });

        try {
            systemTray.add(trayIcon);
        } catch (AWTException e) {
            System.err.println("无法添加系统托盘图标: " + e.getMessage());
        }
    }

    private static Image createDefaultIcon() {
        // 创建一个16x16的简单图标
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = img.createGraphics();

        // 绘制一个红色圆形（番茄）
        g2d.setColor(java.awt.Color.RED);
        g2d.fillOval(2, 2, 12, 12);

        // 绘制绿色茎
        g2d.setColor(java.awt.Color.GREEN);
        g2d.drawLine(8, 2, 8, 0);
        g2d.drawLine(7, 1, 9, 1);

        g2d.dispose();
        return img;
    }

    public static void showNotification(String title, String message) {
        if (trayIcon != null) {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        }
    }
}
```

- [ ] **Step 2: 验证系统托盘编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 3: 提交代码**

```bash
git add .
git commit -m "feat: 添加系统托盘支持(SystemTrayManager)"
```

---

## Task 10: 命令行界面

**Files:**
- Create: `src/main/java/com/pomodoro/ui/cli/CommandLineUI.java`

- [ ] **Step 1: 创建命令行界面**

```java
package com.pomodoro.ui.cli;

import com.pomodoro.model.Task;
import com.pomodoro.service.StatisticsService;
import com.pomodoro.service.TaskService;
import com.pomodoro.service.TimerService;
import com.pomodoro.util.Constants;

import java.util.List;
import java.util.Scanner;

public class CommandLineUI {
    private final TimerService timerService;
    private final TaskService taskService;
    private final StatisticsService statisticsService;
    private final Scanner scanner;

    public CommandLineUI() {
        this.timerService = new TimerService();
        this.taskService = new TaskService();
        this.statisticsService = new StatisticsService(taskService);
        this.scanner = new Scanner(System.in);

        setupTimerListener();
    }

    private void setupTimerListener() {
        timerService.addListener(new TimerService.TimerListener() {
            @Override
            public void onTick(int remainingSeconds) {
                // 在命令行模式下，我们可以选择是否显示倒计时
                // 这里选择不显示，避免刷屏
            }

            @Override
            public void onStateChange(TimerService.TimerState state) {
                // 状态变化时显示
            }

            @Override
            public void onComplete(TimerService.TimerType type) {
                if (type == TimerService.TimerType.POMODORO) {
                    System.out.println("\n🎉 番茄完成！休息一下吧。");
                } else {
                    System.out.println("\n⏰ 休息结束！开始新的番茄吧。");
                }
            }
        });
    }

    public void start() {
        System.out.println("=== " + Constants.APP_NAME + " v" + Constants.APP_VERSION + " ===");
        System.out.println("输入 help 查看可用命令\n");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();
            String args = parts.length > 1 ? parts[1] : "";

            switch (command) {
                case "help":
                    showHelp();
                    break;
                case "start":
                    startTimer();
                    break;
                case "pause":
                    timerService.pause();
                    System.out.println("计时器已暂停");
                    break;
                case "stop":
                    timerService.stop();
                    System.out.println("计时器已停止");
                    break;
                case "status":
                    showStatus();
                    break;
                case "add":
                    addTask(args);
                    break;
                case "list":
                    listTasks();
                    break;
                case "complete":
                    completeTask(args);
                    break;
                case "delete":
                    deleteTask(args);
                    break;
                case "stats":
                    showStatistics();
                    break;
                case "daily":
                    System.out.println(statisticsService.formatDailyReport());
                    break;
                case "weekly":
                    System.out.println(statisticsService.formatWeeklyReport());
                    break;
                case "exit":
                case "quit":
                    System.out.println("再见！");
                    return;
                default:
                    System.out.println("未知命令: " + command);
                    System.out.println("输入 help 查看可用命令");
            }
        }
    }

    private void showHelp() {
        System.out.println("可用命令:");
        System.out.println("  help          - 显示帮助信息");
        System.out.println("  start         - 开始番茄钟");
        System.out.println("  pause         - 暂停计时器");
        System.out.println("  stop          - 停止计时器");
        System.out.println("  status        - 显示计时器状态");
        System.out.println("  add <名称> [番茄数] - 添加任务");
        System.out.println("  list          - 列出所有任务");
        System.out.println("  complete <ID> - 完成任务");
        System.out.println("  delete <ID>   - 删除任务");
        System.out.println("  stats         - 显示统计信息");
        System.out.println("  daily         - 显示今日统计");
        System.out.println("  weekly        - 显示本周统计");
        System.out.println("  exit          - 退出程序");
    }

    private void startTimer() {
        timerService.start();
        System.out.println("番茄钟已开始！专注 " + Constants.POMODORO_DURATION + " 分钟");
    }

    private void showStatus() {
        System.out.println("状态: " + timerService.getState());
        System.out.println("类型: " + timerService.getCurrentType());
        System.out.println("剩余时间: " + timerService.getFormattedTime());
        System.out.println("已完成番茄: " + timerService.getCompletedPomodoros());
    }

    private void addTask(String args) {
        String[] parts = args.split("\\s+", 2);
        if (parts.length < 1 || parts[0].isEmpty()) {
            System.out.println("用法: add <任务名称> [预计番茄数]");
            return;
        }

        String title = parts[0];
        int pomodoros = 1;

        if (parts.length > 1) {
            try {
                pomodoros = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                System.out.println("番茄数必须是数字");
                return;
            }
        }

        Task task = taskService.addTask(title, pomodoros);
        System.out.println("任务已添加: " + task);
    }

    private void listTasks() {
        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("暂无任务");
            return;
        }

        System.out.println("任务列表:");
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            System.out.printf("%d. %s%n", i + 1, task);
        }
    }

    private void completeTask(String id) {
        if (id.isEmpty()) {
            System.out.println("用法: complete <任务ID>");
            return;
        }

        if (taskService.completeTask(id)) {
            System.out.println("任务已完成！");
        } else {
            System.out.println("未找到任务: " + id);
        }
    }

    private void deleteTask(String id) {
        if (id.isEmpty()) {
            System.out.println("用法: delete <任务ID>");
            return;
        }

        if (taskService.removeTask(id)) {
            System.out.println("任务已删除！");
        } else {
            System.out.println("未找到任务: " + id);
        }
    }

    private void showStatistics() {
        System.out.println("统计信息:");
        System.out.println("今日番茄: " + statisticsService.getTodayStatistics().getCompletedPomodoros());
        System.out.println("今日专注时间: " + statisticsService.getTodayStatistics().getTotalMinutes() + " 分钟");
    }
}
```

- [ ] **Step 2: 验证命令行界面编译**

运行: `mvn compile`
预期: BUILD SUCCESS

- [ ] **Step 3: 提交代码**

```bash
git add .
git commit -m "feat: 添加命令行界面(CommandLineUI)"
```

---

## Task 11: 打包配置

**Files:**
- Create: `pom.xml` (更新)
- Create: `build.bat` (Windows打包脚本)
- Create: `build.sh` (Linux/Mac打包脚本)

- [ ] **Step 1: 更新pom.xml添加jpackage插件**

在pom.xml的`<plugins>`部分添加：

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jpackage-maven-plugin</artifactId>
    <version>1.6.0</version>
    <configuration>
        <name>番茄时钟任务管理工具</name>
        <appVersion>1.0.0</appVersion>
        <vendor>番茄时钟</vendor>
        <destination>${project.build.directory}/dist</destination>
        <module>com.pomodoro/com.pomodoro.App</module>
        <jvmArgs>--add-exports java.desktop/sun.awt=ALL-UNNAMED</jvmArgs>
        <icon>${project.basedir}/src/main/resources/icons/app.ico</icon>
        <winMenu>true</winMenu>
        <winShortcut>true</winShortcut>
    </configuration>
</plugin>
```

- [ ] **Step 2: 创建Windows打包脚本**

```bat
@echo off
echo 正在构建项目...
call mvn clean package -DskipTests

echo 正在创建EXE安装包...
call mvn jpackage:jpackage

echo 打包完成！
echo 安装包位置: target/dist/
pause
```

- [ ] **Step 3: 创建Linux/Mac打包脚本**

```bash
#!/bin/bash
echo "正在构建项目..."
mvn clean package -DskipTests

echo "正在创建安装包..."
mvn jpackage:jpackage

echo "打包完成！"
echo "安装包位置: target/dist/"
```

- [ ] **Step 4: 创建应用图标目录**

```bash
mkdir -p src/main/resources/icons
mkdir -p src/main/resources/sounds
```

- [ ] **Step 5: 提交代码**

```bash
git add .
git commit -m "feat: 添加jpackage打包配置"
```

---

## Task 12: 最终验证和测试

- [ ] **Step 1: 编译整个项目**

运行: `mvn clean compile`
预期: BUILD SUCCESS

- [ ] **Step 2: 运行程序测试**

运行: `mvn exec:java -Dexec.mainClass="com.pomodoro.App"`
预期: 程序正常启动，显示GUI界面

- [ ] **Step 3: 测试命令行模式**

运行: `mvn exec:java -Dexec.mainClass="com.pomodoro.App" -Dexec.args="--cli"`
预期: 进入命令行界面，可以输入命令

- [ ] **Step 4: 打包测试**

运行: `build.bat` (Windows) 或 `./build.sh` (Linux/Mac)
预期: 生成exe安装包

- [ ] **Step 5: 最终提交**

```bash
git add .
git commit -m "feat: 完成番茄时钟任务管理工具开发"
```

---

## 执行计划

**两种执行选项:**

**1. Subagent-Driven (推荐)** - 我为每个任务分发一个新的子代理，任务之间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**选择哪种方式？**
