package com.lostfound.dao;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatsDAO {
    public int countUsers() throws SQLException { 
        return count("SELECT COUNT(*) FROM users"); 
    }
    
    // CRITICAL FIX: Count from separate tables
    public int countItems(String type) throws SQLException { 
        if ("LOST".equals(type)) {
            return count("SELECT COUNT(*) FROM lost_items");
        } else if ("FOUND".equals(type)) {
            return count("SELECT COUNT(*) FROM found_items");
        }
        return 0;
    }
    
    public int countMatches() throws SQLException { 
        return count("SELECT COUNT(*) FROM matches"); 
    }
    
    public int countReturns() throws SQLException { 
        return count("SELECT COUNT(*) FROM returns"); 
    }

    private int count(String sql) throws SQLException {
        try (Statement st = DB.get().createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            rs.next(); 
            return rs.getInt(1);
        }
    }

    public Map<String,Integer> itemsByCategory() throws SQLException {
        // CRITICAL FIX: Query both lost and found tables
        String sql = "SELECT category, COUNT(*) c FROM (" +
                    "  SELECT category FROM lost_items " +
                    "  UNION ALL " +
                    "  SELECT category FROM found_items" +
                    ") AS all_items GROUP BY category ORDER BY c DESC";
        
        Map<String,Integer> m = new LinkedHashMap<>();
        try (Statement st = DB.get().createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                m.put(rs.getString(1), rs.getInt(2));
            }
        }
        return m;
    }

    public Map<String,Integer> reportsByMonth() throws SQLException {
        // CRITICAL FIX: Query both lost and found tables
        String sql = "SELECT DATE_FORMAT(created_at,'%Y-%m') m, COUNT(*) c FROM (" +
                    "  SELECT created_at FROM lost_items " +
                    "  UNION ALL " +
                    "  SELECT created_at FROM found_items" +
                    ") AS all_items GROUP BY m ORDER BY m ASC";
        
        Map<String,Integer> m = new LinkedHashMap<>();
        try (Statement st = DB.get().createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                m.put(rs.getString(1), rs.getInt(2));
            }
        }
        return m;
    }
}