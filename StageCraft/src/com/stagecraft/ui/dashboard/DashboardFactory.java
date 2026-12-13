package com.stagecraft.ui.dashboard;

import com.stagecraft.model.User;
import com.stagecraft.storage.DataContainer;

/**
 * Factory class returning the appropriate polymorphic RoleDashboard instance
 * for an authenticated User's Role.
 */
public final class DashboardFactory {

    private DashboardFactory() {
    }

    public static RoleDashboard createDashboard(User user, DataContainer container) {
        if (user == null || user.getRole() == null) {
            throw new IllegalArgumentException("Authenticated user and role are required.");
        }
        switch (user.getRole()) {
            case PRODUCER:
                return new ProducerDashboard(user, container);
            case DIRECTOR:
                return new DirectorDashboard(user, container);
            case EQUIPMENT_MANAGER:
                return new EquipmentManagerDashboard(user, container);
            case CASTING_MANAGER:
                return new CastingManagerDashboard(user, container);
            case CREW_MANAGER:
                return new CrewManagerDashboard(user, container);
            case CREW_MEMBER:
                return new CrewMemberDashboard(user, container);
            case ACTOR:
                return new ActorDashboard(user, container);
            default:
                throw new IllegalStateException("Unsupported user role: " + user.getRole());
        }
    }
}
