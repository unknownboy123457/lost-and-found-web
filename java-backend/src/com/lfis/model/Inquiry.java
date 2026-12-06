package com.lfis.model;

/**
 * Inquiry model representing contact/support messages.
 */
public class Inquiry extends BaseEntity {
    private String fullname;
    private String contact;
    private String email;
    private String message;
    private int status; // 0 = Unread, 1 = Read

    public Inquiry() {
        super();
        this.status = 0;
    }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(fullname) + "|" + safeStr(contact) + "|"
                + safeStr(email) + "|" + safeStr(message) + "|" + status + "|" + safeStr(createdAt);
    }

    public static Inquiry fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        Inquiry inq = new Inquiry();
        inq.setId(Integer.parseInt(p[0]));
        inq.setFullname(p[1]);
        inq.setContact(p[2]);
        inq.setEmail(p[3]);
        inq.setMessage(p[4]);
        inq.setStatus(Integer.parseInt(p[5]));
        inq.setCreatedAt(p[6]);
        return inq;
    }
}
