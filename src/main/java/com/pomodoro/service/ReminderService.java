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