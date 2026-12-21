package com.busbooking.controller;

import com.busbooking.model.OtpVerification;
import com.busbooking.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/otp")
@RequiredArgsConstructor
public class OtpController {
    private final OtpService otpService;

    @PostMapping("/send")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> body) {
        try {
            String contact = body.get("contact");
            String type = body.get("type");
            String purpose = body.get("purpose");
            otpService.generateAndSendOtp(contact,
                OtpVerification.OtpType.valueOf(type),
                OtpVerification.OtpPurpose.valueOf(purpose),
                null);
            return ResponseEntity.ok(Map.of("message", "OTP sent to " + contact));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
