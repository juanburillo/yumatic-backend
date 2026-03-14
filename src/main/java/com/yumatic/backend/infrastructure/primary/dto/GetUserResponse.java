package com.yumatic.backend.infrastructure.primary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetUserResponse {

    private UUID id;

    private String email;

    private String name;

    private byte generationTokens;

    private LocalDate lastGenerationDate;

    private boolean isPro;

}
