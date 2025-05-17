package com.yumatic.backend.infrastructure.primary.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserResponse {

    private Long id;

    private String email;

    private String name;

    private String password;

}
