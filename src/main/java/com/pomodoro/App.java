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