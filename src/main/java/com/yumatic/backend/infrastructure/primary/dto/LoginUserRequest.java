package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserRequest {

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
            message = "Password must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 128,
            message = "Password must not exceed 128 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    private String password;

}
