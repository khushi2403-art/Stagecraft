package com.stagecraft.model;

/**
 * Represents the Sound Engineer / Recordist, managing on-set sound capture and mixing.
 */
public class SoundEngineer extends CrewMember {
    private static final long serialVersionUID = 1L;

    private String audioSystem;

    public SoundEngineer(String memberId, String name, String contactInfo, double baseCompensation,
                         int experienceYears, String audioSystem) {
        super(memberId, name, contactInfo, baseCompensation, "Sound", experienceYears);
        this.audioSystem = audioSystem;
    }

    public String getAudioSystem() {
        return audioSystem;
    }

    public void setAudioSystem(String audioSystem) {
        this.audioSystem = audioSystem;
    }

    @Override
    public String getResponsibilities() {
        return "Capture high-fidelity production dialogue, monitor decibel levels, and manage " + audioSystem + ".";
    }

    @Override
    public String toString() {
        return super.toString() + " | Audio Console: " + audioSystem;
    }
}

