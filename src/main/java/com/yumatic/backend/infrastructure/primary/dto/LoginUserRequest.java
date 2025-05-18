package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginUserRequest {

    @NotBlank(message = "Email must be specified")
    @Size(max = 64, message = "Email is too long")
    @Email(message = "Must provide a valid email")
    private String email;

    @NotBlank(message = "Password must be specified")
    @Size(max = 64, message = "Password is too long")
    private String password;

}
