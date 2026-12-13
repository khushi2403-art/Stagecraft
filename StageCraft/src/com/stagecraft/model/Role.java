package com.stagecraft.model;

import com.stagecraft.security.Permission;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Defines all system roles and encapsulates the exact Set of Permissions
 * granted to each role for Role-Based Access Control (RBAC).
 */
public enum Role {
    PRODUCER(
            "Producer",
            "Executive oversight: productions, budgets, expenses, financial analytics, call sheets, progress & reports",
            Permission.MANAGE_PRODUCTIONS,
            Permission.VIEW_PRODUCTIONS,
            Permission.MANAGE_BUDGET,
            Permission.VIEW_FINANCIAL_ANALYTICS,
            Permission.GENERATE_CALL_SHEET,
            Permission.VIEW_CALL_SHEET,
            Permission.VIEW_PROGRESS,
            Permission.RUN_SIMULATION,
            Permission.VIEW_SCHEDULE,
            Permission.VIEW_CAST,
            Permission.VIEW_CREW,
            Permission.VIEW_EQUIPMENT,
            Permission.VIEW_LOCATIONS,
            Permission.CSV_IMPORT_EXPORT,
            Permission.SAVE_DATA
    ),
    DIRECTOR(
            "Director",
            "Creative & set execution: assigned productions, shooting schedules, scene priorities, cast/auditions, call sheets & crew tasks",
            Permission.VIEW_PRODUCTIONS,
            Permission.MANAGE_SCHEDULE,
            Permission.VIEW_SCHEDULE,
            Permission.SET_SCENE_PRIORITY,
            Permission.VIEW_CAST,
            Permission.VIEW_AUDITIONS,
            Permission.GENERATE_CALL_SHEET,
            Permission.VIEW_CALL_SHEET,
            Permission.VIEW_CREW,
            Permission.VIEW_LOCATIONS,
            Permission.VIEW_EQUIPMENT,
            Permission.VIEW_PROGRESS,
            Permission.SAVE_DATA
    ),
    EQUIPMENT_MANAGER(
            "Equipment Manager",
            "Gear inventory & maintenance: add/update equipment, allocate/release, condition tracking, repairs & maintenance schedules",
            Permission.MANAGE_EQUIPMENT,
            Permission.VIEW_EQUIPMENT,
            Permission.MANAGE_MAINTENANCE,
            Permission.VIEW_SCHEDULE,
            Permission.SAVE_DATA
    ),
    CASTING_MANAGER(
            "Casting Manager",
            "Talent pipeline: register audition candidates, assign roles, score/feedback, shortlist, accept/reject & manage actor records",
            Permission.MANAGE_AUDITIONS,
            Permission.VIEW_AUDITIONS,
            Permission.MANAGE_CAST,
            Permission.VIEW_CAST,
            Permission.VIEW_PRODUCTIONS,
            Permission.SAVE_DATA
    ),
    CREW_MANAGER(
            "Crew Manager",
            "Crew operations: manage crew members, create/assign tasks, set priorities/deadlines, track pending/completed/overdue tasks",
            Permission.MANAGE_CREW,
            Permission.VIEW_CREW,
            Permission.MANAGE_ALL_TASKS,
            Permission.VIEW_PRODUCTIONS,
            Permission.SAVE_DATA
    ),
    CREW_MEMBER(
            "Crew Member",
            "Individual crew member: view own assigned tasks, priorities, deadlines, update own task status, view shooting info & call sheets",
            Permission.VIEW_OWN_TASKS,
            Permission.UPDATE_OWN_TASK_STATUS,
            Permission.VIEW_PRODUCTIONS,
            Permission.VIEW_SCHEDULE,
            Permission.VIEW_CALL_SHEET,
            Permission.VIEW_LOCATIONS,
            Permission.SAVE_DATA
    ),
    ACTOR(
            "Actor",
            "Cast member: view assigned productions, assigned scenes, shooting dates/reporting times, call sheets & shooting instructions",
            Permission.VIEW_PRODUCTIONS,
            Permission.VIEW_SCHEDULE,
            Permission.VIEW_CALL_SHEET,
            Permission.VIEW_LOCATIONS,
            Permission.SAVE_DATA
    );

    private final String displayName;
    private final String description;
    private final Set<Permission> permissions;

    Role(String displayName, String description, Permission... perms) {
        this.displayName = displayName;
        this.description = description;
        EnumSet<Permission> set = EnumSet.noneOf(Permission.class);
        set.addAll(Arrays.asList(perms));
        this.permissions = Collections.unmodifiableSet(set);
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public boolean hasPermission(Permission permission) {
        return permission != null && permissions.contains(permission);
    }
}
