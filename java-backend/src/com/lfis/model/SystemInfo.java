package com.lfis.model;

/**
 * Key-value system configuration entry.
 */
public class SystemInfo extends BaseEntity {
    private String metaField;
    private String metaValue;

    public SystemInfo() {
        super();
    }

    public SystemInfo(int id, String metaField, String metaValue) {
        super(id);
        this.metaField = metaField;
        this.metaValue = metaValue;
    }

    public String getMetaField() { return metaField; }
    public void setMetaField(String metaField) { this.metaField = metaField; }

    public String getMetaValue() { return metaValue; }
    public void setMetaValue(String metaValue) { this.metaValue = metaValue; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(metaField) + "|" + safeStr(metaValue);
    }

    public static SystemInfo fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 3) return null;
        return new SystemInfo(Integer.parseInt(p[0]), p[1], p[2]);
    }
}
