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