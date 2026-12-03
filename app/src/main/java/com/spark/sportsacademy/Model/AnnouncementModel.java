package com.spark.sportsacademy.Model;

public class AnnouncementModel {

    private String id;
    private String title;
    private String description;
    private String date;
    private String imageUrl;

    public AnnouncementModel() {
        // Required for Firebase
    }

    public AnnouncementModel(String id, String title, String description, String date, String imageUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.imageUrl = imageUrl;
    }
    
    // Maintain compatibility if needed, or just use the new one everywhere.
    // I'll keep the old one for now to avoid breaking other unknown usages, chaining to the new one with null
    public AnnouncementModel(String id, String title, String description, String date) {
        this(id, title, description, date, null);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
