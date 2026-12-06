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
    private final DataStorage storage;
    private final Map<String, User> activeSessions = new HashMap<>();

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
        activeSessions.put(token, user);
        return token;
    }

    public synchronized User getSessionUser(String token) {
        if (token == null) return null;
        return activeSessions.get(token);
    }

    public synchronized void logout(String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
}
