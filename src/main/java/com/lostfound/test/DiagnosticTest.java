package com.lostfound.test;

import com.lostfound.dao.*;
import com.lostfound.model.Item;
import com.lostfound.model.User;
import com.lostfound.service.MatchingService;

import java.sql.*;
import java.time.LocalDate;

/**
 * DIAGNOSTIC TEST - Run this to identify the exact problem
 * 
 * To run: Right-click this file -> Run 'DiagnosticTest.main()'
 */
public class DiagnosticTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("LOST & FOUND DIAGNOSTIC TEST");
        System.out.println("========================================\n");
        
        try {
            // Test 1: Database Connection
            System.out.println("TEST 1: Database Connection");
            System.out.println("----------------------------");
            Connection conn = DB.get();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✓ Database connected successfully");
                System.out.println("  Database: " + conn.getCatalog());
            } else {
                System.out.println("✗ Database connection failed");
                return;
            }
            System.out.println();
            
            // Test 2: Check Tables Exist
            System.out.println("TEST 2: Table Structure");
            System.out.println("----------------------------");
            DatabaseMetaData meta = conn.getMetaData();
            String[] tables = {"users", "lost_items", "found_items", "matches", "messages", "notifications"};
            for (String table : tables) {
                ResultSet rs = meta.getTables(null, null, table, null);
                if (rs.next()) {
                    System.out.println("✓ Table '" + table + "' exists");
                } else {
                    System.out.println("✗ Table '" + table + "' MISSING!");
                }
            }
            System.out.println();
            
            // Test 3: Check Existing Data
            System.out.println("TEST 3: Existing Data");
            System.out.println("----------------------------");
            System.out.println("Users: " + countRows("users"));
            System.out.println("Lost items: " + countRows("lost_items"));
            System.out.println("Found items: " + countRows("found_items"));
            System.out.println("Matches: " + countRows("matches"));
            System.out.println("Messages: " + countRows("messages"));
            System.out.println("Notifications: " + countRows("notifications"));
            System.out.println();
            
            // Test 4: Create Test User
            System.out.println("TEST 4: Create Test Users");
            System.out.println("----------------------------");
            UserDAO userDAO = new UserDAO();
            
            User testUser1 = userDAO.findByEmail("diagnostic1@test.com");
            if (testUser1 == null) {
                testUser1 = userDAO.create("Diagnostic User 1", "diagnostic1@test.com", "test123");
                System.out.println("✓ Created test user 1: ID=" + testUser1.id);
            } else {
                System.out.println("✓ Test user 1 exists: ID=" + testUser1.id);
            }
            
            User testUser2 = userDAO.findByEmail("diagnostic2@test.com");
            if (testUser2 == null) {
                testUser2 = userDAO.create("Diagnostic User 2", "diagnostic2@test.com", "test123");
                System.out.println("✓ Created test user 2: ID=" + testUser2.id);
            } else {
                System.out.println("✓ Test user 2 exists: ID=" + testUser2.id);
            }
            System.out.println();
            
            // Test 5: Create Lost Item
            System.out.println("TEST 5: Create Lost Item");
            System.out.println("----------------------------");
            LostItemDAO lostDAO = new LostItemDAO();
            Item lostItem = new Item();
            lostItem.type = "LOST";
            lostItem.name = "Diagnostic Teddy Bear";
            lostItem.category = "Other";
            lostItem.description = "brown stuffed teddy bear for testing";
            lostItem.location = "test park";
            lostItem.eventDate = LocalDate.now();
            lostItem.userId = testUser1.id;
            lostItem.isReturned = false;
            
            lostItem = lostDAO.create(lostItem);
            System.out.println("✓ Lost item created: ID=" + lostItem.id);
            System.out.println("  Name: " + lostItem.name);
            System.out.println("  Category: " + lostItem.category);
            System.out.println("  Location: " + lostItem.location);
            System.out.println("  Date: " + lostItem.eventDate);
            System.out.println("  User ID: " + lostItem.userId);
            System.out.println();
            
            // Test 6: Create Found Item
            System.out.println("TEST 6: Create Found Item");
            System.out.println("----------------------------");
            FoundItemDAO foundDAO = new FoundItemDAO();
            Item foundItem = new Item();
            foundItem.type = "FOUND";
            foundItem.name = "Diagnostic Teddy";
            foundItem.category = "Other";
            foundItem.description = "stuffed brown bear toy found during test";
            foundItem.location = "test park area";
            foundItem.eventDate = LocalDate.now();
            foundItem.userId = testUser2.id;
            foundItem.isReturned = false;
            
            foundItem = foundDAO.create(foundItem);
            System.out.println("✓ Found item created: ID=" + foundItem.id);
            System.out.println("  Name: " + foundItem.name);
            System.out.println("  Category: " + foundItem.category);
            System.out.println("  Location: " + foundItem.location);
            System.out.println("  Date: " + foundItem.eventDate);
            System.out.println("  User ID: " + foundItem.userId);
            System.out.println();
            
            // Test 7: Run Matching Service
            System.out.println("TEST 7: Run Matching Service");
            System.out.println("----------------------------");
            MatchingService matchingService = new MatchingService();
            
            try {
                java.util.List<Integer> matches = matchingService.matchForLost(lostItem);
                System.out.println("✓ Matching completed");
                System.out.println("  Matches found: " + matches.size());
                
                if (matches.isEmpty()) {
                    System.out.println("  ⚠ WARNING: No matches found!");
                    System.out.println("  This means the matching algorithm didn't find suitable candidates.");
                }
            } catch (Exception e) {
                System.out.println("✗ Matching FAILED with exception:");
                e.printStackTrace();
            }
            System.out.println();
            
            // Test 8: Verify Matches in Database
            System.out.println("TEST 8: Verify Matches in Database");
            System.out.println("----------------------------");
            int matchCount = countRows("matches");
            System.out.println("Total matches in database: " + matchCount);
            
            if (matchCount > 0) {
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(
                    "SELECT m.id, m.lost_item_id, m.found_item_id, m.score, " +
                    "l.name as lost_name, f.name as found_name " +
                    "FROM matches m " +
                    "JOIN lost_items l ON m.lost_item_id = l.id " +
                    "JOIN found_items f ON m.found_item_id = f.id " +
                    "ORDER BY m.id DESC LIMIT 5"
                );
                
                System.out.println("\nRecent matches:");
                while (rs.next()) {
                    System.out.println("  Match ID " + rs.getInt("id") + ": " +
                        rs.getString("lost_name") + " (Lost #" + rs.getInt("lost_item_id") + ") ↔ " +
                        rs.getString("found_name") + " (Found #" + rs.getInt("found_item_id") + ")" +
                        " [Score: " + rs.getDouble("score") + "]");
                }
            } else {
                System.out.println("⚠ No matches found in database!");
            }
            System.out.println();
            
            // Test 9: Verify Notifications
            System.out.println("TEST 9: Verify Notifications");
            System.out.println("----------------------------");
            int notifCount = countRows("notifications");
            System.out.println("Total notifications: " + notifCount);
            
            if (notifCount > 0) {
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(
                    "SELECT n.id, n.user_id, n.message, u.name " +
                    "FROM notifications n " +
                    "JOIN users u ON n.user_id = u.id " +
                    "ORDER BY n.id DESC LIMIT 5"
                );
                
                System.out.println("\nRecent notifications:");
                while (rs.next()) {
                    System.out.println("  Notif ID " + rs.getInt("id") + 
                        " for " + rs.getString("name") + 
                        ": " + rs.getString("message"));
                }
            }
            System.out.println();
            
            // Final Summary
            System.out.println("========================================");
            System.out.println("DIAGNOSTIC SUMMARY");
            System.out.println("========================================");
            
            if (matchCount > 0) {
                System.out.println("✓ GOOD: Matches are being created");
                System.out.println("  If chat dropdown is empty, the problem is in ChatPanel.loadMatches()");
            } else {
                System.out.println("✗ PROBLEM: Matches are NOT being created");
                System.out.println("  Check the matching service debug output above");
                System.out.println("  Common causes:");
                System.out.println("  - Items don't have matching categories");
                System.out.println("  - Event dates are too far apart (>7 days)");
                System.out.println("  - Text similarity too low");
                System.out.println("  - Items marked as returned");
            }
            
        } catch (Exception e) {
            System.out.println("\n✗ FATAL ERROR:");
            e.printStackTrace();
        }
    }
    
    private static int countRows(String table) {
        try (Connection conn = DB.get();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("  Error counting " + table + ": " + e.getMessage());
            return -1;
        }
    }
}