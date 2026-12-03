package com.spark.sportsacademy.Model;

import java.io.Serializable;

public class PaymentHistoryModel implements Serializable {
    
    private String paymentId;
    private String amount;
    private String date;
    private String status; // "Paid", "Pending", "Failed"
    private String method; // "Cash", "Online", "UPI", "Card"
    private String title;
    private String playerPhone;
    private String timestamp;

    public PaymentHistoryModel() {
        // Required for Firebase
    }

    public PaymentHistoryModel(String amount, String date, String status, String method, String title) {
        this.amount = amount;
        this.date = date;
        this.status = status;
        this.method = method;
        this.title = title;
    }

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPlayerPhone() {
        return playerPhone;
    }

    public void setPlayerPhone(String playerPhone) {
        this.playerPhone = playerPhone;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
