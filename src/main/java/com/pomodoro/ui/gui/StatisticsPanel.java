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