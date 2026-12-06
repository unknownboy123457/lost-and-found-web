package com.lfis.service;

import com.lfis.exception.ValidationException;
import com.lfis.model.SystemInfo;
import com.lfis.storage.DataStorage;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles key-value system configuration settings.
 */
public class SystemInfoService {
    private final DataStorage storage;

    public SystemInfoService(DataStorage storage) {
        this.storage = storage;
    }

    public Map<String, String> getAll() {
        Map<String, String> map = new HashMap<>();
        for (SystemInfo s : storage.getSystemInfoList()) {
            map.put(s.getMetaField(), s.getMetaValue());
        }
        return map;
    }

    public SystemInfo update(String field, String value) throws ValidationException {
        if (field == null || field.trim().isEmpty()) {
            throw new ValidationException("meta_field is required.");
        }
        String cleanField = field.trim();
        for (SystemInfo s : storage.getSystemInfoList()) {
            if (cleanField.equals(s.getMetaField())) {
                s.setMetaValue(value != null ? value : "");
                return storage.saveSystemInfo(s);
            }
        }
        SystemInfo created = new SystemInfo(0, cleanField, value != null ? value : "");
        return storage.saveSystemInfo(created);
    }
}
