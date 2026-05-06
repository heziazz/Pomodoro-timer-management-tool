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

        Image image = Toolkit.getDefaultToolkit().getImage(
            SystemTrayManager.class.getResource("/icons/tray.png"));

        if (image == null) {
            image = createDefaultIcon();
        }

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
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = img.createGraphics();

        g2d.setColor(java.awt.Color.RED);
        g2d.fillOval(2, 2, 12, 12);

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
