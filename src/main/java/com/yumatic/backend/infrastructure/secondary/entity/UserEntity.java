package com.yumatic.backend.infrastructure.secondary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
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

    @Column(name = "verification_token", length = 36)
    private String verificationToken;

    @Column(name = "password_reset_token",  length = 36)
    private String passwordResetToken;

}
