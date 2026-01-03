package com.lostfound.dao;

import com.lostfound.model.Item;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FoundItemDAO {

    private Item fromRS(ResultSet rs) throws SQLException {
        Item i = new Item();
        i.id = rs.getInt("id");
        i.name = rs.getString("name");
        i.category = rs.getString("category");
        i.description = rs.getString("description");
        i.location = rs.getString("location");
        Date d = rs.getDate("event_date");
        i.eventDate = (d == null ? null : d.toLocalDate());
        i.imagePath = rs.getString("image_path");
        i.userId = rs.getInt("user_id");
        i.isReturned = rs.getBoolean("is_returned");
        return i;
    }

    public Item create(Item i) throws SQLException {
        String sql = "INSERT INTO found_items(name,category,description,location,event_date,image_path,user_id,is_returned) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DB.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.name);
            ps.setString(2, i.category);
            ps.setString(3, i.description);
            ps.setString(4, i.location);
            ps.setDate(5, i.eventDate == null ? null : Date.valueOf(i.eventDate));
            ps.setString(6, i.imagePath);
            ps.setInt(7, i.userId);
            ps.setBoolean(8, i.isReturned);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) i.id = rs.getInt(1);
            }
            return i;
        }
    }

    public List<Item> search(String q, String category, String location, LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT * FROM found_items WHERE 1=1 ");
        ArrayList<Object> params = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sb.append("AND (LOWER(name) LIKE ? OR LOWER(description) LIKE ?) ");
            params.add("%" + q.toLowerCase() + "%");
            params.add("%" + q.toLowerCase() + "%");
        }
        if (category != null && !category.isBlank()) { sb.append("AND category=? "); params.add(category); }
        if (location != null && !location.isBlank()) { sb.append("AND location=? "); params.add(location); }
        if (from != null) { sb.append("AND event_date >= ? "); params.add(Date.valueOf(from)); }
        if (to != null) { sb.append("AND event_date <= ? "); params.add(Date.valueOf(to)); }
        sb.append("ORDER BY created_at ASC");

        try (PreparedStatement ps = DB.get().prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                ArrayList<Item> list = new ArrayList<>();
                while (rs.next()) list.add(fromRS(rs));
                return list;
            }
        }
    }
}
