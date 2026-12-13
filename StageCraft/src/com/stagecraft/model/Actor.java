package com.stagecraft.model;

/**
 * Represents an actor in a film production.
 * Inherits from ProductionMember and adds actor-specific attributes like character name.
 */
public class Actor extends ProductionMember {
    private static final long serialVersionUID = 1L;

    private String characterName;
    private String assignedProductionId;

    public Actor(String memberId, String name, String contactInfo, double baseCompensation,
                 String characterName, String assignedProductionId) {
        super(memberId, name, contactInfo, baseCompensation);
        this.characterName = characterName;
        this.assignedProductionId = assignedProductionId;
    }

    public String getCharacterName() {
        return characterName;
    }

    public void setCharacterName(String characterName) {
        this.characterName = characterName;
    }

    public String getAssignedProductionId() {
        return assignedProductionId;
    }

    public void setAssignedProductionId(String assignedProductionId) {
        this.assignedProductionId = assignedProductionId;
    }

    @Override
    public String getResponsibilities() {
        return "Portray character '" + characterName + "', rehearse dialogue, and perform in assigned scenes.";
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Role: %-15s | Movie ID: %s",
                characterName, (assignedProductionId != null ? assignedProductionId : "None"));
    }
}

