package com.lfis.model;

/**
 * Claim model representing an ownership claim on an item.
 */
public class Claim extends BaseEntity {
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_APPROVED = "Approved";
    public static final String STATUS_REJECTED = "Rejected";

    private int itemId;
    private int claimantId;
    private String claimantName;
    private String claimantMobile;
    private String proofDescription;
    private String status;
    private String adminNotes;

    public Claim() {
        super();
        this.status = STATUS_PENDING;
        this.adminNotes = "";
    }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getClaimantId() { return claimantId; }
    public void setClaimantId(int claimantId) { this.claimantId = claimantId; }

    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }

    public String getClaimantMobile() { return claimantMobile; }
    public void setClaimantMobile(String claimantMobile) { this.claimantMobile = claimantMobile; }

    public String getProofDescription() { return proofDescription; }
    public void setProofDescription(String proofDescription) { this.proofDescription = proofDescription; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    @Override
    public String toRecord() {
        return id + "|" + itemId + "|" + claimantId + "|" + safeStr(claimantName) + "|"
                + safeStr(claimantMobile) + "|" + safeStr(proofDescription) + "|"
                + safeStr(status) + "|" + safeStr(adminNotes) + "|" + safeStr(createdAt);
    }

    public static Claim fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 9) return null;
        Claim c = new Claim();
        c.setId(Integer.parseInt(p[0]));
        c.setItemId(Integer.parseInt(p[1]));
        c.setClaimantId(Integer.parseInt(p[2]));
        c.setClaimantName(p[3]);
        c.setClaimantMobile(p[4]);
        c.setProofDescription(p[5]);
        c.setStatus(p[6]);
        c.setAdminNotes(p[7]);
        c.setCreatedAt(p[8]);
        return c;
    }
}
