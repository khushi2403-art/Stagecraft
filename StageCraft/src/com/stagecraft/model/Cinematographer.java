package com.stagecraft.model;

/**
 * Represents the Cinematographer (Director of Photography), overseeing cameras and lighting.
 */
public class Cinematographer extends CrewMember {
    private static final long serialVersionUID = 1L;

    private String cameraPreference;

    public Cinematographer(String memberId, String name, String contactInfo, double baseCompensation,
                           int experienceYears, String cameraPreference) {
        super(memberId, name, contactInfo, baseCompensation, "Cinematography", experienceYears);
        this.cameraPreference = cameraPreference;
    }

    public String getCameraPreference() {
        return cameraPreference;
    }

    public void setCameraPreference(String cameraPreference) {
        this.cameraPreference = cameraPreference;
    }

    @Override
    public String getResponsibilities() {
        return "Design lighting schemes, manage camera angles, and operate primary camera systems (" + cameraPreference + ").";
    }

    @Override
    public String toString() {
        return super.toString() + " | Preferred Rig: " + cameraPreference;
    }
}

