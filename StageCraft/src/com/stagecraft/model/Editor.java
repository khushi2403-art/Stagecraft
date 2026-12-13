package com.stagecraft.model;

/**
 * Represents the Film Editor, responsible for assembling cuts, timing, and post-production flow.
 */
public class Editor extends CrewMember {
    private static final long serialVersionUID = 1L;

    private String editingSoftware;

    public Editor(String memberId, String name, String contactInfo, double baseCompensation,
                  int experienceYears, String editingSoftware) {
        super(memberId, name, contactInfo, baseCompensation, "Post-Production", experienceYears);
        this.editingSoftware = editingSoftware;
    }

    public String getEditingSoftware() {
        return editingSoftware;
    }

    public void setEditingSoftware(String editingSoftware) {
        this.editingSoftware = editingSoftware;
    }

    @Override
    public String getResponsibilities() {
        return "Review daily rushes, assemble rough cuts, finalize pace, and color grade in " + editingSoftware + ".";
    }

    @Override
    public String toString() {
        return super.toString() + " | Software: " + editingSoftware;
    }
}

