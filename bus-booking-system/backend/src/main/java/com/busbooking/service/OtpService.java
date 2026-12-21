package com.busbooking.service;

import com.busbooking.model.OtpVerification;
import com.busbooking.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final OtpRepository otpRepository;
    private final JavaMailSender mailSender;

    @Value("${otp.expiry.minutes}")
    private int otpExpiryMinutes;

    public String generateAndSendOtp(String contact, OtpVerification.OtpType type,
                                      OtpVerification.OtpPurpose purpose, Long userId) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        OtpVerification otpRecord = OtpVerification.builder()
                .userId(userId)
                .contact(contact)
                .otp(otp)
                .otpType(type)
                .purpose(purpose)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .build();
        otpRepository.save(otpRecord);

        if (type == OtpVerification.OtpType.EMAIL) {
            sendEmailOtp(contact, otp, purpose);
        }
        // For SMS, integrate Twilio or MSG91 here

        return otp; // return for testing; remove in production
    }

    public boolean verifyOtp(String contact, String otp, OtpVerification.OtpPurpose purpose) {
        var record = otpRepository
            .findTopByContactAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(contact, purpose);
        if (record.isEmpty()) return false;

        OtpVerification otpRecord = record.get();
        if (otpRecord.getExpiresAt().isBefore(LocalDateTime.now())) return false;
        if (!otpRecord.getOtp().equals(otp)) return false;

        otpRecord.setUsed(true);
        otpRepository.save(otpRecord);
        return true;
    }

    private void sendEmailOtp(String email, String otp, OtpVerification.OtpPurpose purpose) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("Bus Booking - OTP for " + purpose.name());
        msg.setText("Your OTP is: " + otp + "\nValid for " + otpExpiryMinutes + " minutes.");
        mailSender.send(msg);
    }
}
