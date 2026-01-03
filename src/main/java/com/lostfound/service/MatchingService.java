package com.lostfound.service;

import com.lostfound.dao.FoundItemDAO;
import com.lostfound.dao.MatchDAO;
import com.lostfound.model.Item;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class MatchingService {

    private final FoundItemDAO itemDAO = new FoundItemDAO();
    private final MatchDAO matchDAO = new MatchDAO();

    public List<Integer> matchForLost(Item lost) throws SQLException {
        System.out.println("=== MATCHING SERVICE DEBUG ===");
        System.out.println("Looking for matches for lost item: " + lost.name + " (Category: " + lost.category + ")");
        
        // CRITICAL FIX: Handle null eventDate
        if (lost.eventDate == null) {
            System.err.println("ERROR: Lost item has null event date. Using current date.");
            lost.eventDate = java.time.LocalDate.now();
        }
        
        // Search for found items with same category
        List<Item> candidates = new FoundItemDAO().search(
                null,
                lost.category,
                null,  // Don't filter by location in initial search
                lost.eventDate.minusDays(7),
                lost.eventDate.plusDays(7)
        );

        System.out.println("Found " + candidates.size() + " candidate items to match against");

        Set<String> lostTokens = tokens(lost.name + " " + lost.description);
        Map<Integer, Double> scores = new HashMap<>();

        for (Item f : candidates) {
            System.out.println("  Checking found item: " + f.name + " (ID: " + f.id + ")");
            
            // Skip if already returned
            if (f.isReturned) {
                System.out.println("    -> Skipped (already returned)");
                continue;
            }

            Set<String> foundTokens = tokens(f.name + " " + f.description);
            
            // Calculate text similarity
            double jaccard = jaccard(lostTokens, foundTokens);
            System.out.println("    -> Text similarity (Jaccard): " + jaccard);
            
            // CRITICAL FIX: Lower threshold for initial matching
            if (jaccard < 0.05) {
                System.out.println("    -> Skipped (too low similarity)");
                continue;
            }

            double score = jaccard;

            // Category must match exactly
            if (!lost.category.equalsIgnoreCase(f.category)) {
                System.out.println("    -> Skipped (category mismatch)");
                continue;
            } else {
                score += 0.3;
                System.out.println("    -> Category match bonus: +0.3");
            }

            // Location similarity
            if (lost.location != null && f.location != null) {
                if (lost.location.equalsIgnoreCase(f.location)) {
                    score += 0.25;
                    System.out.println("    -> Exact location match: +0.25");
                } else if (locationsRelated(lost.location, f.location)) {
                    score += 0.15;
                    System.out.println("    -> Similar location: +0.15");
                }
            }

            // Name similarity
            Set<String> lostNameTokens = tokens(lost.name);
            Set<String> foundNameTokens = tokens(f.name);
            double nameJaccard = jaccard(lostNameTokens, foundNameTokens);
            
            if (nameJaccard > 0.3) {
                score += 0.2;
                System.out.println("    -> Name similarity bonus: +0.2");
            }

            // Date proximity bonus
            if (lost.eventDate != null && f.eventDate != null) {
                long daysDiff = Math.abs(
                    java.time.temporal.ChronoUnit.DAYS.between(lost.eventDate, f.eventDate)
                );
                if (daysDiff <= 1) {
                    score += 0.15;
                    System.out.println("    -> Date proximity (same/next day): +0.15");
                } else if (daysDiff <= 3) {
                    score += 0.1;
                    System.out.println("    -> Date proximity (within 3 days): +0.1");
                }
            }

            System.out.println("    -> FINAL SCORE: " + score);

            // CRITICAL FIX: Lower threshold to 0.4 for better matching
            if (score >= 0.4) {
                System.out.println("    -> ✓ MATCH ACCEPTED - Saving to database");
                try {
                    saveMatch(lost.id, f.id, score);
                    scores.put(f.id, score);
                } catch (SQLException e) {
                    System.err.println("    -> ✗ ERROR saving match: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("    -> Skipped (score below threshold of 0.4)");
            }
        }

        System.out.println("Total matches found: " + scores.size());
        System.out.println("=== END MATCHING DEBUG ===\n");

        return scores.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private boolean locationsRelated(String loc1, String loc2) {
        String l1 = loc1.toLowerCase().trim();
        String l2 = loc2.toLowerCase().trim();
        
        if (l1.contains(l2) || l2.contains(l1)) return true;
        
        Set<String> t1 = new HashSet<>(Arrays.asList(l1.split("\\s+")));
        Set<String> t2 = new HashSet<>(Arrays.asList(l2.split("\\s+")));
        t1.retainAll(t2);
        
        return t1.size() > 0;
    }

    private Set<String> tokens(String text) {
        if (text == null) return Collections.emptySet();
        return Arrays.stream(text.toLowerCase()
                .replaceAll("[^a-z0-9 ]", " ")
                .split("\\s+"))
                .filter(s -> s.length() > 2 && !STOP.contains(s))
                .collect(Collectors.toSet());
    }

    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) inter.size() / union.size();
    }

    private static final Set<String> STOP =
            Set.of("the", "and", "for", "with", "from", "this", "that", "have", "has", "your");

    private void saveMatch(int lostId, int foundId, double score) throws SQLException {
        System.out.println("    >> saveMatch called: lostId=" + lostId + ", foundId=" + foundId + ", score=" + score);
        
        // CRITICAL FIX: Use try-with-resources to ensure proper connection handling
        try (Connection conn = com.lostfound.dao.DB.get()) {
            
            // Check for duplicates
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT COUNT(*) FROM matches WHERE lost_item_id=? AND found_item_id=?"
            )) {
                check.setInt(1, lostId);
                check.setInt(2, foundId);
                ResultSet rc = check.executeQuery();
                rc.next();
                if (rc.getInt(1) > 0) {
                    System.out.println("    >> Match already exists, skipping");
                    return;
                }
            }

            // Insert match
            int matchId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO matches(lost_item_id, found_item_id, score) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            )) {
                ps.setInt(1, lostId);
                ps.setInt(2, foundId);
                ps.setDouble(3, score);
                
                int rowsAffected = ps.executeUpdate();
                System.out.println("    >> INSERT executed, rows affected: " + rowsAffected);

                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    matchId = rs.getInt(1);
                    System.out.println("    >> Match inserted with ID: " + matchId);
                } else {
                    throw new SQLException("Failed to get match ID after insert");
                }
            }

            // Fetch user IDs
            int lostUserId = getUserId(conn, "lost_items", lostId);
            int foundUserId = getUserId(conn, "found_items", foundId);
            
            System.out.println("    >> Lost item owner: userId=" + lostUserId);
            System.out.println("    >> Found item owner: userId=" + foundUserId);

            if (lostUserId == 0 || foundUserId == 0) {
                System.err.println("    >> ERROR: Could not find user IDs for items");
                return;
            }

            // Create notifications for both users
            try (PreparedStatement pn = conn.prepareStatement(
                    "INSERT INTO notifications(user_id, match_id, message, seen) VALUES (?, ?, ?, FALSE)"
            )) {
                // Notify lost item owner
                pn.setInt(1, lostUserId);
                pn.setInt(2, matchId);
                pn.setString(3, " Match found! A found item may match your lost item.");
                int n1 = pn.executeUpdate();
                System.out.println("    >> Notification sent to lost item owner (rows: " + n1 + ")");

                // Notify found item owner
                pn.setInt(1, foundUserId);
                pn.setInt(2, matchId);
                pn.setString(3, " Match found! Someone may have lost an item you found.");
                int n2 = pn.executeUpdate();
                System.out.println("    >> Notification sent to found item owner (rows: " + n2 + ")");
            }

            System.out.println("    >> ✓ Match and notifications saved successfully!");

        } catch (SQLException e) {
            System.err.println("    >> ✗ ERROR in saveMatch: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private int getUserId(Connection conn, String table, int itemId) throws SQLException {
        try (PreparedStatement p = conn.prepareStatement(
                "SELECT user_id FROM " + table + " WHERE id=?"
        )) {
            p.setInt(1, itemId);
            ResultSet r = p.executeQuery();
            if (r.next()) {
                return r.getInt(1);
            } else {
                System.err.println("    >> WARNING: No user_id found for " + table + " id=" + itemId);
                return 0;
            }
        }
    }
}