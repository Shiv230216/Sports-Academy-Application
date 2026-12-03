package com.spark.sportsacademy.service;

public class NotificationData {
    private String title;
    private String body;
    private String type;
    private String imageUrl;

    public NotificationData(String title, String body, String type, String imageUrl) {
        this.title = title;
        this.body = body;
        this.type = type;
        this.imageUrl = imageUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
