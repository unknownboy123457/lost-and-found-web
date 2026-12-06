package com.lfis.model;

/**
 * Administrative audit log entry.
 */
public class AuditLog extends BaseEntity {
    private int adminId;
    private String action;
    private String targetType;
    private int targetId;
    private String details;

    public AuditLog() {
        super();
    }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    public int getTargetId() { return targetId; }
    public void setTargetId(int targetId) { this.targetId = targetId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    @Override
    public String toRecord() {
        return id + "|" + adminId + "|" + safeStr(action) + "|" + safeStr(targetType) + "|"
                + targetId + "|" + safeStr(details) + "|" + safeStr(createdAt);
    }

    public static AuditLog fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        AuditLog a = new AuditLog();
        a.setId(Integer.parseInt(p[0]));
        a.setAdminId(Integer.parseInt(p[1]));
        a.setAction(p[2]);
        a.setTargetType(p[3]);
        a.setTargetId(Integer.parseInt(p[4]));
        a.setDetails(p[5]);
        a.setCreatedAt(p[6]);
        return a;
    }
}
