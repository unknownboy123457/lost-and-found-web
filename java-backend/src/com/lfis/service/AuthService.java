package com.lfis.service;

import com.lfis.exception.AuthenticationException;
import com.lfis.exception.ValidationException;
import com.lfis.model.User;
import com.lfis.storage.DataStorage;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Handles user authentication, registration, and session management.
 */
public class AuthService {
    private static final long SESSION_TTL_MS = 3600000L; // 1 hour

    private static class SessionEntry {
        final User user;
        final long expiresAt;

        SessionEntry(User user, long expiresAt) {
            this.user = user;
            this.expiresAt = expiresAt;
        }
    }

    private final DataStorage storage;
    private final Map<String, SessionEntry> activeSessions = new HashMap<>();

    public AuthService(DataStorage storage) {
        this.storage = storage;
    }

    public User login(String username, String password) throws AuthenticationException, ValidationException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new ValidationException("Username and password are required.");
        }
        String cleanUser = username.trim().toLowerCase();
        String hash = DataStorage.sha256(password);

        Iterator<User> it = storage.getUsers().iterator();
        while (it.hasNext()) {
            User u = it.next();
            if (u.getUsername() != null && u.getUsername().toLowerCase().equals(cleanUser)) {
                if (hash.equals(u.getPasswordHash())) {
                    return u;
                }
            }
        }
        throw new AuthenticationException("Incorrect username or password.");
    }

    public User register(String firstname, String lastname, String username, String password, String mobile)
            throws ValidationException {
        if (firstname == null || firstname.trim().isEmpty()
                || lastname == null || lastname.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.length() < 4) {
            throw new ValidationException("Valid name, username, and password (min 4 chars) are required.");
        }

        String cleanUser = username.trim().toLowerCase();
        for (User existing : storage.getUsers()) {
            if (existing.getUsername() != null && existing.getUsername().toLowerCase().equals(cleanUser)) {
                throw new ValidationException("Username already exists.");
            }
        }

        User newUser = new User();
        newUser.setFirstname(firstname.trim());
        newUser.setLastname(lastname.trim());
        newUser.setUsername(username.trim());
        newUser.setPasswordHash(DataStorage.sha256(password));
        newUser.setMobile(mobile != null ? mobile.trim() : "");
        newUser.setType(User.TYPE_USER);
        newUser.setVerified(true);

        return storage.saveUser(newUser);
    }

    public synchronized String createSession(User user) {
        String token = UUID.randomUUID().toString();
        activeSessions.put(token, new SessionEntry(user, System.currentTimeMillis() + SESSION_TTL_MS));
        return token;
    }

    public static String extractBearerToken(String authHeader) {
        if (authHeader == null) return null;
        String trimmed = authHeader.trim();
        if (trimmed.length() > 7 && trimmed.substring(0, 7).equalsIgnoreCase("Bearer ")) {
            String token = trimmed.substring(7).trim();
            return token.isEmpty() ? null : token;
        }
        return null;
    }

    public synchronized User getSessionUser(String token) {
        if (token == null) return null;
        SessionEntry entry = activeSessions.get(token);
        if (entry == null) return null;
        if (System.currentTimeMillis() > entry.expiresAt) {
            activeSessions.remove(token);
            return null;
        }
        return entry.user;
    }

    public synchronized User requireAuthenticatedUser(String authHeader) throws AuthenticationException {
        String token = extractBearerToken(authHeader);
        if (token == null) {
            throw new AuthenticationException("Missing or invalid Authorization Bearer token.");
        }
        User user = getSessionUser(token);
        if (user == null) {
            throw new AuthenticationException("Invalid or expired session token.");
        }
        return user;
    }

    public synchronized User requireAdmin(String authHeader) throws AuthenticationException {
        User user = requireAuthenticatedUser(authHeader);
        if (!user.isAdmin()) {
            throw new AuthenticationException("Admin privileges required.");
        }
        return user;
    }

    public synchronized void logout(String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
}
