package com.stagecraft.model;

import java.io.Serializable;

/**
 * Represents an actor candidate auditioning for a character role in a production.
 */
public class AuditionCandidate implements Serializable {
    private static final long serialVersionUID = 1L;

    private String auditionId;
    private String candidateName;
    private String contactInfo;
    private String productionId;
    private String characterRole;
    private double auditionScore;
    private String feedback;
    private AuditionStatus status;

    public AuditionCandidate(String auditionId, String candidateName, String contactInfo,
                             String productionId, String characterRole) {
        this.auditionId = auditionId;
        this.candidateName = candidateName;
        this.contactInfo = contactInfo;
        this.productionId = productionId;
        this.characterRole = characterRole;
        this.auditionScore = 0.0;
        this.feedback = "Pending evaluation";
        this.status = AuditionStatus.REGISTERED;
    }

    public String getAuditionId() {
        return auditionId;
    }

    public void setAuditionId(String auditionId) {
        this.auditionId = auditionId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getProductionId() {
        return productionId;
    }

    public void setProductionId(String productionId) {
        this.productionId = productionId;
    }

    public String getCharacterRole() {
        return characterRole;
    }

    public void setCharacterRole(String characterRole) {
        this.characterRole = characterRole;
    }

    public double getAuditionScore() {
        return auditionScore;
    }

    public void setAuditionScore(double auditionScore) {
        if (auditionScore < 0.0 || auditionScore > 10.0) {
            throw new IllegalArgumentException("Audition score must be between 0.0 and 10.0.");
        }
        this.auditionScore = auditionScore;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = (feedback != null && !feedback.trim().isEmpty()) ? feedback : "No feedback provided";
    }

    public AuditionStatus getStatus() {
        return (status != null) ? status : AuditionStatus.REGISTERED;
    }

    public void setStatus(AuditionStatus status) {
        this.status = (status != null) ? status : AuditionStatus.REGISTERED;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-20s | Role: %-18s | Score: %4.1f/10 | Status: %-11s | Feedback: %s",
                auditionId, candidateName, characterRole, auditionScore, getStatus(), feedback);
    }
}
