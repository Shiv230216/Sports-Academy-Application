package com.spark.sportsacademy.Model;

public class ExpenseModel {
    private String category;
    private String title;
    private String date;
    private String amount;
    private String description;
    private String status;
    private String id;
    private String categoryIcon;

    public ExpenseModel() {
    }

    public ExpenseModel(String id, String category, String title, String date, String amount, String description, String status, String categoryIcon) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.description = description;
        this.status = status;
        this.categoryIcon = categoryIcon;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ExpenseModel(String category, String title, String date, String amount, String description, String status, String categoryIcon) {
        this.category = category;
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.description = description;
        this.status = status;
        this.categoryIcon = categoryIcon;
    }

    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getCategoryIcon() { return categoryIcon; }
}
