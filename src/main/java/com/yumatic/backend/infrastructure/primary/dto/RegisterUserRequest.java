package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserRequest {

    @NotBlank(message = "Email must be specified")
    @Size(max = 64, message = "Email is too long")
    @Email(message = "Must provide a valid email") // TODO check for email existence.
    private String email;

    @NotBlank(message = "Name must be specified")
    @Size(min = 2, max = 32, message = "Name must be between 2 and 32 characters")
    private String name;

    @NotBlank(message = "Password must be specified")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, and one number"
    )
    private String password;

}
