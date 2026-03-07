package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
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
public class RegisterUserRequest {

    @NotBlank(
            message = "Email must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 254,
            message = "Email must not exceed 254 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    @Email(
            message = "Must provide a valid email.",
            groups = ValidationSequences.FormatValidation.class
    )
    private String email;

    @NotBlank(
            message = "Name must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 32,
            message = "Name must not exceed 32 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    @Pattern(
            regexp = "^[\\p{L}\\p{M}\\s'-]+$",
            message = "Name must only contain letters, spaces, hyphens, and apostrophes.",
            groups = ValidationSequences.PatternValidation.class
    )
    private String name;

    @NotBlank(
            message = "Password must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            min = 8,
            max = 128,
            message = "Password must be between 8 and 128 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, and one number.",
            groups = ValidationSequences.PatternValidation.class
    )
    private String password;

}
