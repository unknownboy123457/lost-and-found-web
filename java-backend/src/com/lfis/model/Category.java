package com.lfis.model;

import com.lfis.interfaces.Searchable;

/**
 * Category model implementing Searchable.
 */
public class Category extends BaseEntity implements Searchable {
    private String name;
    private String description;
    private int status; // 1 = Active, 0 = Inactive

    public Category() {
        super();
        this.status = 1;
    }

    public Category(int id, String name, String description, int status) {
        super(id);
        this.name = name;
        this.description = description;
        this.status = status;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String k = keyword.toLowerCase();
        return (name != null && name.toLowerCase().contains(k))
                || (description != null && description.toLowerCase().contains(k));
    }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(name) + "|" + safeStr(description) + "|" + status + "|" + safeStr(createdAt);
    }

    public static Category fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 5) return null;
        Category c = new Category(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]));
        c.setCreatedAt(p[4]);
        return c;
    }
}
