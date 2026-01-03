package com.lostfound.dao;

import java.sql.*;

public class ReturnsDAO {
    public void record(int itemId, int finderId, int ownerId, String photoPath) throws SQLException {
        String sql = "INSERT INTO returns(item_id,finder_id,owner_id,photo_path) VALUES(?,?,?,?)";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, finderId);
            ps.setInt(3, ownerId);
            ps.setString(4, photoPath);
            ps.executeUpdate();
        }
    }
}
