package com.lfis.interfaces;

/**
 * Interface for entities that can be searched by keyword.
 */
public interface Searchable {
    boolean matches(String keyword);
}
