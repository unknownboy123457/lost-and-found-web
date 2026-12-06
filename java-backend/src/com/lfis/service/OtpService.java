package com.lfis.service;

import com.lfis.exception.ValidationException;
import com.lfis.model.OtpVerification;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;
import java.util.Random;

/**
 * Handles mobile OTP generation, hashing, expiry, and verification.
 */
public class OtpService {
    private static final long OTP_TTL_MS = 300000L; // 5 minutes
    private static final int MAX_ATTEMPTS = 5;
    private final DataStorage storage;
    private final Random random = new Random();

    public OtpService(DataStorage storage) {
        this.storage = storage;
    }

    public synchronized String generateOtp(String mobile) throws ValidationException {
        if (mobile == null || mobile.trim().length() < 8) {
            throw new ValidationException("Valid mobile number is required.");
        }
        String code = String.valueOf(100000 + random.nextInt(900000));
        OtpVerification otp = new OtpVerification();
        otp.setMobile(mobile.trim());
        otp.setOtpHash(DataStorage.sha256(code));
        otp.setExpiresAt(System.currentTimeMillis() + OTP_TTL_MS);
        otp.setAttempts(0);
        otp.setVerified(false);
        storage.saveOtp(otp);
        return code;
    }

    public synchronized boolean verifyOtp(String mobile, String code) throws ValidationException {
        if (mobile == null || code == null || code.trim().isEmpty()) {
            throw new ValidationException("Mobile and OTP code are required.");
        }
        String cleanMobile = mobile.trim();
        ArrayList<OtpVerification> list = storage.getOtps();
        OtpVerification latest = null;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (cleanMobile.equals(list.get(i).getMobile()) && !list.get(i).isVerified()) {
                latest = list.get(i);
                break;
            }
        }
        if (latest == null) {
            throw new ValidationException("No active OTP found for this mobile number.");
        }
        if (System.currentTimeMillis() > latest.getExpiresAt()) {
            throw new ValidationException("OTP has expired.");
        }
        if (latest.getAttempts() >= MAX_ATTEMPTS) {
            throw new ValidationException("Maximum OTP attempts exceeded.");
        }

        latest.setAttempts(latest.getAttempts() + 1);
        if (!DataStorage.sha256(code.trim()).equals(latest.getOtpHash())) {
            storage.saveOtp(latest);
            throw new ValidationException("Invalid OTP code.");
        }
        latest.setVerified(true);
        storage.saveOtp(latest);
        return true;
    }
}
