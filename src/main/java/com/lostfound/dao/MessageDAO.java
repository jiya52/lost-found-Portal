package com.lostfound.dao;

import com.lostfound.model.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {
    
    public void send(int matchId, int fromUser, String content) throws SQLException {
        String sql = "INSERT INTO messages(match_id, from_user_id, content) VALUES(?,?,?)";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, matchId);
            ps.setInt(2, fromUser);
            ps.setString(3, content);
            ps.executeUpdate();
        }
    }

    public List<Message> loadThread(int matchId) throws SQLException {
        String sql = "SELECT m.*, u.name as username " +
                     "FROM messages m " +
                     "JOIN users u ON m.from_user_id = u.id " +
                     "WHERE m.match_id=? " +
                     "ORDER BY m.created_at ASC";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, matchId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Message> list = new ArrayList<>();
                while (rs.next()) {
                    Message m = new Message();
                    m.id = rs.getInt("id");
                    m.matchId = rs.getInt("match_id");
                    m.fromUserId = rs.getInt("from_user_id");
                    m.content = rs.getString("content");
                    m.username = rs.getString("username");
                    m.createdAt = rs.getTimestamp("created_at");
                    list.add(m);
                }
                return list;
            }
        }
    }

    public int getUnreadCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages m " +
                     "JOIN matches ma ON m.match_id = ma.id " +
                     "JOIN lost_items l ON ma.lost_item_id = l.id " +
                     "JOIN found_items f ON ma.found_item_id = f.id " +
                     "WHERE (l.user_id = ? OR f.user_id = ?) " +
                     "AND m.from_user_id != ? " +
                     "AND m.seen = FALSE";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void markAsSeen(int matchId, int userId) throws SQLException {
        String sql = "UPDATE messages SET seen = TRUE " +
                     "WHERE match_id = ? AND from_user_id != ?";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, matchId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}