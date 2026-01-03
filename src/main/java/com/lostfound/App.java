package com.lostfound;

import java.awt.Color;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.lostfound.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLaf.setup(new FlatMacDarkLaf());
                UIManager.put("Component.arc", 20);
                UIManager.put("Button.arc", 25);
                UIManager.put("TextComponent.arc", 20);
                UIManager.put("TabbedPane.tabArc", 20);
                UIManager.put("Table.showHorizontalLines", false);
                UIManager.put("Table.showVerticalLines", false);
                UIManager.put("Table.selectionBackground", new Color(60,130,230));

            } catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }
}
