package com.stagecraft.service;

import com.stagecraft.exception.AuthenticationException;
import com.stagecraft.model.Role;
import com.stagecraft.model.User;
import com.stagecraft.security.PasswordUtil;
import com.stagecraft.security.SessionContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles user registration, credential validation, hashed password verification,
 * role assignment, and session management.
 */
public class AuthService {
    private final Map<String, User> userMap;

    public AuthService(Map<String, User> userMap) {
        this.userMap = userMap;
    }

    public User registerUser(String name, String username, String plainPassword, Role role, String linkedMemberId)
            throws AuthenticationException {
        if (name == null || name.trim().isEmpty()) {
            throw new AuthenticationException("Full name cannot be empty.");
        }
        if (username == null || username.trim().length() < 3) {
            throw new AuthenticationException("Username must be at least 3 characters long.");
        }
        String normalizedUsername = username.trim().toLowerCase();
        if (isUsernameTaken(normalizedUsername)) {
            throw new AuthenticationException("Username '" + username.trim() + "' is already taken. Choose another.");
        }
        if (plainPassword == null || plainPassword.length() < 4) {
            throw new AuthenticationException("Password must be at least 4 characters long.");
        }
        if (role == null) {
            throw new AuthenticationException("A valid role must be assigned.");
        }

        String userId = generateNextUserId();
        String passwordHash = PasswordUtil.hashPassword(plainPassword);
        User newUser = new User(userId, name.trim(), normalizedUsername, passwordHash, role, linkedMemberId);
        userMap.put(userId, newUser);
        return newUser;
    }

    public User login(String username, String plainPassword) throws AuthenticationException {
        if (username == null || username.trim().isEmpty() || plainPassword == null || plainPassword.isEmpty()) {
            throw new AuthenticationException("Username and password are required.");
        }
        String normalized = username.trim().toLowerCase();
        for (User user : userMap.values()) {
            if (user.getUsername().equalsIgnoreCase(normalized)) {
                if (PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
                    SessionContext.login(user);
                    return user;
                } else {
                    throw new AuthenticationException("Invalid password for user '" + username.trim() + "'.");
                }
            }
        }
        throw new AuthenticationException("No account found with username '" + username.trim() + "'.");
    }

    public void logout() {
        SessionContext.logout();
    }

    public boolean isUsernameTaken(String username) {
        if (username == null) return false;
        String normalized = username.trim().toLowerCase();
        for (User u : userMap.values()) {
            if (u.getUsername().equalsIgnoreCase(normalized)) {
                return true;
            }
        }
        return false;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(userMap.values());
    }

    private String generateNextUserId() {
        int max = 0;
        for (String id : userMap.keySet()) {
            if (id != null && id.toUpperCase().startsWith("USR-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("USR-%02d", max + 1);
    }
}
