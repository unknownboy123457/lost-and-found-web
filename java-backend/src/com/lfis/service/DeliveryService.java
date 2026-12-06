package com.lfis.service;

import com.lfis.exception.ResourceNotFoundException;
import com.lfis.exception.ValidationException;
import com.lfis.model.DeliverySchedule;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;

/**
 * Handles item handover / delivery scheduling.
 */
public class DeliveryService {
    private final DataStorage storage;

    public DeliveryService(DataStorage storage) {
        this.storage = storage;
    }

    public DeliverySchedule createSchedule(int claimId, int itemId, int userId, String date, String slot, String venue, String notes)
            throws ValidationException {
        if (claimId <= 0 || date == null || date.trim().isEmpty() || venue == null || venue.trim().isEmpty()) {
            throw new ValidationException("Claim ID, scheduled date, and venue are required.");
        }
        DeliverySchedule d = new DeliverySchedule();
        d.setClaimId(claimId);
        d.setItemId(itemId);
        d.setUserId(userId);
        d.setScheduledDate(date.trim());
        d.setTimeSlot(slot != null ? slot.trim() : "");
        d.setVenue(venue.trim());
        d.setNotes(notes != null ? notes.trim() : "");
        d.setStatus("Scheduled");
        return storage.saveDelivery(d);
    }

    public ArrayList<DeliverySchedule> getSchedulesForUser(int userId, boolean isAdmin) {
        ArrayList<DeliverySchedule> all = storage.getDeliveries();
        if (isAdmin) return all;
        ArrayList<DeliverySchedule> filtered = new ArrayList<>();
        for (DeliverySchedule d : all) {
            if (d.getUserId() == userId) {
                filtered.add(d);
            }
        }
        return filtered;
    }

    public DeliverySchedule updateStatus(int id, String status) throws ResourceNotFoundException, ValidationException {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status is required.");
        }
        for (DeliverySchedule d : storage.getDeliveries()) {
            if (d.getId() == id) {
                d.setStatus(status.trim());
                return storage.saveDelivery(d);
            }
        }
        throw new ResourceNotFoundException("Delivery schedule not found: " + id);
    }
}
