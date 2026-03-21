package com.yumatic.backend.infrastructure.primary.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetUserResponse {

    private UUID id;

    private String email;

    private String name;

    @JsonProperty("isPro")
    private boolean isPro;

    @JsonProperty("emailVerified")
    private boolean emailVerified;

}
