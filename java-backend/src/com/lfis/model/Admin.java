package com.lfis.model;

/**
 * Admin model demonstrating multilevel inheritance (BaseEntity -> User -> Admin)
 * and method overriding.
 */
public class Admin extends User {
    public Admin() {
        super();
        this.type = TYPE_ADMIN;
        this.verified = true;
    }

    public Admin(int id, String firstname, String lastname, String username, String passwordHash) {
        super(id, firstname, lastname, username, passwordHash, TYPE_ADMIN);
    }

    @Override
    public boolean isAdmin() {
        return true;
    }

    @Override
    public String getFullName() {
        return super.getFullName() + " (Admin)";
    }
}
