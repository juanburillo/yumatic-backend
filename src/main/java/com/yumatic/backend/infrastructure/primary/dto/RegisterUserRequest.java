package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterUserRequest {

    @NotBlank(message = "Email must be specified")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    @Email(message = "Must provide a valid email") // TODO check for email existence.
    private String email;

    @NotBlank(message = "Name must be specified")
    @Size(max = 32, message = "Name must not exceed 32 characters")
    @Pattern(
            regexp = "^[a-zA-Z\\s'-]+$",
            message = "Name must only contain letters, spaces, hyphens, and apostrophes")
    private String name;

    @NotBlank(message = "Password must be specified")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, and one number"
    )
    private String password;

}
