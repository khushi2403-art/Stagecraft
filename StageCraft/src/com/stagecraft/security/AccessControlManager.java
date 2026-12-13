package com.stagecraft.security;

import com.stagecraft.exception.UnauthorizedAccessException;
import com.stagecraft.model.CrewTask;
import com.stagecraft.model.Role;
import com.stagecraft.model.User;

/**
 * Enforces Role-Based Access Control (RBAC) and row-level data ownership checks.
 * Throws UnauthorizedAccessException whenever a user attempts an action outside their role
 * or attempts to access another user's private tasks/records.
 */
public final class AccessControlManager {

    private AccessControlManager() {
    }

    public static User requireAuthenticatedUser() throws UnauthorizedAccessException {
        User user = SessionContext.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedAccessException("Access Denied: No authenticated user session is active.");
        }
        return user;
    }

    public static void requirePermission(Permission permission) throws UnauthorizedAccessException {
        User user = requireAuthenticatedUser();
        Role role = user.getRole();
        if (role == null || !role.hasPermission(permission)) {
            String roleName = (role != null) ? role.getDisplayName() : "UNKNOWN";
            throw new UnauthorizedAccessException(
                    "Access Denied: Role [" + roleName + "] does not have permission [" + permission.name() + "].");
        }
    }

    public static void requireAnyPermission(Permission... permissions) throws UnauthorizedAccessException {
        User user = requireAuthenticatedUser();
        Role role = user.getRole();
        if (role != null && permissions != null) {
            for (Permission p : permissions) {
                if (role.hasPermission(p)) {
                    return;
                }
            }
        }
        String roleName = (role != null) ? role.getDisplayName() : "UNKNOWN";
        throw new UnauthorizedAccessException(
                "Access Denied: Role [" + roleName + "] is not authorized to perform this operation.");
    }

    /**
     * Enforces row-level task privacy: Crew Managers can access any task,
     * while individual Crew Members can only view or update tasks assigned to their own linkedMemberId.
     */
    public static void requireTaskAccess(CrewTask task) throws UnauthorizedAccessException {
        User user = requireAuthenticatedUser();
        if (user.getRole().hasPermission(Permission.MANAGE_ALL_TASKS)) {
            return;
        }
        String linkedId = user.getLinkedMemberId();
        if (linkedId == null || task == null || !linkedId.equalsIgnoreCase(task.getAssignedCrewId())) {
            throw new UnauthorizedAccessException(
                    "Access Denied: You can only view or update tasks assigned to your own Crew ID ("
                            + (linkedId != null ? linkedId : "Unlinked") + ").");
        }
    }

    /**
     * Enforces row-level actor privacy: Casting Managers/Directors/Producers with VIEW_CAST/MANAGE_CAST
     * can access cast records, whereas an Actor user can only inspect their own linked Actor record.
     */
    public static void requireActorProfileAccess(String targetActorId) throws UnauthorizedAccessException {
        User user = requireAuthenticatedUser();
        if (user.getRole().hasPermission(Permission.VIEW_CAST) || user.getRole().hasPermission(Permission.MANAGE_CAST)) {
            return;
        }
        String linkedId = user.getLinkedMemberId();
        if (linkedId == null || !linkedId.equalsIgnoreCase(targetActorId)) {
            throw new UnauthorizedAccessException(
                    "Access Denied: Actors cannot view private profile/compensation details of other cast members.");
        }
    }

    public static String requireLinkedMemberId() throws UnauthorizedAccessException {
        User user = requireAuthenticatedUser();
        String linkedId = user.getLinkedMemberId();
        if (linkedId == null || linkedId.trim().isEmpty()) {
            throw new UnauthorizedAccessException(
                    "Access Denied: Your user account (" + user.getUsername()
                            + ") is not linked to a Crew/Actor Member ID.");
        }
        return linkedId;
    }
}
