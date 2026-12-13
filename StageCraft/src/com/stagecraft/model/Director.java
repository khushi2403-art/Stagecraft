package com.stagecraft.model;

/**
 * Represents the film Director, responsible for overall creative and artistic vision.
 */
public class Director extends CrewMember {
    private static final long serialVersionUID = 1L;

    private String artisticVision;

    public Director(String memberId, String name, String contactInfo, double baseCompensation,
                    int experienceYears, String artisticVision) {
        super(memberId, name, contactInfo, baseCompensation, "Directing", experienceYears);
        this.artisticVision = artisticVision;
    }

    public String getArtisticVision() {
        return artisticVision;
    }

    public void setArtisticVision(String artisticVision) {
        this.artisticVision = artisticVision;
    }

    @Override
    public String getResponsibilities() {
        return "Oversee artistic decisions, guide actor performances, and lead creative execution (" + artisticVision + ").";
    }

    @Override
    public String toString() {
        return super.toString() + " | Vision: " + artisticVision;
    }
}

