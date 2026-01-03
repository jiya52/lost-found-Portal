package com.lostfound.model;

import java.sql.Timestamp;

public class Message {
    public int id;
    public int matchId;
    public int fromUserId;
    public String content;
    public String username;  // Added for display
    public Timestamp createdAt;
    public boolean seen;
}