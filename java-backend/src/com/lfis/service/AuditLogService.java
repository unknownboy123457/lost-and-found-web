package com.lfis.service;

import com.lfis.model.AuditLog;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;

/**
 * Records and retrieves administrative audit logs.
 */
public class AuditLogService {
    private final DataStorage storage;

    public AuditLogService(DataStorage storage) {
        this.storage = storage;
    }

    public AuditLog log(int adminId, String action, String targetType, int targetId, String details) {
        AuditLog entry = new AuditLog();
        entry.setAdminId(adminId);
        entry.setAction(action);
        entry.setTargetType(targetType);
        entry.setTargetId(targetId);
        entry.setDetails(details);
        return storage.saveAuditLog(entry);
    }

    public ArrayList<AuditLog> getAll() {
        return storage.getAuditLogs();
    }
}
