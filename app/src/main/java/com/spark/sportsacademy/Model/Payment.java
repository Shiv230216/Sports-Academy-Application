package com.spark.sportsacademy.Model;

public class Payment {
    private String date;
    private String amount;
    private String method;
    private String status;

    public Payment(String date, String amount, String method, String status) {
        this.date = date;
        this.amount = amount;
        this.method = method;
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public String getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public String getStatus() {
        return status;
    }
}
