package com.spark.sportsacademy.Model;

public class CoachPayoutReportModel {
    private String trainerName;
    private String trainerPhone;
    private String session;
    private int fullDayCoachCount;
    private int halfDayCoachCount;
    private int fullDayUmpireCount;
    private int halfDayUmpireCount;
    private double baseRate;
    private double fullDayRate;
    private double halfDayRate;
    private double paidAmount;
    private String status; // Paid or Unpaid
    private int regularSessions;
    
    // New Fields for Enhanced Rates
    private String rateType; // "Session", "Per Day", "Monthly"
    private double perDayRate;
    private double monthlyRate;

    public CoachPayoutReportModel(String trainerName, String trainerPhone) {
        this.trainerName = trainerName;
        this.trainerPhone = trainerPhone;
        this.status = "Unpaid"; // Default
    }

    public String getTrainerName() { return trainerName; }
    public String getTrainerPhone() { return trainerPhone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSession() { return session; }
    public void setSession(String session) { this.session = session; }

    public int getFullDayCoachCount() { return fullDayCoachCount; }
    public void setFullDayCoachCount(int count) { this.fullDayCoachCount = count; }

    public int getHalfDayCoachCount() { return halfDayCoachCount; }
    public void setHalfDayCoachCount(int count) { this.halfDayCoachCount = count; }

    public int getFullDayUmpireCount() { return fullDayUmpireCount; }
    public void setFullDayUmpireCount(int count) { this.fullDayUmpireCount = count; }

    public int getHalfDayUmpireCount() { return halfDayUmpireCount; }
    public void setHalfDayUmpireCount(int count) { this.halfDayUmpireCount = count; }

    public double getBaseRate() { return baseRate; }
    public void setBaseRate(double baseRate) { this.baseRate = baseRate; }

    public double getFullDayRate() { return fullDayRate; }
    public void setFullDayRate(double fullDayRate) { this.fullDayRate = fullDayRate; }

    public double getHalfDayRate() { return halfDayRate; }
    public void setHalfDayRate(double halfDayRate) { this.halfDayRate = halfDayRate; }

    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

    public int getRegularSessions() { return regularSessions; }
    public void setRegularSessions(int regularSessions) { this.regularSessions = regularSessions; }

    public String getRateType() { return rateType; }
    public void setRateType(String rateType) { this.rateType = rateType; }

    public double getPerDayRate() { return perDayRate; }
    public void setPerDayRate(double perDayRate) { this.perDayRate = perDayRate; }

    public double getMonthlyRate() { return monthlyRate; }
    public void setMonthlyRate(double monthlyRate) { this.monthlyRate = monthlyRate; }

    public double getBaseTotalAmt() {
        if ("Per Day".equalsIgnoreCase(rateType)) {
             // For Per Day, base calculation might be sessions * perDayRate
             return regularSessions * perDayRate;
        }
        return regularSessions * baseRate;
    }

    public int getHalfTotalCount() { return halfDayCoachCount + halfDayUmpireCount; }
    public double getHalfTotalAmt() { return getHalfTotalCount() * halfDayRate; }

    public int getFullTotalCount() { return fullDayCoachCount + fullDayUmpireCount; }
    public double getFullTotalAmt() { return getFullTotalCount() * fullDayRate; }

    public double getTotalEarned() {
        if ("Monthly".equalsIgnoreCase(rateType)) {
            return monthlyRate;
        } else if ("Per Day".equalsIgnoreCase(rateType)) {
            // Per Day Logic: (Sessions * PerDayRate) + (HalfDay * HalfRate) ... 
            // Assuming Per Day Rate applies to regular sessions
            return getBaseTotalAmt() + getFullTotalAmt() + getHalfTotalAmt();
        }
        // Default Session Wise
        return getBaseTotalAmt() + getFullTotalAmt() + getHalfTotalAmt();
    }

    public double getRemainingAmount() {
        return getTotalEarned() - paidAmount;
    }
}
