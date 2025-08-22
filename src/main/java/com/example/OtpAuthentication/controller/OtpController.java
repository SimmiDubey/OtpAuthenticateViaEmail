package com.example.OtpAuthentication.controller;

import com.example.OtpAuthentication.service.EmailService;
import com.example.OtpAuthentication.service.OtpService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/otp")
public class OtpController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private OtpService otpService;

    @PostMapping("/send/email")
    public ResponseEntity<String> sendOtpEmail(@RequestParam String email) {
        String otp = otpService.generateOtp(email);
        emailService.sendOtp(email, otp);
        return ResponseEntity.ok("OTP sent to your email. Please check your inbox.");
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyOtp(@RequestParam String key, @RequestParam String otp) {
        boolean isValid = otpService.validateOtp(key, otp);
        if (isValid) {
            return ResponseEntity.ok("OTP Verified Successfully");
        } else {
            return ResponseEntity.badRequest().body("Invalid OTP");
        }
    }
}
