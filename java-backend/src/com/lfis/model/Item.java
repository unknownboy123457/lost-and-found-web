package com.lfis.model;

import com.lfis.interfaces.Searchable;

/**
 * Abstract Item class demonstrating inheritance, abstraction, and Searchable interface.
 */
public abstract class Item extends BaseEntity implements Searchable {
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_PUBLISHED = 1;
    public static final int STATUS_CLAIMED = 2;

    protected int categoryId;
    protected String fullname;
    protected String title;
    protected String description;
    protected String contact;
    protected String location;
    protected String imagePath;
    protected int status;

    public Item() {
        super();
        this.status = STATUS_PENDING;
        this.imagePath = "";
    }

    public abstract String getItemType();

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String k = keyword.toLowerCase();
        return (title != null && title.toLowerCase().contains(k))
                || (description != null && description.toLowerCase().contains(k))
                || (location != null && location.toLowerCase().contains(k))
                || (fullname != null && fullname.toLowerCase().contains(k));
    }

    @Override
    public String toRecord() {
        return id + "|" + getItemType() + "|" + categoryId + "|" + safeStr(fullname) + "|"
                + safeStr(title) + "|" + safeStr(description) + "|" + safeStr(contact) + "|"
                + safeStr(location) + "|" + safeStr(imagePath) + "|" + status + "|" + safeStr(createdAt);
    }

    public static Item fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 11) return null;
        String type = p[1];
        Item item = "LOST".equalsIgnoreCase(type) ? new LostItem() : new FoundItem();
        item.setId(Integer.parseInt(p[0]));
        item.setCategoryId(Integer.parseInt(p[2]));
        item.setFullname(p[3]);
        item.setTitle(p[4]);
        item.setDescription(p[5]);
        item.setContact(p[6]);
        item.setLocation(p[7]);
        item.setImagePath(p[8]);
        item.setStatus(Integer.parseInt(p[9]));
        item.setCreatedAt(p[10]);
        return item;
    }
}
