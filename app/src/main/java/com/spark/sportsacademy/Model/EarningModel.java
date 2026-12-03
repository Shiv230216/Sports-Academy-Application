package com.spark.sportsacademy.Model;

public class EarningModel {

    private String id; // Firebase key (optional)
    private String title;
    private String subtitle;
    private String date;
    private String amount;
    private String status;
    private String description; // optional
    private String month; // e.g., 2025-09 for filtering
    private String type; // e.g., Academic, Misc, Other
    private String academyId; // For filtering
    private String studentPhone; // For deletion (Academic/Misc)
    private String category; // For deletion (Misc)

    // Empty constructor required for Firebase
    public EarningModel() {
    }

    // Constructor
    public EarningModel(String title, String subtitle, String date, String amount, String status, String type) {
        this.title = title;
        this.subtitle = subtitle;
        this.date = date;
        this.amount = amount;
        this.status = status;
        this.type = type;
    }

    // Getters & Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getAcademyId() {
        return academyId;
    }

    public void setAcademyId(String academyId) {
        this.academyId = academyId;
    }

    public String getStudentPhone() {
        return studentPhone;
    }

    public void setStudentPhone(String studentPhone) {
        this.studentPhone = studentPhone;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
