package com.lostfound.dao;

import com.lostfound.model.User;
import java.sql.*;

public class UserDAO {
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email=?";
        try (PreparedStatement ps = DB.get().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.id = rs.getInt("id");
                    u.name = rs.getString("name");
                    u.email = rs.getString("email");
                    u.passwordHash = rs.getString("password_hash");
                    return u;
                }
            }
        }
        return null;
    }

    public User create(String name, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users(name,email,password_hash) VALUES(?,?,?)";
        try (PreparedStatement ps = DB.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    User u = new User();
                    u.id = id; u.name = name; u.email = email; u.passwordHash = passwordHash;
                    return u;
                }
            }
        }
        throw new SQLException("Failed to create user");
    }
}
