package com.lostfound.model;

import java.time.LocalDate;

public class Item {
    public int id;
    public String type; // LOST or FOUND
    public String name;
    public String category;
    public String description;
    public String location;
    public LocalDate eventDate;
    public String imagePath;
    public int userId;
    public boolean isReturned;
}
