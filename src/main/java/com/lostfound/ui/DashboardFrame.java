package com.lostfound.ui;

import com.lostfound.model.User;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private final User user;
    public DashboardFrame(User user) {
        super("Lost & Found — Dashboard");
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JMenuBar mb = new JMenuBar();
        JMenu menu = new JMenu("\u2630"); // Unicode vertical 3 dots ⋮
        menu.setFont(menu.getFont().deriveFont(Font.BOLD, 18f));
        JMenuItem profileItem = new JMenuItem("View Profile");
        JMenuItem logoutItem = new JMenuItem("Logout");

        menu.add(profileItem);
        menu.addSeparator();
        menu.add(logoutItem);
        mb.add(menu);

        // open profile window
        profileItem.addActionListener(e -> new ProfileDialog(this, user).setVisible(true));

        // logout action
        logoutItem.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        setJMenuBar(mb);

        JLabel top = new JLabel("Hello, " + user.name);
        top.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        top.setFont(top.getFont().deriveFont(Font.BOLD, 18f));
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("Report Lost", new LostFormPanel(user));
        tabs.addTab("Report Found", new FoundFormPanel(user));
        tabs.addTab("Browse Lost", new ItemsTablePanel("LOST", user));
        tabs.addTab("Browse Found", new ItemsTablePanel("FOUND", user));
        tabs.addTab("Notifications", new NotificationPanel(user));
        tabs.addTab("Chat", new ChatPanel(user));
        add(tabs, BorderLayout.CENTER);
    }
}
