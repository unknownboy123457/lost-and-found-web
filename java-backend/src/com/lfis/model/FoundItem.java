package com.lfis.model;

/**
 * FoundItem subclass demonstrating inheritance and method overriding.
 */
public class FoundItem extends Item {
    public FoundItem() {
        super();
    }

    @Override
    public String getItemType() {
        return "FOUND";
    }
}
