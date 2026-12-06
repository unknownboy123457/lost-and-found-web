package com.lfis.model;

/**
 * LostItem subclass demonstrating inheritance and method overriding.
 */
public class LostItem extends Item {
    public LostItem() {
        super();
    }

    @Override
    public String getItemType() {
        return "LOST";
    }
}
