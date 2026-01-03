package com.lostfound.dao;

import com.lostfound.model.Match;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {
    public void save(int lostId, int foundId, double score) throws SQLException {
        String sql = "INSERT INTO matches(lost_item_id,found_item_id,score) VALUES(?,?,?)";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, lostId);
            ps.setInt(2, foundId);
            ps.setDouble(3, score);
            ps.executeUpdate();
        }
    }

    public List<Match> forLostItem(int lostId) throws SQLException {
        String sql = "SELECT * FROM matches WHERE lost_item_id=? ORDER BY score DESC";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, lostId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Match> list = new ArrayList<>();
                while (rs.next()) {
                    Match m = new Match();
                    m.id = rs.getInt("id");
                    m.lostItemId = rs.getInt("lost_item_id");
                    m.foundItemId = rs.getInt("found_item_id");
                    m.score = rs.getDouble("score");
                    list.add(m);
                }
                return list;
            }
        }
    }
}
