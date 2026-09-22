package com.yumatic.backend.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
public class User {

    private UUID id;

    private String email;

    private String name;

    private String password;

    private byte generationTokens;

    private LocalDate lastGenerationDate;

    private boolean isPro;

    private String customerId;

    private UUID verificationToken;

    private UUID passwordResetToken;

    private Instant verificationTokenExpiresAt;

    private Instant passwordResetTokenExpiresAt;

    public User(UUID id, String email, String name, String password, byte generationTokens,
                LocalDate lastGenerationDate, boolean isPro, String customerId,
                UUID verificationToken, UUID passwordResetToken) {
        this(id, email, name, password, generationTokens, lastGenerationDate, isPro, customerId,
                verificationToken, passwordResetToken, null, null);
    }

    public User(UUID id, String email, String name, String password, byte generationTokens,
                LocalDate lastGenerationDate, boolean isPro, String customerId,
                UUID verificationToken, UUID passwordResetToken,
                Instant verificationTokenExpiresAt, Instant passwordResetTokenExpiresAt) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.password = password;
        this.generationTokens = generationTokens;
        this.lastGenerationDate = lastGenerationDate;
        this.isPro = isPro;
        this.customerId = customerId;
        this.verificationToken = verificationToken;
        this.passwordResetToken = passwordResetToken;
        this.verificationTokenExpiresAt = verificationTokenExpiresAt;
        this.passwordResetTokenExpiresAt = passwordResetTokenExpiresAt;
    }

}
