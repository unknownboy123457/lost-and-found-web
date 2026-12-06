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
    private final ArrayList<OtpVerification> otps = new ArrayList<>();
    private final ArrayList<DeliverySchedule> deliveries = new ArrayList<>();
    private final ArrayList<Notification> notifications = new ArrayList<>();
    private final ArrayList<SystemInfo> systemInfoList = new ArrayList<>();
    private final ArrayList<AuditLog> auditLogs = new ArrayList<>();
    private final ArrayList<CmsSection> cmsSections = new ArrayList<>();
    private final ArrayList<CmsPartner> cmsPartners = new ArrayList<>();
    private final ArrayList<CmsTestimonial> cmsTestimonials = new ArrayList<>();
    private final ArrayList<CmsFaq> cmsFaqs = new ArrayList<>();
    private final ArrayList<CmsRevision> cmsRevisions = new ArrayList<>();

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
        loadFile("otp.dat", line -> {
            OtpVerification o = OtpVerification.fromRecord(line);
            if (o != null) otps.add(o);
        });
        loadFile("deliveries.dat", line -> {
            DeliverySchedule d = DeliverySchedule.fromRecord(line);
            if (d != null) deliveries.add(d);
        });
        loadFile("notifications.dat", line -> {
            Notification n = Notification.fromRecord(line);
            if (n != null) notifications.add(n);
        });
        loadFile("system_info.dat", line -> {
            SystemInfo s = SystemInfo.fromRecord(line);
            if (s != null) systemInfoList.add(s);
        });
        loadFile("audit_logs.dat", line -> {
            AuditLog a = AuditLog.fromRecord(line);
            if (a != null) auditLogs.add(a);
        });
        loadFile("cms_sections.dat", line -> {
            CmsSection cs = CmsSection.fromRecord(line);
            if (cs != null) cmsSections.add(cs);
        });
        loadFile("cms_partners.dat", line -> {
            CmsPartner cp = CmsPartner.fromRecord(line);
            if (cp != null) cmsPartners.add(cp);
        });
        loadFile("cms_testimonials.dat", line -> {
            CmsTestimonial ct = CmsTestimonial.fromRecord(line);
            if (ct != null) cmsTestimonials.add(ct);
        });
        loadFile("cms_faqs.dat", line -> {
            CmsFaq cf = CmsFaq.fromRecord(line);
            if (cf != null) cmsFaqs.add(cf);
        });
        loadFile("cms_revisions.dat", line -> {
            CmsRevision cr = CmsRevision.fromRecord(line);
            if (cr != null) cmsRevisions.add(cr);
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

    private <T extends Persistable> T saveGeneric(String file, ArrayList<T> list, T entity) {
        if (entity.getId() <= 0) {
            entity.setId(nextId(list));
            list.add(entity);
        } else {
            boolean replaced = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId() == entity.getId()) {
                    list.set(i, entity);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) list.add(entity);
        }
        saveList(file, list);
        return entity;
    }

    private <T extends Persistable> boolean deleteGeneric(String file, ArrayList<T> list, int id) {
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                saveList(file, list);
                return true;
            }
        }
        return false;
    }

    public synchronized ArrayList<OtpVerification> getOtps() { return new ArrayList<>(otps); }
    public synchronized OtpVerification saveOtp(OtpVerification o) { return saveGeneric("otp.dat", otps, o); }

    public synchronized ArrayList<DeliverySchedule> getDeliveries() { return new ArrayList<>(deliveries); }
    public synchronized DeliverySchedule saveDelivery(DeliverySchedule d) { return saveGeneric("deliveries.dat", deliveries, d); }

    public synchronized ArrayList<Notification> getNotifications() { return new ArrayList<>(notifications); }
    public synchronized Notification saveNotification(Notification n) { return saveGeneric("notifications.dat", notifications, n); }

    public synchronized ArrayList<SystemInfo> getSystemInfoList() { return new ArrayList<>(systemInfoList); }
    public synchronized SystemInfo saveSystemInfo(SystemInfo s) { return saveGeneric("system_info.dat", systemInfoList, s); }

    public synchronized ArrayList<AuditLog> getAuditLogs() { return new ArrayList<>(auditLogs); }
    public synchronized AuditLog saveAuditLog(AuditLog a) { return saveGeneric("audit_logs.dat", auditLogs, a); }

    public synchronized ArrayList<CmsSection> getCmsSections() { return new ArrayList<>(cmsSections); }
    public synchronized CmsSection saveCmsSection(CmsSection s) { return saveGeneric("cms_sections.dat", cmsSections, s); }

    public synchronized ArrayList<CmsPartner> getCmsPartners() { return new ArrayList<>(cmsPartners); }
    public synchronized CmsPartner saveCmsPartner(CmsPartner p) { return saveGeneric("cms_partners.dat", cmsPartners, p); }
    public synchronized boolean deleteCmsPartner(int id) { return deleteGeneric("cms_partners.dat", cmsPartners, id); }

    public synchronized ArrayList<CmsTestimonial> getCmsTestimonials() { return new ArrayList<>(cmsTestimonials); }
    public synchronized CmsTestimonial saveCmsTestimonial(CmsTestimonial t) { return saveGeneric("cms_testimonials.dat", cmsTestimonials, t); }
    public synchronized boolean deleteCmsTestimonial(int id) { return deleteGeneric("cms_testimonials.dat", cmsTestimonials, id); }

    public synchronized ArrayList<CmsFaq> getCmsFaqs() { return new ArrayList<>(cmsFaqs); }
    public synchronized CmsFaq saveCmsFaq(CmsFaq f) { return saveGeneric("cms_faqs.dat", cmsFaqs, f); }
    public synchronized boolean deleteCmsFaq(int id) { return deleteGeneric("cms_faqs.dat", cmsFaqs, id); }

    public synchronized ArrayList<CmsRevision> getCmsRevisions() { return new ArrayList<>(cmsRevisions); }
    public synchronized CmsRevision saveCmsRevision(CmsRevision r) { return saveGeneric("cms_revisions.dat", cmsRevisions, r); }
}
