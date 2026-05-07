package com.pomodoro;

import com.pomodoro.ui.cli.CommandLineUI;
import com.pomodoro.ui.gui.MainFrame;
import com.pomodoro.ui.tray.SystemTrayManager;

import javax.swing.*;
import java.io.*;
import java.net.URL;

public class App {
    public static void main(String[] args) {
        extractRunScript();
        
        if (args.length > 0 && args[0].equals("--cli")) {
            CommandLineUI cli = new CommandLineUI();
            cli.start();
        } else {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                MainFrame frame = new MainFrame();
                frame.setVisible(true);

                if (SystemTrayManager.isSupported()) {
                    SystemTrayManager.init(frame);
                }
            });
        }
    }

    private static void extractRunScript() {
        try {
            URL resource = App.class.getResource("/run.bat");
            if (resource == null) {
                return;
            }
            
            String jarPath = App.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI().getPath();
            File jarDir = new File(jarPath).getParentFile();
            File batFile = new File(jarDir, "run.bat");
            
            if (!batFile.exists()) {
                try (InputStream is = resource.openStream();
                     FileOutputStream fos = new FileOutputStream(batFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, len);
                    }
                }
            }
        } catch (Exception e) {
            // 静默处理
        }
    }
}