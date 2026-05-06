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
            }

            @Override
            public void onStateChange(TimerService.TimerState state) {
            }

            @Override
            public void onComplete(TimerService.TimerType type) {
                if (type == TimerService.TimerType.POMODORO) {
                    System.out.println("\n番茄完成！休息一下吧。");
                } else {
                    System.out.println("\n休息结束！开始新的番茄吧。");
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
