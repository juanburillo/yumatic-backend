package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.Email;
import lombok.*;

// TODO create validations.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginUserRequest {

    @Email
    private String email;

    private String password;

}
