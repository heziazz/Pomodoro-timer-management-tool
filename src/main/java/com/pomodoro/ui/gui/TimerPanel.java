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