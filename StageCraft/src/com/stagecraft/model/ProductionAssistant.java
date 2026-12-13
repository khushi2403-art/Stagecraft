package com.stagecraft.model;

/**
 * Represents a Production Assistant handling set logistics, runner tasks, and coordination.
 */
public class ProductionAssistant extends CrewMember {
    private static final long serialVersionUID = 1L;

    private String assignedArea;

    public ProductionAssistant(String memberId, String name, String contactInfo, double baseCompensation,
                               int experienceYears, String assignedArea) {
        super(memberId, name, contactInfo, baseCompensation, "Operations", experienceYears);
        this.assignedArea = assignedArea;
    }

    public String getAssignedArea() {
        return assignedArea;
    }

    public void setAssignedArea(String assignedArea) {
        this.assignedArea = assignedArea;
    }

    @Override
    public String getResponsibilities() {
        return "Support set logistics, distribute call sheets, coordinate craft services in " + assignedArea + ".";
    }

    @Override
    public String toString() {
        return super.toString() + " | Assigned Area: " + assignedArea;
    }
}

