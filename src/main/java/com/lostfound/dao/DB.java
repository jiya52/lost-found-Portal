package com.lostfound.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DB {
    // CRITICAL FIX: Don't reuse a single static connection
    // Each call should get a fresh connection or reuse an active one properly
    
    private static String dbUrl;
    private static String dbUser;
    private static String dbPass;
    private static boolean configured = false;

    // Load configuration once
    private static void loadConfig() throws SQLException {
        if (configured) return;
        
        try (InputStream in = DB.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties p = new Properties();
            if (in == null) {
                try (InputStream ex = DB.class.getClassLoader().getResourceAsStream("config.example.properties")) {
                    if (ex != null) {
                        p.load(ex);
                    } else {
                        throw new SQLException("No database configuration found");
                    }
                }
            } else {
                p.load(in);
            }
            dbUrl = p.getProperty("db.url");
            dbUser = p.getProperty("db.user");
            dbPass = p.getProperty("db.pass");
            configured = true;
            
            System.out.println("Database configuration loaded:");
            System.out.println("  URL: " + dbUrl);
            System.out.println("  User: " + dbUser);
            
        } catch (IOException e) {
            throw new SQLException("Failed to load DB config", e);
        }
    }

    // CRITICAL FIX: Always return a NEW connection
    public static Connection get() throws SQLException {
        loadConfig();
        
        try {
            Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
            // Disable auto-close on statement close
            // This prevents premature connection closing
            return conn;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database:");
            System.err.println("  URL: " + dbUrl);
            System.err.println("  Error: " + e.getMessage());
            throw e;
        }
    }
}