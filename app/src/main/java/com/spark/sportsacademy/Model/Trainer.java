// File: app/src/main/java/com/spark/academyapp/Model/Trainer.java
package com.spark.sportsacademy.Model;

import java.io.Serializable;

public class Trainer implements Serializable {
    private String id;                    // Firebase key = cleaned phone
    private Object academyId;             // REQUIRED
    private String name;
    private String sport;
    private Object phone;
    private String email;
    private String sessionType;
    private double baseAmount;
    private double halfDayAmount;
    private double fullDayAmount;
    private double monthlyAmount;
    private String profileUrl;
    private String rateType;              // "Per Day", "Session", "Monthly"
    private double perDayAmount;

    // Empty constructor required for Firebase
    public Trainer() {}

    // Constructor
    public Trainer(String name, String sport, String phone, String email, String sessionType,
                   double baseAmount, double halfDayAmount, double fullDayAmount) {
        this.name = name;
        this.sport = sport;
        this.phone = phone;
        this.email = email;
        this.sessionType = sessionType;
        this.baseAmount = baseAmount;
        this.halfDayAmount = halfDayAmount;
        this.fullDayAmount = fullDayAmount;
    }

    // GETTERS
    public String getId() { return id; }
    public String getAcademyId() {
        return academyId == null ? "" : String.valueOf(academyId);
    }
    public String getName() { return name; }
    public String getSport() { return sport; }
    public String getPhone() {
        return phone == null ? "" : String.valueOf(phone);
    }
    public String getEmail() { return email; }
    public String getSessionType() { return sessionType; }
    public double getBaseAmount() { return baseAmount; }
    public double getHalfDayAmount() { return halfDayAmount; }
    public double getFullDayAmount() { return fullDayAmount; }
    public double getMonthlyAmount() { return monthlyAmount; }
    public String getProfileUrl() { return profileUrl; }

    // SETTERS
    public void setId(String id) { this.id = id; }
    public void setAcademyId(Object academyId) { this.academyId = academyId; }
    public void setName(String name) { this.name = name; }
    public void setSport(String sport) { this.sport = sport; }
    public void setPhone(Object phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }
    public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }
    public void setHalfDayAmount(double halfDayAmount) { this.halfDayAmount = halfDayAmount; }
    public void setFullDayAmount(double fullDayAmount) { this.fullDayAmount = fullDayAmount; }
    public void setMonthlyAmount(double monthlyAmount) { this.monthlyAmount = monthlyAmount; }
    public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }
    
    public String getRateType() { return rateType; }
    public void setRateType(String rateType) { this.rateType = rateType; }
    public double getPerDayAmount() { return perDayAmount; }
    public void setPerDayAmount(double perDayAmount) { this.perDayAmount = perDayAmount; }
}