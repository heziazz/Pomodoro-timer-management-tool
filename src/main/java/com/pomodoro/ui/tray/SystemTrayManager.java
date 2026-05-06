package com.pomodoro.ui.tray;

import javax.swing.*;

public class SystemTrayManager {
    public static boolean isSupported() {
        return java.awt.SystemTray.isSupported();
    }

    public static void init(JFrame frame) {
        // 系统托盘初始化逻辑
        System.out.println("系统托盘初始化");
    }
}