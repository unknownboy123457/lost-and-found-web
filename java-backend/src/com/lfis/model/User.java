package com.lfis.model;

/**
 * User model representing registered users and staff.
 */
public class User extends BaseEntity {
    public static final int TYPE_ADMIN = 1;
    public static final int TYPE_USER = 2;

    protected String firstname;
    protected String middlename;
    protected String lastname;
    protected String username;
    protected String passwordHash;
    protected String mobile;
    protected int type;
    protected String avatar;
    protected boolean verified;

    public User() {
        super();
        this.type = TYPE_USER;
        this.avatar = "uploads/user_avatar.jpg";
    }

    public User(int id, String firstname, String lastname, String username, String passwordHash, int type) {
        super(id);
        this.firstname = firstname;
        this.middlename = "";
        this.lastname = lastname;
        this.username = username;
        this.passwordHash = passwordHash;
        this.type = type;
        this.avatar = "uploads/user_avatar.jpg";
        this.verified = true;
    }

    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (firstname != null && !firstname.isEmpty()) sb.append(firstname);
        if (middlename != null && !middlename.isEmpty()) sb.append(" ").append(middlename);
        if (lastname != null && !lastname.isEmpty()) sb.append(" ").append(lastname);
        return sb.toString().trim();
    }

    public boolean isAdmin() {
        return this.type == TYPE_ADMIN;
    }

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getMiddlename() { return middlename; }
    public void setMiddlename(String middlename) { this.middlename = middlename; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(firstname) + "|" + safeStr(middlename) + "|" + safeStr(lastname) + "|"
                + safeStr(username) + "|" + safeStr(passwordHash) + "|" + safeStr(mobile) + "|"
                + type + "|" + safeStr(avatar) + "|" + verified + "|" + safeStr(createdAt);
    }

    public static User fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 11) return null;
        int typeVal = Integer.parseInt(p[7]);
        User u = (typeVal == TYPE_ADMIN) ? new Admin() : new User();
        u.setId(Integer.parseInt(p[0]));
        u.setFirstname(p[1]);
        u.setMiddlename(p[2]);
        u.setLastname(p[3]);
        u.setUsername(p[4]);
        u.setPasswordHash(p[5]);
        u.setMobile(p[6]);
        u.setType(typeVal);
        u.setAvatar(p[8]);
        u.setVerified(Boolean.parseBoolean(p[9]));
        u.setCreatedAt(p[10]);
        return u;
    }
}
