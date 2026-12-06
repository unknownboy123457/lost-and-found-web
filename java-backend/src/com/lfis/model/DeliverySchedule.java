package com.lfis.model;

/**
 * Delivery schedule record for approved item claims.
 */
public class DeliverySchedule extends BaseEntity {
    private int claimId;
    private int itemId;
    private int userId;
    private String scheduledDate;
    private String timeSlot;
    private String venue;
    private String status;
    private String notes;

    public DeliverySchedule() {
        super();
        this.status = "Scheduled";
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toRecord() {
        return id + "|" + claimId + "|" + itemId + "|" + userId + "|"
                + safeStr(scheduledDate) + "|" + safeStr(timeSlot) + "|"
                + safeStr(venue) + "|" + safeStr(status) + "|" + safeStr(notes) + "|" + safeStr(createdAt);
    }

    public static DeliverySchedule fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 10) return null;
        DeliverySchedule d = new DeliverySchedule();
        d.setId(Integer.parseInt(p[0]));
        d.setClaimId(Integer.parseInt(p[1]));
        d.setItemId(Integer.parseInt(p[2]));
        d.setUserId(Integer.parseInt(p[3]));
        d.setScheduledDate(p[4]);
        d.setTimeSlot(p[5]);
        d.setVenue(p[6]);
        d.setStatus(p[7]);
        d.setNotes(p[8]);
        d.setCreatedAt(p[9]);
        return d;
    }
}
