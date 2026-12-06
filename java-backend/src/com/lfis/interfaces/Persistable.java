package com.lfis.interfaces;

/**
 * Interface for entities that can be persisted to local storage.
 */
public interface Persistable {
    int getId();
    void setId(int id);
    String toRecord();
}
