package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.primary.dto.LoginUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public RegisterUserResponse register(@Valid @RequestBody RegisterUserRequest request) {
        return toDto(userService.register(toDomain(request)));
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginUserRequest request) {
        return userService.login(toDomain(request));
    }

    private User toDomain(RegisterUserRequest dto) {
        return User.builder()
                .email(dto.getEmail())
                .name(dto.getName())
                .password(dto.getPassword())
                .build();
    }

    private User toDomain(LoginUserRequest dto) {
        return User.builder()
                .email(dto.getEmail())
                .password(dto.getPassword())
                .build();
    }

    private RegisterUserResponse toDto(User domain) {
        return RegisterUserResponse.builder()
                .id(domain.getId())
                .email(domain.getEmail())
                .name(domain.getName())
                .password(domain.getPassword())
                .build();
    }

}
