package com.lostfound.ui;

import com.lostfound.dao.DB;
import com.lostfound.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;

public class NotificationPanel extends JPanel {
    private final User user;
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);
    private final JButton markAllRead = new JButton("Mark All as Read");
    private final JLabel countLabel = new JLabel("0 unread");

    public NotificationPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("🔔 Notifications");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        headerPanel.add(title, BorderLayout.WEST);
        
        countLabel.setFont(countLabel.getFont().deriveFont(Font.BOLD, 14f));
        countLabel.setForeground(new Color(0, 120, 215));
        headerPanel.add(countLabel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // List configuration
        list.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        list.setCellRenderer(new NotificationCellRenderer());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        markAllRead.setBackground(new Color(0, 120, 255));
        markAllRead.setForeground(Color.WHITE);
        markAllRead.setFocusPainted(false);
        bottomPanel.add(markAllRead);
        add(bottomPanel, BorderLayout.SOUTH);

        // Mark all as read button
        markAllRead.addActionListener(e -> markAllAsRead());

        // Mark individual notification as read on click
        list.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = list.locationToIndex(evt.getPoint());
                    if (index >= 0) {
                        markNotificationAsRead(index);
                    }
                }
            }
        });

        // Auto-refresh every 5 seconds
        Timer timer = new Timer(5000, e -> load());
        timer.start();
        
        load();
    }

    private void load() {
        model.clear();
        int unreadCount = 0;

        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement(
                "SELECT id, message, created_at, seen FROM notifications " +
                "WHERE user_id=? ORDER BY created_at DESC LIMIT 50");
            ps.setInt(1, user.id);
            ResultSet rs = ps.executeQuery();
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm");
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String message = rs.getString("message");
                String time = sdf.format(rs.getTimestamp("created_at"));
                boolean seen = rs.getBoolean("seen");
                
                if (!seen) unreadCount++;
                
                String prefix = seen ? "   " : "🔵 ";
                String display = prefix + message + " (" + time + ")";
                model.addElement(id + "|" + display);
            }
            
            if (model.isEmpty()) {
                model.addElement("0|   No notifications yet");
            }
            
            countLabel.setText(unreadCount + " unread");
            
        } catch (Exception ex) {
            ex.printStackTrace();
            model.addElement("0|   Error loading notifications: " + ex.getMessage());
        }
    }

    private void markAllAsRead() {
        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement(
                "UPDATE notifications SET seen=TRUE WHERE user_id=? AND seen=FALSE");
            ps.setInt(1, user.id);
            int updated = ps.executeUpdate();
            
            if (updated > 0) {
                load();
                JOptionPane.showMessageDialog(this, 
                    updated + " notification(s) marked as read", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markNotificationAsRead(int index) {
        String item = model.getElementAt(index);
        String[] parts = item.split("\\|", 2);
        int notifId = Integer.parseInt(parts[0]);
        
        if (notifId == 0) return;  // Skip placeholder items
        
        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement(
                "UPDATE notifications SET seen=TRUE WHERE id=?");
            ps.setInt(1, notifId);
            ps.executeUpdate();
            load();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Custom cell renderer to show unread notifications in bold
    private static class NotificationCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            String text = value.toString();
            if (text.contains("|")) {
                String display = text.split("\\|", 2)[1];
                setText(display);
                
                if (display.startsWith("🔵")) {
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
            }
            
            return this;
        }
    }
}