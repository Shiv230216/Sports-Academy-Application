package com.spark.sportsacademy.Coach.Model;

public class Announcement {
    private String title;
    private String body;
    private String author;
    private String time;
    private String priority;

    public Announcement(String title, String body, String author, String time, String priority) {
        this.title = title;
        this.body = body;
        this.author = author;
        this.time = time;
        this.priority = priority;
    }

    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getAuthor() { return author; }
    public String getTime() { return time; }
    public String getPriority() { return priority; }
}
