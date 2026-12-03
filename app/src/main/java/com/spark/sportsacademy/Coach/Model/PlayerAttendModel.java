package com.spark.sportsacademy.Coach.Model;

public class PlayerAttendModel {

    private String id;
    private String name;
    private String phone;
    private String session; // Added for session filtering
    private String ageGroup;
    private String remarks;
    private boolean isPresent;
    private boolean statusSaved; // To retain state on scroll

    public PlayerAttendModel() {}

    public PlayerAttendModel(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.session = "";
        this.remarks = "";
        this.isPresent = true;
        this.statusSaved = true;
    }

    // ----------- Getters & Setters -----------

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSession() { return session; }
    public void setSession(String session) { this.session = session; }

    public String getAgeGroup() { return ageGroup; }
    public void setAgeGroup(String ageGroup) { this.ageGroup = ageGroup; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public boolean isPresent() { return isPresent; }
    public void setPresent(boolean present) { isPresent = present; }

    public boolean getStatusSaved() { return statusSaved; }
    public void setStatusSaved(boolean statusSaved) { this.statusSaved = statusSaved; }
}
