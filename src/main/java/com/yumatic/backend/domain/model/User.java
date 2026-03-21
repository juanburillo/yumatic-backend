package com.yumatic.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private UUID id;

    private String email;

    private String name;

    private String password;

    private byte generationTokens;

    private LocalDate lastGenerationDate;

    private boolean isPro;

    private String customerId;

    private String verificationToken;

    private String passwordResetToken;

}
