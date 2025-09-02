package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserPasswordRequest {

    @NotBlank(
            message = "Current password must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 128,
            message = "Current password must not exceed 128 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    private String currentPassword;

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
