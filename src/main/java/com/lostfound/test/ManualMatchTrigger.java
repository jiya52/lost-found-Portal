package com.lostfound.test;

import com.lostfound.dao.*;
import com.lostfound.model.Item;
import com.lostfound.service.MatchingService;
import java.sql.*;
import java.util.List;

/**
 * MANUAL MATCH TRIGGER
 * Run this to create matches for ALL existing items in the database
 */
public class ManualMatchTrigger {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("MANUAL MATCH TRIGGER");
        System.out.println("========================================\n");
        
        try {
            // Get all lost items
            System.out.println("Finding all lost items...");
            Connection conn = DB.get();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM lost_items WHERE is_returned = FALSE");
            
            MatchingService matchingService = new MatchingService();
            int totalMatches = 0;
            int itemCount = 0;
            
            while (rs.next()) {
                itemCount++;
                Item lostItem = new Item();
                lostItem.id = rs.getInt("id");
                lostItem.name = rs.getString("name");
                lostItem.category = rs.getString("category");
                lostItem.description = rs.getString("description");
                lostItem.location = rs.getString("location");
                Date d = rs.getDate("event_date");
                lostItem.eventDate = (d == null ? java.time.LocalDate.now() : d.toLocalDate());
                lostItem.userId = rs.getInt("user_id");
                lostItem.isReturned = rs.getBoolean("is_returned");
                
                System.out.println("\n" + itemCount + ". Processing: " + lostItem.name + " (ID: " + lostItem.id + ")");
                
                try {
                    List<Integer> matches = matchingService.matchForLost(lostItem);
                    totalMatches += matches.size();
                    System.out.println("   → Found " + matches.size() + " match(es)");
                } catch (Exception e) {
                    System.err.println("   → ERROR: " + e.getMessage());
                }
            }
            
            conn.close();
            
            System.out.println("\n========================================");
            System.out.println("SUMMARY");
            System.out.println("========================================");
            System.out.println("Lost items processed: " + itemCount);
            System.out.println("Total matches created: " + totalMatches);
            System.out.println("\nNow check:");
            System.out.println("1. Run: SELECT * FROM matches;");
            System.out.println("2. Run: SELECT * FROM notifications;");
            System.out.println("3. Open the app and go to Chat tab");
            
        } catch (Exception e) {
            System.err.println("FATAL ERROR:");
            e.printStackTrace();
        }
    }
}