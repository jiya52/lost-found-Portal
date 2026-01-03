package com.lostfound.ui.components;

import javax.swing.*;
import java.awt.*;

public class ToastManager {
    public static void show(String text) {
        JWindow toast = new JWindow();
        JLabel label = new JLabel(text);
        label.setBorder(BorderFactory.createEmptyBorder(10,16,10,16));
        toast.add(label);
        toast.pack();

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int x = screen.width - toast.getWidth() - 20;
        int y = screen.height - toast.getHeight() - 60;
        toast.setLocation(x, y);

        new Thread(() -> {
            toast.setOpacity(0f);
            toast.setVisible(true);
            try {
                for (int i=0; i<10; i++) {
                    float op = Math.min(1f, i/10f);
                    SwingUtilities.invokeLater(() -> toast.setOpacity(op));
                    Thread.sleep(25);
                }
                Thread.sleep(1800);
                for (int i=10; i>=0; i--) {
                    float op = Math.max(0f, i/10f);
                    SwingUtilities.invokeLater(() -> toast.setOpacity(op));
                    Thread.sleep(25);
                }
                SwingUtilities.invokeLater(toast::dispose);
            } catch (InterruptedException ignored) {}
        }).start();
    }
}
