package com.stagecraft.security;

/**
 * Fine-grained domain permissions enforced across StageCraft dashboards and services.
 */
public enum Permission {
    // Production & Finance (Producer / Director)
    MANAGE_PRODUCTIONS,
    VIEW_PRODUCTIONS,
    MANAGE_BUDGET,
    VIEW_FINANCIAL_ANALYTICS,
    VIEW_PROGRESS,
    RUN_SIMULATION,

    // Call Sheets
    GENERATE_CALL_SHEET,
    VIEW_CALL_SHEET,

    // Schedule & Scenes
    MANAGE_SCHEDULE,
    VIEW_SCHEDULE,
    SET_SCENE_PRIORITY,

    // Cast & Auditions
    MANAGE_CAST,
    VIEW_CAST,
    MANAGE_AUDITIONS,
    VIEW_AUDITIONS,

    // Equipment & Maintenance
    MANAGE_EQUIPMENT,
    VIEW_EQUIPMENT,
    MANAGE_MAINTENANCE,

    // Crew & Tasks
    MANAGE_CREW,
    VIEW_CREW,
    MANAGE_ALL_TASKS,
    VIEW_OWN_TASKS,
    UPDATE_OWN_TASK_STATUS,

    // Locations, CSV & Persistence
    MANAGE_LOCATIONS,
    VIEW_LOCATIONS,
    CSV_IMPORT_EXPORT,
    SAVE_DATA
}
