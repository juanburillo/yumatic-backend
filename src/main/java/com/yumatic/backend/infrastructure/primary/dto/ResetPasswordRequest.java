package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotNull(
            message = "Token must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    private UUID token;

    @NotBlank(
            message = "New password must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            min = 8,
            max = 128,
            message = "New password must be between 8 and 128 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "New password must contain at least one uppercase letter, one lowercase letter, and one number.",
            groups = ValidationSequences.PatternValidation.class
    )
    private String newPassword;

}
