package com.stagecraft.ui.dashboard;

import com.stagecraft.model.Role;
import com.stagecraft.model.User;

/**
 * Polymorphic contract for all role-specific console dashboards in StageCraft.
 */
public interface RoleDashboard {
    User getUser();
    Role getSupportedRole();
    void display();
}
