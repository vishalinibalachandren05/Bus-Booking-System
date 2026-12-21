package com.busbooking.service;

import com.busbooking.dto.PaymentRequest;
import com.busbooking.model.*;
import com.busbooking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final OtpService otpService;

    @Transactional
    public Payment processPayment(String userEmail, PaymentRequest req) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Booking booking = bookingRepository.findById(req.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Verify payment OTP
        boolean validOtp = otpService.verifyOtp(userEmail, req.getOtp(),
                OtpVerification.OtpPurpose.PAYMENT);
        if (!validOtp) throw new RuntimeException("Invalid payment OTP");

        String txnId = "TXN" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        Payment payment = Payment.builder()
                .booking(booking)
                .user(user)
                .amount(booking.getTotalAmount())
                .paymentMethod(Payment.PaymentMethod.valueOf(req.getPaymentMethod()))
                .transactionId(txnId)
                .status(Payment.PaymentStatus.SUCCESS)
                .build();
        paymentRepository.save(payment);

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return payment;
    }

    public void sendPaymentOtp(String email) {
        otpService.generateAndSendOtp(email,
            OtpVerification.OtpType.EMAIL,
            OtpVerification.OtpPurpose.PAYMENT,
            null);
    }
}
