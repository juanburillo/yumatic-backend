package com.yumatic.backend.infrastructure.secondary.email;

import com.yumatic.backend.domain.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrevoEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.front-url}")
    private String frontUrl;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Override
    public void sendVerificationEmail(String toEmail, UUID token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Verify your Yumatic account");
        message.setText("Click the following link to verify your email:\n\n"
                + frontUrl + "/verify-email?token=" + token.toString());
        mailSender.send(message);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, UUID token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Reset your Yumatic password");
        message.setText("Click the following link to reset your password:\n\n"
                + frontUrl + "/reset-password?token=" + token.toString());
        mailSender.send(message);
    }

}
