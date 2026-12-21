package com.busbooking.controller;

import com.busbooking.dto.PaymentRequest;
import com.busbooking.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendPaymentOtp(Authentication auth) {
        try {
            paymentService.sendPaymentOtp(auth.getName());
            return ResponseEntity.ok(Map.of("message", "Payment OTP sent"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@RequestBody PaymentRequest req,
                                             Authentication auth) {
        try {
            return ResponseEntity.ok(paymentService.processPayment(auth.getName(), req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
