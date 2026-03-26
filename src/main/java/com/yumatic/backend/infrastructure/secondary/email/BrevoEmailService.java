package com.yumatic.backend.infrastructure.secondary.email;

import com.yumatic.backend.domain.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrevoEmailService implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.front-url}")
    private String frontUrl;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Override
    public void sendVerificationEmail(String toEmail, UUID token) {
        try {
            Context context = new Context();
            context.setVariable("verificationUrl", frontUrl + "/verify-email?token=" + token);

            String html = templateEngine.process("email/verification", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(new InternetAddress(fromEmail, "Yumatic"));
            helper.setTo(toEmail);
            helper.setSubject("\uD83C\uDF5D Verify your email address");
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("Failed to send verification email", e);
        }
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, UUID token) {
        try {
            Context context = new Context();
            context.setVariable("passwordResetUrl", frontUrl + "/forgot-password/reset?token=" + token);

            String html = templateEngine.process("email/password-reset", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(new InternetAddress(fromEmail, "Yumatic"));
            helper.setTo(toEmail);
            helper.setSubject("\uD83D\uDD11 Reset your Yumatic password");
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    @Override
    public void sendWelcomeToProEmail(String toEmail) {
        try {
            Context context = new Context();
            context.setVariable("welcomeToProUrl", frontUrl + "/generator?success=true");

            String html = templateEngine.process("/email/welcome-to-pro", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(new InternetAddress(fromEmail, "Yumatic"));
            helper.setTo(toEmail);
            helper.setSubject("\uD83D\uDC8E Welcome to Yumatic Pro!");
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("Failed to send welcome to pro email", e);
        }
    }

}