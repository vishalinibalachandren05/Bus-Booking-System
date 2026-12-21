package com.busbooking.service;

import com.busbooking.config.JwtUtil;
import com.busbooking.dto.LoginRequest;
import com.busbooking.dto.SignupRequest;
import com.busbooking.model.OtpVerification;
import com.busbooking.model.User;
import com.busbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OtpService otpService;

    public Map<String, Object> signup(SignupRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email already registered");
        if (userRepository.existsByPhone(req.getPhone()))
            throw new RuntimeException("Phone already registered");

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(User.Role.USER)
                .isVerified(false)
                .build();
        userRepository.save(user);

        // Send OTP for verification
        otpService.generateAndSendOtp(req.getEmail(),
            OtpVerification.OtpType.EMAIL,
            OtpVerification.OtpPurpose.SIGNUP,
            user.getId());

        Map<String, Object> res = new HashMap<>();
        res.put("message", "User registered. Please verify OTP sent to " + req.getEmail());
        res.put("userId", user.getId());
        return res;
    }

    public Map<String, Object> login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");

        if (!user.isVerified())
            throw new RuntimeException("Please verify your email first");

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("user", Map.of(
            "id", user.getId(),
            "name", user.getName(),
            "email", user.getEmail(),
            "phone", user.getPhone(),
            "role", user.getRole()
        ));
        return res;
    }

    public void verifyAndActivate(String email, String otp) {
        boolean valid = otpService.verifyOtp(email, otp, OtpVerification.OtpPurpose.SIGNUP);
        if (!valid) throw new RuntimeException("Invalid or expired OTP");

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setVerified(true);
        userRepository.save(user);
    }
}
