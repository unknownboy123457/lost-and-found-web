package com.lfis.service;

import com.lfis.exception.ResourceNotFoundException;
import com.lfis.model.Notification;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;

/**
 * Handles user-specific notifications and read/unread state.
 */
public class NotificationService {
    private final DataStorage storage;

    public NotificationService(DataStorage storage) {
        this.storage = storage;
    }

    public Notification create(int userId, String title, String message, String type) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title != null ? title : "Notification");
        n.setMessage(message != null ? message : "");
        n.setType(type != null ? type : "info");
        n.setRead(false);
        return storage.saveNotification(n);
    }

    public ArrayList<Notification> getForUser(int userId) {
        ArrayList<Notification> result = new ArrayList<>();
        for (Notification n : storage.getNotifications()) {
            if (n.getUserId() == userId) {
                result.add(n);
            }
        }
        return result;
    }

    public Notification markRead(int id, int userId, boolean isAdmin) throws ResourceNotFoundException {
        for (Notification n : storage.getNotifications()) {
            if (n.getId() == id && (isAdmin || n.getUserId() == userId)) {
                n.setRead(true);
                return storage.saveNotification(n);
            }
        }
        throw new ResourceNotFoundException("Notification not found: " + id);
    }
}
