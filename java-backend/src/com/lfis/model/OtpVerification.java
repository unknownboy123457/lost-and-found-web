package com.lfis.model;

/**
 * OTP verification record with hashed OTP, expiry timestamp, and attempt counter.
 */
public class OtpVerification extends BaseEntity {
    private String mobile;
    private String otpHash;
    private long expiresAt;
    private int attempts;
    private boolean verified;

    public OtpVerification() {
        super();
    }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getOtpHash() { return otpHash; }
    public void setOtpHash(String otpHash) { this.otpHash = otpHash; }

    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }

    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(mobile) + "|" + safeStr(otpHash) + "|" + expiresAt + "|"
                + attempts + "|" + verified + "|" + safeStr(createdAt);
    }

    public static OtpVerification fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        OtpVerification o = new OtpVerification();
        o.setId(Integer.parseInt(p[0]));
        o.setMobile(p[1]);
        o.setOtpHash(p[2]);
        o.setExpiresAt(Long.parseLong(p[3]));
        o.setAttempts(Integer.parseInt(p[4]));
        o.setVerified(Boolean.parseBoolean(p[5]));
        o.setCreatedAt(p[6]);
        return o;
    }
}
