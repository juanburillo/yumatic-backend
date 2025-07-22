package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserProfileRequest {

    @NotBlank(message = "Email must be specified")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    @Email(message = "Must provide a valid email")
    private String email;

    @NotBlank(message = "Name must be specified")
    @Size(max = 32, message = "Name must not exceed 32 characters")
    @Pattern(
            regexp = "^[a-zA-Z\\s'-]+$",
            message = "Name must only contain letters, spaces, hyphens, and apostrophes")
    private String name;

}
