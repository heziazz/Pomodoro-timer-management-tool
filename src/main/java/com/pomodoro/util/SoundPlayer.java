package com.pomodoro.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class SoundPlayer {
    private static final String SOUND_DIR = "/sounds/";

    public static void playNotification() {
        try {
            // 尝试播放自定义声音文件
            InputStream soundStream = SoundPlayer.class.getResourceAsStream(SOUND_DIR + "notification.wav");
            if (soundStream != null) {
                playFromStream(soundStream);
            } else {
                // 使用系统蜂鸣声
                playBeep();
            }
        } catch (Exception e) {
            // 如果播放失败，使用系统蜂鸣声
            playBeep();
        }
    }

    private static void playFromStream(InputStream stream) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(stream)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
        }
    }

    private static void playBeep() {
        java.awt.Toolkit.getDefaultToolkit().beep();
    }

    public static void playMultipleBeeps(int count) {
        Thread t = new Thread(() -> {
            for (int i = 0; i < count; i++) {
                playBeep();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }
}