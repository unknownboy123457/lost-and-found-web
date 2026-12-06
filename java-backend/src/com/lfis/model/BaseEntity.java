package com.lfis.model;

import com.lfis.interfaces.Persistable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Abstract base entity demonstrating abstraction and shared fields.
 */
public abstract class BaseEntity implements Persistable {
    protected int id;
    protected String createdAt;
    protected String updatedAt;

    public BaseEntity() {
        this.createdAt = now();
        this.updatedAt = this.createdAt;
    }

    public BaseEntity(int id) {
        this.id = id;
        this.createdAt = now();
        this.updatedAt = this.createdAt;
    }

    protected static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    protected static String safeStr(String s) {
        if (s == null) return "";
        return s.replace("|", " ").replace("\r", " ").replace("\n", " ");
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
