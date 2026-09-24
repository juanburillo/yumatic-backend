package com.yumatic.backend.domain.service;

import java.util.UUID;

public interface EmailService {

    void sendVerificationEmail(String toEmail, UUID token);
    void sendPasswordResetEmail(String toEmail, UUID token);
    void sendWelcomeToProEmail(String toEmail);

}
