package com.lostfound.ui;

import com.lostfound.dao.DB;
import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class ChatPanel extends JPanel {

    private final User user;
    private final JComboBox<String> matchBox = new JComboBox<>();
    private final JTextArea chat = new JTextArea();
    private final JTextField input = new JTextField();
    private final JButton send = new JButton("Send");
    private int matchId = -1;
    private Map<Integer, String> userNames = new HashMap<>();

    public ChatPanel(User user) {
        this.user = user;

        setLayout(new MigLayout("fill, wrap 1, insets 10", "[grow]", "[]5[]5[grow]5[]"));

        // Header with title and dropdown in same row
        JPanel headerPanel = new JPanel(new MigLayout("fill", "[][][grow]", "[]"));
        JLabel head = new JLabel("💬 Chat Center");
        head.setFont(head.getFont().deriveFont(Font.BOLD, 18f));
        headerPanel.add(head, "");
        headerPanel.add(new JLabel("  |  Select Match:"), "gapleft 15");
        headerPanel.add(matchBox, "growx, gapleft 5");
        add(headerPanel, "growx");

        // Separator
        add(new JSeparator(), "growx, gaptop 5, gapbottom 5");

        // Chat area - takes all remaining space
        chat.setEditable(false);
        chat.setLineWrap(true);
        chat.setWrapStyleWord(true);
        chat.setBackground(new Color(245, 245, 245));
        chat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chat.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(chat);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scrollPane, "grow, height 100%");

        // Input bar at bottom
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        bar.add(input, BorderLayout.CENTER);

        send.setBackground(new Color(0, 120, 255));
        send.setForeground(Color.white);
        send.setFocusPainted(false);
        send.setFont(send.getFont().deriveFont(Font.BOLD));
        bar.add(send, BorderLayout.EAST);

        add(bar, "growx");

        loadMatches();

        matchBox.addActionListener(e -> {
            if (matchBox.getSelectedIndex() > 0) {
                String selected = (String) matchBox.getSelectedItem();
                if (selected != null && selected.contains(":")) {
                    matchId = Integer.parseInt(selected.split(":")[0].trim());
                    loadMessages();
                }
            } else {
                chat.setText("");
                matchId = -1;
            }
        });

        send.addActionListener(e -> sendMsg());
        input.addActionListener(e -> sendMsg());

        // Auto-refresh messages every 3 seconds
        Timer timer = new Timer(3000, e -> {
            if (matchId > 0) {
                loadMessages();
            }
        });
        timer.start();
    }

    private void loadMatches() {
        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement(
                    "SELECT m.id, l.name AS lost, f.name AS found, lu.name AS luser, fu.name AS fuser, " +
                    "lu.id AS luid, fu.id AS fuid " +
                    "FROM matches m " +
                    "JOIN lost_items l ON m.lost_item_id=l.id " +
                    "JOIN found_items f ON m.found_item_id=f.id " +
                    "JOIN users lu ON l.user_id=lu.id " +
                    "JOIN users fu ON f.user_id=fu.id " +
                    "WHERE lu.id=? OR fu.id=?");

            ps.setInt(1, user.id);
            ps.setInt(2, user.id);

            ResultSet rs = ps.executeQuery();

            matchBox.removeAllItems();
            matchBox.addItem("-- Select a match to chat --");

            while (rs.next()) {
                int mid = rs.getInt("id");
                String lostItem = rs.getString("lost");
                String foundItem = rs.getString("found");
                String lostUser = rs.getString("luser");
                String foundUser = rs.getString("fuser");
                
                // Cache user IDs and names for chat display
                userNames.put(rs.getInt("luid"), lostUser);
                userNames.put(rs.getInt("fuid"), foundUser);

                String display = mid + ": \"" + lostItem + "\" (Lost by " + lostUser + ") ↔ \"" 
                               + foundItem + "\" (Found by " + foundUser + ")";
                matchBox.addItem(display);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading matches: " + ex.getMessage());
        }
    }

    private void loadMessages() {
        chat.setText("");

        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement(
                    "SELECT m.*, u.name as username " +
                    "FROM messages m " +
                    "JOIN users u ON m.from_user_id = u.id " +
                    "WHERE m.match_id=? " +
                    "ORDER BY m.created_at");
            ps.setInt(1, matchId);

            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                int fromUserId = rs.getInt("from_user_id");
                String username = rs.getString("username");
                String content = rs.getString("content");
                String timestamp = rs.getTimestamp("created_at").toString().substring(11, 16);

                if (fromUserId == user.id) {
                    sb.append(String.format("[%s] You: %s\n", timestamp, content));
                } else {
                    sb.append(String.format("[%s] %s: %s\n", timestamp, username, content));
                }
            }

            chat.setText(sb.toString());
            
            // Auto-scroll to bottom
            SwingUtilities.invokeLater(() -> {
                chat.setCaretPosition(chat.getDocument().getLength());
            });

        } catch (Exception ex) {
            ex.printStackTrace();
            chat.setText("Error loading messages: " + ex.getMessage());
        }
    }

    private void sendMsg() {
        String msg = input.getText().trim();
        if (msg.isEmpty() || matchId <= 0) {
            if (matchId <= 0) {
                JOptionPane.showMessageDialog(this, "Please select a match first");
            }
            return;
        }

        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO messages(match_id, from_user_id, content) VALUES (?, ?, ?)");

            ps.setInt(1, matchId);
            ps.setInt(2, user.id);
            ps.setString(3, msg);
            ps.executeUpdate();

            input.setText("");
            loadMessages();

            // Send notification to other user
            notifyOtherUser();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error sending message: " + ex.getMessage());
        }
    }

    private void notifyOtherUser() {
        try (Connection c = DB.get()) {
            // Get the other user in this match
            PreparedStatement ps = c.prepareStatement(
                    "SELECT l.user_id as luid, f.user_id as fuid " +
                    "FROM matches m " +
                    "JOIN lost_items l ON m.lost_item_id=l.id " +
                    "JOIN found_items f ON m.found_item_id=f.id " +
                    "WHERE m.id=?");
            ps.setInt(1, matchId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int lostUserId = rs.getInt("luid");
                int foundUserId = rs.getInt("fuid");
                int otherUserId = (user.id == lostUserId) ? foundUserId : lostUserId;

                // Create notification
                PreparedStatement notif = c.prepareStatement(
                        "INSERT INTO notifications(user_id, match_id, message, seen) VALUES (?,?,?,FALSE)");
                notif.setInt(1, otherUserId);
                notif.setInt(2, matchId);
                notif.setString(3, "New message from " + user.name);
                notif.executeUpdate();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}