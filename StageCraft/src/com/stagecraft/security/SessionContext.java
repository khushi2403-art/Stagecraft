package com.stagecraft.security;

import com.stagecraft.model.User;

/**
 * Holds the currently authenticated User session for the active console session.
 */
public final class SessionContext {
    private static User currentUser;

    private SessionContext() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isAuthenticated() {
        return currentUser != null;
    }
}
