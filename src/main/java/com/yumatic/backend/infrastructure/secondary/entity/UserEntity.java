package com.yumatic.backend.infrastructure.secondary.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 32)
    private String name; // Represents the user's first name, not a unique username.

    @Column(nullable = false, length = 128)
    private String password;

    @Column(name = "generation_tokens", nullable = false, columnDefinition = "SMALLINT")
    @ColumnDefault("3")
    private byte generationTokens;

    @Column(name = "last_generation_date", columnDefinition = "DATE")
    private LocalDate lastGenerationDate;

    @Column(name = "is_pro", nullable = false)
    private boolean isPro;

    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "verification_token")
    private UUID verificationToken;

    @Column(name = "password_reset_token")
    private UUID passwordResetToken;

    @Column(name = "verification_token_expires_at")
    private Instant verificationTokenExpiresAt;

    @Column(name = "password_reset_token_expires_at")
    private Instant passwordResetTokenExpiresAt;

    public UserEntity(UUID id, String email, String name, String password, byte generationTokens,
                      LocalDate lastGenerationDate, boolean isPro, String customerId,
                      UUID verificationToken, UUID passwordResetToken) {
        this(id, email, name, password, generationTokens, lastGenerationDate, isPro, customerId,
                verificationToken, passwordResetToken, null, null);
    }

    public UserEntity(UUID id, String email, String name, String password, byte generationTokens,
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
