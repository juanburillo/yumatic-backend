package com.yumatic.backend.infrastructure.primary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserProfileResponse {

    private UUID id;

    private String email;

    private String name;

}
