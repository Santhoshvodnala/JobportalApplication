package com.jobsportal.userAuth.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.jobsportal.userAuth.entity.EmailOtp;
import com.jobsportal.userAuth.repository.EmailOtpRepository;
import com.jobsportal.userAuth.repository.UserRespository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final EmailOtpRepository emailOtpRepository;
    private final EmailService emailService;
    private final UserRespository userRespository;

    @Value("${app.otp.expire-minutes:5}")
    private int otpExpiremintues;

    @Value("${app.otp.length:6}")
    private int otpLength;

    @Value("${app.otp.max-send-per-hour:5}")
    private int maxSendperhour;

    // Generate OTP
    public String GenerateCode() {
        int min = (int) Math.pow(10, otpLength - 1);
        int max = (int) Math.pow(10, otpLength) - 1;
        return String.valueOf(new Random().nextInt(max - min + 1) + min);
    }

    // Send OTP
    public String requestOtp(String email) {
        Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);

        var recent = emailOtpRepository.findByEmailAndCreatedAtAfter(email, oneHourAgo);
        if (recent.size() >= maxSendperhour) {
            throw new RuntimeException("Too many OTP requests. Try after 1 hour.");
        }

        String code = GenerateCode();

        EmailOtp otp = EmailOtp.builder()
                .email(email)
                .code(code)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plus(otpExpiremintues, ChronoUnit.MINUTES)) // FIXED
                .used(false)
                .attemps(0)
                .build();

        emailOtpRepository.save(otp);

        emailService.sendemailOtp(email, code);

        return "OTP sent successfully";
    }

    // Verify OTP
    public boolean verifyOtp(String email, String code) {

        Optional<EmailOtp> optional = emailOtpRepository.findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email);

        if (optional.isEmpty()) {
            return false;
        }

        EmailOtp otp = optional.get();

        // Expired?
        if (otp.getExpiresAt().isBefore(Instant.now())) {
            return false;
        }

        // Incorrect OTP?
        if (!otp.getCode().equals(code)) { // FIXED
            otp.setAttemps(otp.getAttemps() + 1);
            emailOtpRepository.save(otp);
            return false;
        }

        // Mark OTP as used
        otp.setUsed(true);
        emailOtpRepository.save(otp);

        return true;
    }

    // Check if email is verified
    public boolean isEmailVerified(String email) {
        Boolean map = emailOtpRepository.existsByEmailAndUsedTrue(email);
        System.out.println(map);

        return map;
    }
}
