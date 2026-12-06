package com.lfis.storage;

import com.lfis.interfaces.Persistable;
import com.lfis.model.*;

import java.io.*;
import java.security.MessageDigest;
import java.util.*;

/**
 * Thread-safe file-backed storage manager using Core Java Collections
 * (ArrayList, HashMap, TreeSet, Iterator) and synchronized I/O.
 */
public class DataStorage {
    private static DataStorage instance;
    private final String dataDir;

    private final ArrayList<User> users = new ArrayList<>();
    private final ArrayList<Category> categories = new ArrayList<>();
    private final ArrayList<Item> items = new ArrayList<>();
    private final ArrayList<Claim> claims = new ArrayList<>();
    private final ArrayList<Inquiry> inquiries = new ArrayList<>();

    private DataStorage(String dataDir) {
        this.dataDir = dataDir;
        File dir = new File(dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        loadAll();
        seedDefaultsIfEmpty();
    }

    public static synchronized DataStorage getInstance(String dataDir) {
        if (instance == null) {
            instance = new DataStorage(dataDir);
        }
        return instance;
    }

    public static synchronized DataStorage getInstance() {
        if (instance == null) {
            instance = new DataStorage("java-backend/data");
        }
        return instance;
    }

    public static String sha256(String input) {
        if (input == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            return input;
        }
    }

    private synchronized void loadAll() {
        loadFile("users.dat", line -> {
            User u = User.fromRecord(line);
            if (u != null) users.add(u);
        });
        loadFile("categories.dat", line -> {
            Category c = Category.fromRecord(line);
            if (c != null) categories.add(c);
        });
        loadFile("items.dat", line -> {
            Item i = Item.fromRecord(line);
            if (i != null) items.add(i);
        });
        loadFile("claims.dat", line -> {
            Claim c = Claim.fromRecord(line);
            if (c != null) claims.add(c);
        });
        loadFile("inquiries.dat", line -> {
            Inquiry inq = Inquiry.fromRecord(line);
            if (inq != null) inquiries.add(inq);
        });
    }

    private interface LineParser {
        void parse(String line);
    }

    private void loadFile(String filename, LineParser parser) {
        File file = new File(dataDir, filename);
        if (!file.exists()) return;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    parser.parse(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading " + filename + ": " + e.getMessage());
        } finally {
            if (br != null) {
                try { br.close(); } catch (IOException ignored) {}
            }
        }
    }

    private synchronized <T extends Persistable> void saveList(String filename, List<T> list) {
        File file = new File(dataDir, filename);
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(file, false));
            Iterator<T> it = list.iterator();
            while (it.hasNext()) {
                bw.write(it.next().toRecord());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving " + filename + ": " + e.getMessage());
        } finally {
            if (bw != null) {
                try { bw.close(); } catch (IOException ignored) {}
            }
        }
    }

    private synchronized void seedDefaultsIfEmpty() {
        if (users.isEmpty()) {
            users.add(new Admin(1, "Administrator", "Admin", "admin", sha256("admin123")));
            User demoUser = new User(2, "Claire", "Blake", "cblake", sha256("password123"), User.TYPE_USER);
            demoUser.setMobile("09123654897");
            users.add(demoUser);
            saveList("users.dat", users);
        }
        if (categories.isEmpty()) {
            categories.add(new Category(1, "Mobile Phones", "Smartphones and mobile devices.", 1));
            categories.add(new Category(2, "Keys", "House, car, and locker keys.", 1));
            categories.add(new Category(3, "Watches", "Wristwatches and smartwatches.", 1));
            saveList("categories.dat", categories);
        }
        if (items.isEmpty()) {
            FoundItem i1 = new FoundItem();
            i1.setId(1); i1.setCategoryId(2); i1.setFullname("Mark Cooper");
            i1.setTitle("Found Keys at Central Park");
            i1.setDescription("Set of 3 silver keys with a blue keychain found near the north bench.");
            i1.setContact("09123564789"); i1.setLocation("Central Park");
            i1.setImagePath("uploads/items/1.png"); i1.setStatus(Item.STATUS_PUBLISHED);

            FoundItem i2 = new FoundItem();
            i2.setId(3); i2.setCategoryId(1); i2.setFullname("Claire Blake");
            i2.setTitle("Found an Android Phone @ Restaurant Parking Lot");
            i2.setDescription("Black Android smartphone in a clear protective case.");
            i2.setContact("09123654897"); i2.setLocation("Restaurant Parking Lot");
            i2.setImagePath("uploads/items/3.png"); i2.setStatus(Item.STATUS_PUBLISHED);

            FoundItem i3 = new FoundItem();
            i3.setId(5); i3.setCategoryId(3); i3.setFullname("Samantha Lou");
            i3.setTitle("Found a Watch left @ Room 101");
            i3.setDescription("Silver analog wristwatch left on the desk in Room 101.");
            i3.setContact("09457778988"); i3.setLocation("Room 101");
            i3.setImagePath("uploads/items/5.png"); i3.setStatus(Item.STATUS_PUBLISHED);

            items.add(i1);
            items.add(i2);
            items.add(i3);
            saveList("items.dat", items);
        }
    }

    private <T extends Persistable> int nextId(List<T> list) {
        int max = 0;
        for (T item : list) {
            if (item.getId() > max) max = item.getId();
        }
        return max + 1;
    }

    public synchronized ArrayList<User> getUsers() { return new ArrayList<>(users); }
    public synchronized ArrayList<Category> getCategories() { return new ArrayList<>(categories); }
    public synchronized ArrayList<Item> getItems() { return new ArrayList<>(items); }
    public synchronized ArrayList<Claim> getClaims() { return new ArrayList<>(claims); }
    public synchronized ArrayList<Inquiry> getInquiries() { return new ArrayList<>(inquiries); }

    public synchronized User saveUser(User u) {
        if (u.getId() <= 0) {
            u.setId(nextId(users));
            users.add(u);
        } else {
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == u.getId()) {
                    users.set(i, u);
                    break;
                }
            }
        }
        saveList("users.dat", users);
        return u;
    }

    public synchronized boolean deleteUser(int id) {
        Iterator<User> it = users.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                saveList("users.dat", users);
                return true;
            }
        }
        return false;
    }

    public synchronized Category saveCategory(Category c) {
        if (c.getId() <= 0) {
            c.setId(nextId(categories));
            categories.add(c);
        } else {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getId() == c.getId()) {
                    categories.set(i, c);
                    break;
                }
            }
        }
        saveList("categories.dat", categories);
        return c;
    }

    public synchronized boolean deleteCategory(int id) {
        Iterator<Category> it = categories.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                saveList("categories.dat", categories);
                return true;
            }
        }
        return false;
    }

    public synchronized Item saveItem(Item item) {
        if (item.getId() <= 0) {
            item.setId(nextId(items));
            items.add(item);
        } else {
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).getId() == item.getId()) {
                    items.set(i, item);
                    break;
                }
            }
        }
        saveList("items.dat", items);
        return item;
    }

    public synchronized boolean deleteItem(int id) {
        Iterator<Item> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                saveList("items.dat", items);
                return true;
            }
        }
        return false;
    }

    public synchronized Claim saveClaim(Claim c) {
        if (c.getId() <= 0) {
            c.setId(nextId(claims));
            claims.add(c);
        } else {
            for (int i = 0; i < claims.size(); i++) {
                if (claims.get(i).getId() == c.getId()) {
                    claims.set(i, c);
                    break;
                }
            }
        }
        saveList("claims.dat", claims);
        return c;
    }

    public synchronized Inquiry saveInquiry(Inquiry inq) {
        if (inq.getId() <= 0) {
            inq.setId(nextId(inquiries));
            inquiries.add(inq);
        } else {
            for (int i = 0; i < inquiries.size(); i++) {
                if (inquiries.get(i).getId() == inq.getId()) {
                    inquiries.set(i, inq);
                    break;
                }
            }
        }
        saveList("inquiries.dat", inquiries);
        return inq;
    }
}
