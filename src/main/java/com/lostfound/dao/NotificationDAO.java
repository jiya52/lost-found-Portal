package com.lostfound.dao;

import com.lostfound.model.Notification;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public List<Notification> getUserNotifications(int userId) throws SQLException {
        String sql = "SELECT * FROM notifications WHERE user_id=? ORDER BY created_at DESC";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            List<Notification> list = new ArrayList<>();
            while (rs.next()) {
                Notification n = new Notification();
                n.id = rs.getInt("id");
                n.userId = rs.getInt("user_id");
                n.matchId = rs.getInt("match_id");
                n.message = rs.getString("message");
                n.seen = rs.getBoolean("seen");
                n.createdAt = rs.getTimestamp("created_at");
                list.add(n);
            }
            return list;
        }
    }

    public void markAsSeen(int notifId) throws SQLException {
        try (PreparedStatement ps = DB.get().prepareStatement("UPDATE notifications SET seen=TRUE WHERE id=?")) {
            ps.setInt(1, notifId);
            ps.executeUpdate();
        }
    }
}
