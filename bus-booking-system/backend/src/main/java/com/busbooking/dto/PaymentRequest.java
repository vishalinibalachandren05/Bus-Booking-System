package com.busbooking.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long bookingId;
    private String paymentMethod;
    private String upiId;
    private String cardNumber;
    private String otp;
}
