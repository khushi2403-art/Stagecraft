package com.stagecraft.model;

import java.io.Serializable;

/**
 * Represents an authenticated StageCraft system user with role-based permissions
 * and optional linkage to a specific Actor or CrewMember profile ID.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String name;
    private String username;
    private String passwordHash;
    private Role role;
    private String linkedMemberId; // Optional: links ACTOR -> ACT-xx or CREW_MEMBER/DIRECTOR -> CRW-xx

    public User(String userId, String name, String username, String passwordHash, Role role) {
        this(userId, name, username, passwordHash, role, null);
    }

    public User(String userId, String name, String username, String passwordHash, Role role, String linkedMemberId) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.linkedMemberId = (linkedMemberId != null && !linkedMemberId.trim().isEmpty())
                ? linkedMemberId.trim()
                : null;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getLinkedMemberId() {
        return linkedMemberId;
    }

    public void setLinkedMemberId(String linkedMemberId) {
        this.linkedMemberId = (linkedMemberId != null && !linkedMemberId.trim().isEmpty())
                ? linkedMemberId.trim()
                : null;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-20s | Username: %-14s | Role: %-18s | Linked ID: %s",
                userId, name, username, (role != null ? role.getDisplayName() : "N/A"),
                (linkedMemberId != null ? linkedMemberId : "None"));
    }
}
