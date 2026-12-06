package com.lfis.service;

import com.lfis.exception.ResourceNotFoundException;
import com.lfis.exception.ValidationException;
import com.lfis.model.FoundItem;
import com.lfis.model.Item;
import com.lfis.model.LostItem;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * Handles reporting, searching, viewing, and managing Lost & Found items.
 */
public class ItemService {
    private final DataStorage storage;

    public ItemService(DataStorage storage) {
        this.storage = storage;
    }

    public Item reportItem(String itemType, int categoryId, String fullname, String title,
                           String description, String contact, String location, String imagePath)
            throws ValidationException {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Item title is required.");
        }
        if (fullname == null || fullname.trim().isEmpty()) {
            throw new ValidationException("Reporter name is required.");
        }
        if (contact == null || contact.trim().isEmpty()) {
            throw new ValidationException("Contact number is required.");
        }

        Item item = "LOST".equalsIgnoreCase(itemType) ? new LostItem() : new FoundItem();
        item.setCategoryId(categoryId > 0 ? categoryId : 1);
        item.setFullname(fullname.trim());
        item.setTitle(title.trim());
        item.setDescription(description != null ? description.trim() : "");
        item.setContact(contact.trim());
        item.setLocation(location != null ? location.trim() : "");
        item.setImagePath(imagePath != null ? imagePath.trim() : "");
        item.setStatus(Item.STATUS_PUBLISHED);

        return storage.saveItem(item);
    }

    public ArrayList<Item> searchItems(String keyword, int categoryId, String location, String itemType, boolean onlyPublished) {
        ArrayList<Item> all = storage.getItems();
        ArrayList<Item> result = new ArrayList<>();

        Iterator<Item> it = all.iterator();
        while (it.hasNext()) {
            Item item = it.next();
            if (onlyPublished && item.getStatus() != Item.STATUS_PUBLISHED) {
                continue;
            }
            if (categoryId > 0 && item.getCategoryId() != categoryId) {
                continue;
            }
            if (itemType != null && !itemType.trim().isEmpty() && !item.getItemType().equalsIgnoreCase(itemType.trim())) {
                continue;
            }
            if (location != null && !location.trim().isEmpty()) {
                String loc = item.getLocation() != null ? item.getLocation().toLowerCase() : "";
                String ttl = item.getTitle() != null ? item.getTitle().toLowerCase() : "";
                String target = location.trim().toLowerCase();
                if (!loc.contains(target) && !ttl.contains(target)) {
                    continue;
                }
            }
            if (keyword != null && !keyword.trim().isEmpty() && !item.matches(keyword)) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    public Item getItemById(int id) throws ResourceNotFoundException {
        for (Item item : storage.getItems()) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new ResourceNotFoundException("Item not found with ID: " + id);
    }

    public Item updateStatus(int id, int status) throws ResourceNotFoundException {
        Item item = getItemById(id);
        item.setStatus(status);
        return storage.saveItem(item);
    }

    public boolean deleteItem(int id) throws ResourceNotFoundException {
        boolean deleted = storage.deleteItem(id);
        if (!deleted) {
            throw new ResourceNotFoundException("Item not found with ID: " + id);
        }
        return true;
    }
}
