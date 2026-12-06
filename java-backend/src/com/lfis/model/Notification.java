package com.lfis.model;

/**
 * User-specific notification record.
 */
public class Notification extends BaseEntity {
    private int userId;
    private String title;
    private String message;
    private String type;
    private boolean isRead;

    public Notification() {
        super();
        this.type = "info";
        this.isRead = false;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    @Override
    public String toRecord() {
        return id + "|" + userId + "|" + safeStr(title) + "|" + safeStr(message) + "|"
                + safeStr(type) + "|" + isRead + "|" + safeStr(createdAt);
    }

    public static Notification fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        Notification n = new Notification();
        n.setId(Integer.parseInt(p[0]));
        n.setUserId(Integer.parseInt(p[1]));
        n.setTitle(p[2]);
        n.setMessage(p[3]);
        n.setType(p[4]);
        n.setRead(Boolean.parseBoolean(p[5]));
        n.setCreatedAt(p[6]);
        return n;
    }
}
