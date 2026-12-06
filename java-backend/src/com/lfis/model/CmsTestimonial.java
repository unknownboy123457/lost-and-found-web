package com.lfis.model;

public class CmsTestimonial extends BaseEntity {
    private String authorName;
    private String authorRole;
    private String avatarPath;
    private int rating;
    private String headline;
    private String reviewText;
    private int displayOrder;
    private int isActive;

    public CmsTestimonial() {
        super();
        this.rating = 5;
        this.isActive = 1;
    }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(authorName) + "|" + safeStr(authorRole) + "|" + safeStr(avatarPath) + "|"
                + rating + "|" + safeStr(headline) + "|" + safeStr(reviewText) + "|"
                + displayOrder + "|" + isActive + "|" + safeStr(createdAt);
    }

    public static CmsTestimonial fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 10) return null;
        CmsTestimonial t = new CmsTestimonial();
        t.setId(Integer.parseInt(p[0]));
        t.setAuthorName(p[1]);
        t.setAuthorRole(p[2]);
        t.setAvatarPath(p[3]);
        t.setRating(Integer.parseInt(p[4]));
        t.setHeadline(p[5]);
        t.setReviewText(p[6]);
        t.setDisplayOrder(Integer.parseInt(p[7]));
        t.setIsActive(Integer.parseInt(p[8]));
        t.setCreatedAt(p[9]);
        return t;
    }
}
