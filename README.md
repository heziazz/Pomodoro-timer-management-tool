# 番茄时钟任务管理工具

一个功能完整的番茄时钟任务管理工具，支持GUI和命令行两种模式，可打包成exe文件。

## 功能特性

- 🍅 **番茄钟计时器** - 25分钟工作 + 5分钟休息 + 15分钟长休息
- 📋 **任务管理** - 添加、编辑、删除、完成任务
- 📊 **统计报告** - 每日/每周番茄钟完成统计
- 🔔 **提醒功能** - 声音提醒 + 弹窗提醒
- 💾 **数据持久化** - JSON格式存储到本地文件
- 🖥️ **GUI界面** - Java Swing图形界面
- ⌨️ **命令行界面** - 纯文本交互模式
- 🎯 **系统托盘** - 最小化到系统托盘运行
- 📦 **打包支持** - 使用jpackage打包成exe

## 快速开始

### 运行程序

**GUI模式（默认）：**
```bash
mvn exec:java -Dexec.mainClass="com.pomodoro.App"
```

**命令行模式：**
```bash
mvn exec:java -Dexec.mainClass="com.pomodoro.App" -Dexec.args="--cli"
```

### 打包成exe

**Windows：**
```bash
build.bat
```

**Linux/Mac：**
```bash
./build.sh
```

打包后的安装包位于 `target/dist/` 目录。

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
│   ├── icons/                                      # 图标文件
│   │   └── app.png
│   └── sounds/                                     # 声音文件
├── pom.xml                                         # Maven配置
├── build.bat                                       # Windows打包脚本
├── build.sh                                        # Linux/Mac打包脚本
└── README.md                                       # 本文档
```

## 核心模块说明

### 1. 数据模型层 (model/)

**Task.java** - 任务模型
- 属性：id, title, description, estimatedPomodoros, completedPomodoros, completed, createdAt, completedAt
- 方法：incrementCompletedPomodoros(), toString()

**PomodoroRecord.java** - 番茄钟记录
- 属性：id, taskId, startTime, endTime, durationMinutes, completed

**Statistics.java** - 统计数据
- 属性：date, totalPomodoros, completedPomodoros, totalMinutes, taskPomodoros
- 方法：addPomodoro(taskId, minutes)

### 2. 业务逻辑层 (service/)

**TimerService.java** - 计时器服务
- 状态：IDLE, RUNNING, PAUSED, BREAK
- 类型：POMODORO, SHORT_BREAK, LONG_BREAK
- 方法：start(), pause(), stop(), getFormattedTime(), getProgress()
- 监听器：TimerListener (onTick, onStateChange, onComplete)

**TaskService.java** - 任务管理服务
- 方法：addTask(), removeTask(), findTask(), getAllTasks(), getPendingTasks(), completeTask(), incrementPomodoro(), updateTask()

**StatisticsService.java** - 统计服务
- 方法：recordPomodoro(), getTodayStatistics(), getWeeklyStatistics(), formatDailyReport(), formatWeeklyReport()

**ReminderService.java** - 提醒服务
- 方法：showReminder(), showPomodoroComplete(), showBreakComplete()
- 配置：setSoundEnabled(), setPopupEnabled()

### 3. 数据持久化层 (storage/)

**DataStorage.java** - 数据存储
- 使用Jackson进行JSON序列化/反序列化
- 数据存储位置：`~/.pomodoro/`
- 文件：tasks.json, records.json, config.json

### 4. 界面层 (ui/)

**GUI界面 (gui/)**
- MainFrame.java - 主窗口，包含三个选项卡
- TimerPanel.java - 计时器面板，显示倒计时和控制按钮
- TaskPanel.java - 任务面板，任务列表和管理按钮
- StatisticsPanel.java - 统计面板，显示今日和本周统计

**命令行界面 (cli/)**
- CommandLineUI.java - 命令行交互界面
- 支持命令：help, start, pause, stop, status, add, list, complete, delete, stats, daily, weekly, exit

**系统托盘 (tray/)**
- SystemTrayManager.java - 系统托盘管理
- 功能：最小化到托盘，显示主窗口，退出应用

### 5. 工具类 (util/)

**Constants.java** - 常量定义
- 番茄钟时间设置：POMODORO_DURATION=25, SHORT_BREAK_DURATION=5, LONG_BREAK_DURATION=15
- 数据文件路径：DATA_DIR=~/.pomodoro, TASKS_FILE, RECORDS_FILE, CONFIG_FILE
- 应用信息：APP_NAME, APP_VERSION

**SoundPlayer.java** - 声音播放
- 方法：playNotification(), playMultipleBeeps()
- 支持自定义声音文件和系统蜂鸣声

## 常见修改场景

### 1. 修改番茄钟时间

编辑 `src/main/java/com/pomodoro/util/Constants.java`：

```java
// 番茄钟时间设置（分钟）
public static final int POMODORO_DURATION = 25;        // 工作时间
public static final int SHORT_BREAK_DURATION = 5;      // 短休息时间
public static final int LONG_BREAK_DURATION = 15;      // 长休息时间
public static final int POMODOROS_BEFORE_LONG_BREAK = 4; // 长休息前的番茄数
```

### 2. 修改数据存储位置

编辑 `src/main/java/com/pomodoro/util/Constants.java`：

```java
// 数据文件路径
public static final String DATA_DIR = System.getProperty("user.home") + "/.pomodoro";
public static final String TASKS_FILE = DATA_DIR + "/tasks.json";
public static final String RECORDS_FILE = DATA_DIR + "/records.json";
public static final String CONFIG_FILE = DATA_DIR + "/config.json";
```

### 3. 修改窗口大小

编辑 `src/main/java/com/pomodoro/ui/gui/MainFrame.java`：

```java
public MainFrame() {
    setTitle(Constants.APP_NAME);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(800, 600);  // 修改这里的宽度和高度
    setLocationRelativeTo(null);
    // ...
}
```

### 4. 修改字体样式

编辑 `src/main/java/com/pomodoro/ui/gui/TimerPanel.java`：

```java
timeLabel = new JLabel("25:00", SwingConstants.CENTER);
timeLabel.setFont(new Font("Monospaced", Font.BOLD, 72));  // 修改字体
stateLabel = new JLabel("准备开始", SwingConstants.CENTER);
stateLabel.setFont(new Font("SansSerif", Font.PLAIN, 16)); // 修改字体
```

### 5. 添加自定义声音

将声音文件（.wav格式）放入 `src/main/resources/sounds/` 目录，命名为 `notification.wav`。

### 6. 修改提醒消息

编辑 `src/main/java/com/pomodoro/service/ReminderService.java`：

```java
public void showPomodoroComplete() {
    showReminder("番茄完成", "恭喜完成一个番茄！休息一下吧。"); // 修改这里的文字
}

public void showBreakComplete() {
    showReminder("休息结束", "休息时间结束，开始新的番茄吧！"); // 修改这里的文字
}
```

### 7. 添加新的命令行命令

编辑 `src/main/java/com/pomodoro/ui/cli/CommandLineUI.java`，在switch语句中添加新命令：

```java
switch (command) {
    case "help":
        showHelp();
        break;
    case "start":
        startTimer();
        break;
    // 在这里添加新命令
    case "mycommand":
        myCommand(args);
        break;
    // ...
}
```

### 8. 修改统计报告格式

编辑 `src/main/java/com/pomodoro/service/StatisticsService.java`：

```java
public String formatDailyReport() {
    Statistics stats = getTodayStatistics();
    StringBuilder sb = new StringBuilder();
    sb.append("=== 今日统计 ===\n");
    // 修改这里的格式
    sb.append("完成番茄数: ").append(stats.getCompletedPomodoros()).append("\n");
    sb.append("总专注时间: ").append(stats.getTotalMinutes()).append(" 分钟\n");
    // ...
}
```

### 9. 添加新的GUI面板

1. 在 `src/main/java/com/pomodoro/ui/gui/` 目录创建新的Panel类
2. 在 `MainFrame.java` 中添加新的选项卡：

```java
private void initComponents() {
    setLayout(new BorderLayout());
    JTabbedPane tabbedPane = new JTabbedPane();

    timerPanel = new TimerPanel(timerService, taskService);
    taskPanel = new TaskPanel(taskService);
    statisticsPanel = new StatisticsPanel(statisticsService);
    myNewPanel = new MyNewPanel();  // 添加新面板

    tabbedPane.addTab("番茄钟", timerPanel);
    tabbedPane.addTab("任务管理", taskPanel);
    tabbedPane.addTab("统计报告", statisticsPanel);
    tabbedPane.addTab("我的面板", myNewPanel);  // 添加新选项卡

    add(tabbedPane, BorderLayout.CENTER);
}
```

### 10. 修改打包配置

编辑 `pom.xml` 中的jpackage插件配置：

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
        <icon>${project.basedir}/src/main/resources/icons/app.png</icon>
        <winMenu>true</winMenu>
        <winShortcut>true</winShortcut>
    </configuration>
</plugin>
```

## 技术栈

- **Java 17** - 编程语言
- **Java Swing** - GUI框架
- **Jackson** - JSON序列化/反序列化
- **Maven** - 构建工具
- **jpackage** - 打包工具

## 依赖项

```xml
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
```

## 数据存储

数据以JSON格式存储在用户主目录下的 `.pomodoro` 文件夹中：

- `tasks.json` - 任务列表
- `records.json` - 番茄钟记录
- `config.json` - 配置文件（预留）

## 命令行命令

| 命令 | 说明 |
|------|------|
| help | 显示帮助信息 |
| start | 开始番茄钟 |
| pause | 暂停计时器 |
| stop | 停止计时器 |
| status | 显示计时器状态 |
| add <名称> [番茄数] | 添加任务 |
| list | 列出所有任务 |
| complete <ID> | 完成任务 |
| delete <ID> | 删除任务 |
| stats | 显示统计信息 |
| daily | 显示今日统计 |
| weekly | 显示本周统计 |
| exit | 退出程序 |

## 故障排除

### 1. 编译失败

确保已安装Java 17和Maven：
```bash
java -version
mvn -version
```

### 2. 运行时报错

检查数据目录权限：
```bash
ls -la ~/.pomodoro
```

### 3. 打包失败

确保已安装JDK 17+，jpackage需要：
```bash
jpackage --version
```

### 4. 声音播放失败

检查声音文件是否存在：
```bash
ls src/main/resources/sounds/
```

如果没有声音文件，程序会自动使用系统蜂鸣声。

## 版本历史

- **v1.0.0** (2026-05-06) - 初始版本
  - 基础番茄钟功能
  - 任务管理
  - 统计报告
  - 提醒功能
  - 数据持久化
  - GUI界面
  - 命令行界面
  - 系统托盘支持
  - jpackage打包配置

## 许可证

MIT License

## 联系方式

如有问题或建议，请提交Issue或Pull Request。
