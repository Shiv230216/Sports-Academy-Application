package com.spark.sportsacademy.Model;

import java.io.Serializable;

public class PlayerModel implements Serializable {

    private String id;
    private String name;
    private String guardianName;
    private Object guardianPhone;
    private String guardianRelation;
    private String guardianEmail;
    private Object phone;
    private String session;
    private String sport;
    private String ageGroup;
    private String profileUrl;
    private boolean present;
    private String attendance;
    private String academyId;
    private boolean active;
    private String dob;
    private String gender;
    private String address;
    private String feeType;
    private String registrationDate;
    private String feeDueDate;
    private String fromDate;
    private String toDate;
    private String adhar;

    // Handle Long / String safely
    private Object paidFees;
    private Object remainingFees;
    private Object totalFees;
    
    // UI State
    private boolean selected;

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }

    public PlayerModel() {}

    // -------- GETTERS & SETTERS --------

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }

    public String getGuardianPhone() {
        return guardianPhone == null ? "" : String.valueOf(guardianPhone);
    }
    public void setGuardianPhone(Object guardianPhone) { this.guardianPhone = guardianPhone; }

    public String getGuardianRelation() { return guardianRelation; }
    public void setGuardianRelation(String guardianRelation) { this.guardianRelation = guardianRelation; }

    public String getGuardianEmail() { return guardianEmail; }
    public void setGuardianEmail(String guardianEmail) { this.guardianEmail = guardianEmail; }

    public String getPhone() {
        return phone == null ? "" : String.valueOf(phone);
    }
    public void setPhone(Object phone) { this.phone = phone; }

    public String getSession() { return session; }
    public void setSession(String session) { this.session = session; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getAgeGroup() { return ageGroup; }
    public void setAgeGroup(String ageGroup) { this.ageGroup = ageGroup; }

    public String getProfileUrl() { return profileUrl; }
    public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }

    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }

    public String getAttendance() { return attendance; }
    public void setAttendance(String attendance) { this.attendance = attendance; }

    public String getAcademyId() { return academyId; }
    public void setAcademyId(String academyId) { this.academyId = academyId; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getFeeType() { return feeType; }
    public void setFeeType(String feeType) { this.feeType = feeType; }

    // -------- SAFE NUMERIC GETTERS --------
    public String getPaidFees() {
        return paidFees == null ? "0" : String.valueOf(paidFees);
    }

    public void setPaidFees(Object paidFees) {
        this.paidFees = paidFees;
    }

    public String getRemainingFees() {
        return remainingFees == null ? "0" : String.valueOf(remainingFees);
    }

    public void setRemainingFees(Object remainingFees) {
        this.remainingFees = remainingFees;
    }

    public String getTotalFees() {
        return totalFees == null ? "0" : String.valueOf(totalFees);
    }

    public void setTotalFees(Object totalFees) {
        this.totalFees = totalFees;
    }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }

    public String getFeeDueDate() { return feeDueDate; }
    public void setFeeDueDate(String feeDueDate) { this.feeDueDate = feeDueDate; }

    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }

    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }

    public String getAdhar() { return adhar; }
    public void setAdhar(String adhar) { this.adhar = adhar; }

    public String getAadharUrl() { return aadharUrl; }
    public void setAadharUrl(String aadharUrl) { this.aadharUrl = aadharUrl; }

    // Declare the new field as well
    private String aadharUrl;
}
