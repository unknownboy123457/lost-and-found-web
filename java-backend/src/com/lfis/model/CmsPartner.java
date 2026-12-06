package com.lfis.model;

public class CmsPartner extends BaseEntity {
    private String name;
    private String logoPath;
    private String websiteUrl;
    private int displayOrder;
    private int isActive;

    public CmsPartner() {
        super();
        this.isActive = 1;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }

    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(name) + "|" + safeStr(logoPath) + "|" + safeStr(websiteUrl) + "|"
                + displayOrder + "|" + isActive + "|" + safeStr(createdAt);
    }

    public static CmsPartner fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        CmsPartner cp = new CmsPartner();
        cp.setId(Integer.parseInt(p[0]));
        cp.setName(p[1]);
        cp.setLogoPath(p[2]);
        cp.setWebsiteUrl(p[3]);
        cp.setDisplayOrder(Integer.parseInt(p[4]));
        cp.setIsActive(Integer.parseInt(p[5]));
        cp.setCreatedAt(p[6]);
        return cp;
    }
}
