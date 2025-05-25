package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserRequest {

    @NotBlank(message = "Email must be specified")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    @Email(message = "Must provide a valid email")
    private String email;

    @NotBlank(message = "Password must be specified")
    @Size(max = 128, message = "Password must not exceed 128 characters")
    private String password;

}
