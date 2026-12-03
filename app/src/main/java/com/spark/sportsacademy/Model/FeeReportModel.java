package com.spark.sportsacademy.Model;

import java.io.Serializable;

public class FeeReportModel implements Serializable {
    private String playerPhone;
    private String playerName;
    private String profileUrl;
    private String feeTitle;
    private String amount;
    private String status;
    private String date; // Payment/Record date
    private String month;
    private String fromDate;
    private String toDate;
    private String dueDate;
    private String academyId;
    private String totalRemaining;

    public FeeReportModel() {}

    // Getters and Setters
    public String getPlayerPhone() { return playerPhone; }
    public void setPlayerPhone(String playerPhone) { this.playerPhone = playerPhone; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public String getProfileUrl() { return profileUrl; }
    public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }

    public String getFeeTitle() { return feeTitle; }
    public void setFeeTitle(String feeTitle) { this.feeTitle = feeTitle; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }

    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getAcademyId() { return academyId; }
    public void setAcademyId(String academyId) { this.academyId = academyId; }

    public String getTotalRemaining() { return totalRemaining; }
    public void setTotalRemaining(String totalRemaining) { this.totalRemaining = totalRemaining; }
}
