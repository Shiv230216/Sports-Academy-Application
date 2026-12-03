package com.spark.sportsacademy.Model;

import java.io.Serializable;

public class MiscFeeModel implements Serializable {
    
    private String id;
    private String title;
    private String amount;
    private String description;
    private String date;
    private String month; // Format: yyyy-MM
    private String academyId;
    private String playerPhone; // For individual player fees
    private boolean isForAll; // true if fee is for all players
    private long timestamp;
    private String status;
    private String method;
    private String key;

    public MiscFeeModel() {}


    public MiscFeeModel(String id, String title, String amount, String description, 
                        String date, String month, String academyId, String playerPhone, 
                        boolean isForAll, long timestamp) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.month = month;
        this.academyId = academyId;
        this.playerPhone = playerPhone;
        this.isForAll = isForAll;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public String getAcademyId() { return academyId; }
    public void setAcademyId(String academyId) { this.academyId = academyId; }

    public String getPlayerPhone() { return playerPhone; }
    public void setPlayerPhone(String playerPhone) { this.playerPhone = playerPhone; }

    public boolean isForAll() { return isForAll; }
    public void setForAll(boolean forAll) { isForAll = forAll; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
}

