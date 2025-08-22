package com.example.OtpAuthentication.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static final long OTP_VALID_DURATION = 5 * 60 * 1000; // 5 minutes in milliseconds

    // Store OTP with timestamp to support expiration
    private final Map<String, OtpDetails> otpStorage = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String generateOtp(String key) {
        String otp = String.format("%06d", random.nextInt(1000000));
        otpStorage.put(key, new OtpDetails(otp, Instant.now().toEpochMilli()));
        return otp;
    }

    public boolean validateOtp(String key, String otp) {
        OtpDetails otpDetails = otpStorage.get(key);
        if (otpDetails == null) {
            return false;
        }
        // Check if OTP matches and is not expired
        boolean isOtpValid = otpDetails.getOtp().equals(otp);
        boolean isOtpExpired = Instant.now().toEpochMilli() - otpDetails.getTimestamp() > OTP_VALID_DURATION;

        if (isOtpValid && !isOtpExpired) {
            otpStorage.remove(key);  // Invalidate OTP after successful verification
            return true;
        } else {
            return false;
        }
    }

    // Inner class to hold OTP and timestamp
    private static class OtpDetails {
        private final String otp;
        private final long timestamp;

        public OtpDetails(String otp, long timestamp) {
            this.otp = otp;
            this.timestamp = timestamp;
        }

        public String getOtp() {
            return otp;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }
}
