package com.lfis.service;

import com.lfis.exception.ResourceNotFoundException;
import com.lfis.exception.ValidationException;
import com.lfis.model.Category;
import com.lfis.model.Inquiry;
import com.lfis.model.Item;
import com.lfis.model.User;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles administrative operations: dashboard stats, categories, users, and inquiries.
 */
public class AdminService {
    private final DataStorage storage;

    public AdminService(DataStorage storage) {
        this.storage = storage;
    }

    public Map<String, Integer> getDashboardStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalCategories", storage.getCategories().size());
        stats.put("totalItems", storage.getItems().size());
        stats.put("totalUsers", storage.getUsers().size());
        stats.put("totalClaims", storage.getClaims().size());
        stats.put("totalInquiries", storage.getInquiries().size());

        int published = 0;
        int claimed = 0;
        for (Item item : storage.getItems()) {
            if (item.getStatus() == Item.STATUS_PUBLISHED) published++;
            else if (item.getStatus() == Item.STATUS_CLAIMED) claimed++;
        }
        stats.put("publishedItems", published);
        stats.put("claimedItems", claimed);
        return stats;
    }

    public ArrayList<Category> getCategories(boolean onlyActive) {
        ArrayList<Category> list = new ArrayList<>();
        for (Category c : storage.getCategories()) {
            if (!onlyActive || c.getStatus() == 1) {
                list.add(c);
            }
        }
        return list;
    }

    public Category saveCategory(int id, String name, String description, int status) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Category name is required.");
        }
        Category c = new Category(id, name.trim(), description != null ? description.trim() : "", status);
        return storage.saveCategory(c);
    }

    public boolean deleteCategory(int id) throws ResourceNotFoundException {
        if (!storage.deleteCategory(id)) {
            throw new ResourceNotFoundException("Category not found with ID: " + id);
        }
        return true;
    }

    public ArrayList<User> getAllUsers() {
        return storage.getUsers();
    }

    public boolean deleteUser(int id) throws ResourceNotFoundException {
        if (!storage.deleteUser(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        return true;
    }

    public Inquiry submitInquiry(String fullname, String contact, String email, String message) throws ValidationException {
        if (fullname == null || fullname.trim().isEmpty() || message == null || message.trim().isEmpty()) {
            throw new ValidationException("Fullname and message are required.");
        }
        Inquiry inq = new Inquiry();
        inq.setFullname(fullname.trim());
        inq.setContact(contact != null ? contact.trim() : "");
        inq.setEmail(email != null ? email.trim() : "");
        inq.setMessage(message.trim());
        inq.setStatus(0);
        return storage.saveInquiry(inq);
    }

    public ArrayList<Inquiry> getAllInquiries() {
        return storage.getInquiries();
    }
}
