package com.lfis.model;

public class CmsRevision extends BaseEntity {
    private String revisionName;
    private String snapshotData;
    private int createdBy;

    public CmsRevision() {
        super();
    }

    public String getRevisionName() { return revisionName; }
    public void setRevisionName(String revisionName) { this.revisionName = revisionName; }

    public String getSnapshotData() { return snapshotData; }
    public void setSnapshotData(String snapshotData) { this.snapshotData = snapshotData; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(revisionName) + "|" + safeStr(snapshotData) + "|"
                + createdBy + "|" + safeStr(createdAt);
    }

    public static CmsRevision fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 5) return null;
        CmsRevision r = new CmsRevision();
        r.setId(Integer.parseInt(p[0]));
        r.setRevisionName(p[1]);
        r.setSnapshotData(p[2]);
        r.setCreatedBy(Integer.parseInt(p[3]));
        r.setCreatedAt(p[4]);
        return r;
    }
}
