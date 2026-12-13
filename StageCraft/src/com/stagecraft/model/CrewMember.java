package com.stagecraft.model;

/**
 * Abstract class representing behind-the-scenes production crew members.
 * Extends ProductionMember and establishes crew-specific attributes.
 */
public abstract class CrewMember extends ProductionMember {
    private static final long serialVersionUID = 1L;

    private String department;
    private int experienceYears;

    public CrewMember(String memberId, String name, String contactInfo, double baseCompensation,
                      String department, int experienceYears) {
        super(memberId, name, contactInfo, baseCompensation);
        this.department = department;
        this.experienceYears = Math.max(0, experienceYears);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = Math.max(0, experienceYears);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Dept: %-15s | Exp: %2d yrs",
                department, experienceYears);
    }
}

