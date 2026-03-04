package com.jobsportal.userAuth.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    public void sendemailOtp(String to, String otp) {

        SimpleMailMessage ms = new SimpleMailMessage();

        ms.setTo(to);
        ms.setSubject("Your JobsPortal verification code");

        ms.setText("Your verification code is: " + otp + "  " +
                "This code will expire in a few minutes.");
        javaMailSender.send(ms);
    }

}
