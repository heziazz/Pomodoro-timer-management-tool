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