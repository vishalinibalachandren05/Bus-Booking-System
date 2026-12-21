package com.busbooking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_verifications")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OtpVerification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String contact;
    private String otp;

    @Enumerated(EnumType.STRING)
    private OtpType otpType;

    @Enumerated(EnumType.STRING)
    private OtpPurpose purpose = OtpPurpose.SIGNUP;

    private boolean isUsed = false;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum OtpType { EMAIL, PHONE }
    public enum OtpPurpose { SIGNUP, LOGIN, PAYMENT }
}
