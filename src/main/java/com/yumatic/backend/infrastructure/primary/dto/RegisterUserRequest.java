package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import lombok.*;

// TODO create validations.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserRequest {

    @Email
    private String email;

    private String name;

    private String password;

}
