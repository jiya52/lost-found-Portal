package com.lostfound.ui;

import com.lostfound.dao.DB;
import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;

public class ChatDialog extends JDialog {
    private final JTextArea chatArea = new JTextArea();
    private final JTextField inputField = new JTextField();
    private final JButton sendBtn = new JButton("Send");
    private final User currentUser;
    private final int matchId;

    public ChatDialog(Window owner, User currentUser, int matchId) {
        super(owner, "Private Chat", ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        this.matchId = matchId;

        setSize(500, 400);
        setLocationRelativeTo(owner);
        setLayout(new MigLayout("fill, wrap 1", "[grow]", "[grow][]"));

        chatArea.setEditable(false);
        add(new JScrollPane(chatArea), "grow");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);
        add(bottom, "growx");

        sendBtn.addActionListener(e -> sendMessage());
        loadMessages();
    }

    private void loadMessages() {
        try (Connection conn = DB.get();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM messages WHERE match_id=? ORDER BY created_at ASC")) {
            ps.setInt(1, matchId);
            ResultSet rs = ps.executeQuery();
            StringBuilder sb = new StringBuilder();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            while (rs.next()) {
                int uid = rs.getInt("from_user_id");
                String sender = (uid == currentUser.id) ? "You" : "User " + uid;
                sb.append("[").append(sender).append("] ")
                  .append(rs.getString("content")).append("\n");
            }
            chatArea.setText(sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        String msg = inputField.getText().trim();
        if (msg.isBlank()) return;
        try (Connection conn = DB.get();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO messages(match_id,from_user_id,content) VALUES(?,?,?)")) {
            ps.setInt(1, matchId);
            ps.setInt(2, currentUser.id);
            ps.setString(3, msg);
            ps.executeUpdate();
            inputField.setText("");
            loadMessages();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
