package com.spark.sportsacademy.Coach.Model;

public class Student {

    private String name;
    private String phone;          // Firebase key (mobile number)
    private String sport;
    private String session;        // Morning / Evening
    private String gender;
    private String academyId;

    private String guardianName;
    private String guardianPhone;
    private String guardianEmail;
    private String guardianRelation;
    private String ageGroup;
    private boolean active;


    private String paidFees;       // Changed from int to String
    private String remainingFees;  // Changed from int to String
    private String totalFees;      // Changed from int to String

    // No-arg constructor required by Firebase
    public Student() {}

    public Student(String name, String phone, String sport, String session, String gender,
                   String academyId, String guardianName, String guardianPhone,
                   String guardianEmail, String guardianRelation,
                   String paidFees, String remainingFees, String totalFees) {


        this.name = name;
        this.phone = phone;
        this.sport = sport;
        this.session = session;
        this.gender = gender;
        this.academyId = academyId;

        this.guardianName = guardianName;
        this.guardianPhone = guardianPhone;
        this.guardianEmail = guardianEmail;
        this.guardianRelation = guardianRelation;


        this.paidFees = paidFees;
        this.remainingFees = remainingFees;
        this.totalFees = totalFees;
    }

    // ---------- Getters ----------
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getSport() { return sport; }
    public String getSession() { return session; }
    public String getGender() { return gender; }
    public String getAcademyId() { return academyId; }

    public String getGuardianName() { return guardianName; }
    public String getGuardianPhone() { return guardianPhone; }
    public String getGuardianEmail() { return guardianEmail; }
    public String getGuardianRelation() { return guardianRelation; }


    public String getPaidFees() { return paidFees; }
    public String getRemainingFees() { return remainingFees; }
    public String getTotalFees() { return totalFees; }

    // ---------- Setters ----------
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setSport(String sport) { this.sport = sport; }
    public void setSession(String session) { this.session = session; }
    public void setGender(String gender) { this.gender = gender; }
    public void setAcademyId(String academyId) { this.academyId = academyId; }

    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }
    public void setGuardianPhone(String guardianPhone) { this.guardianPhone = guardianPhone; }
    public void setGuardianEmail(String guardianEmail) { this.guardianEmail = guardianEmail; }
    public void setGuardianRelation(String guardianRelation) { this.guardianRelation = guardianRelation; }

    public String getAgeGroup() { return ageGroup; }
    public void setAgeGroup(String ageGroup) { this.ageGroup = ageGroup; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }


    public void setPaidFees(String paidFees) { this.paidFees = paidFees; }
    public void setRemainingFees(String remainingFees) { this.remainingFees = remainingFees; }
    public void setTotalFees(String totalFees) { this.totalFees = totalFees; }

    @Override
    public String toString() {
        return "Student{" +
                "name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", sport='" + sport + '\'' +
                ", session='" + session + '\'' +
                ", academyId='" + academyId + '\'' +
                '}';
    }
}
