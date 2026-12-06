package com.lfis.model;

/**
 * CMS Section model (covers cms_sections and homepage_sections).
 */
public class CmsSection extends BaseEntity {
    private String sectionKey;
    private String title;
    private String subtitle;
    private String content;
    private String imagePath;
    private String extraData;
    private int isActive;
    private int displayOrder;

    public CmsSection() {
        super();
        this.isActive = 1;
    }

    public String getSectionKey() { return sectionKey; }
    public void setSectionKey(String sectionKey) { this.sectionKey = sectionKey; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getExtraData() { return extraData; }
    public void setExtraData(String extraData) { this.extraData = extraData; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(sectionKey) + "|" + safeStr(title) + "|" + safeStr(subtitle) + "|"
                + safeStr(content) + "|" + safeStr(imagePath) + "|" + safeStr(extraData) + "|"
                + isActive + "|" + displayOrder + "|" + safeStr(updatedAt);
    }

    public static CmsSection fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 10) return null;
        CmsSection s = new CmsSection();
        s.setId(Integer.parseInt(p[0]));
        s.setSectionKey(p[1]);
        s.setTitle(p[2]);
        s.setSubtitle(p[3]);
        s.setContent(p[4]);
        s.setImagePath(p[5]);
        s.setExtraData(p[6]);
        s.setIsActive(Integer.parseInt(p[7]));
        s.setDisplayOrder(Integer.parseInt(p[8]));
        s.setUpdatedAt(p[9]);
        return s;
    }
}
