package com.lostfound.model;

import java.sql.Timestamp;

public class Notification {
    public int id;
    public int userId;
    public int matchId;
    public String message;
    public boolean seen;
    public Timestamp createdAt;
}
