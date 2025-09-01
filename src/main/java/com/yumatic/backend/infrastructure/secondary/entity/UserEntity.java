package com.yumatic.backend.infrastructure.secondary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    @Column(nullable = false, name = "generation_tokens", columnDefinition = "TINYINT UNSIGNED")
    private Byte generationTokens;

    @Column(name = "last_generation_date", columnDefinition = "DATE")
    private LocalDate lastGenerationDate;

}
