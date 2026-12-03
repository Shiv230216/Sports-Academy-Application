package com.spark.sportsacademy.Model;

public class ExpensesModel {
    private String name;
    private String baseAmount;
    private String session;
    private String halfDayCoach;

    public ExpensesModel(String name, String baseAmount, String session, String halfDayCoach) {
        this.name = name;
        this.baseAmount = baseAmount;
        this.session = session;
        this.halfDayCoach = halfDayCoach;
    }

    public String getName() { return name; }
    public String getBaseAmount() { return baseAmount; }
    public String getSession() { return session; }
    public String getHalfDayCoach() { return halfDayCoach; }
}
