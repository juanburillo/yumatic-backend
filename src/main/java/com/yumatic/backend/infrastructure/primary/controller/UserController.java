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

// TODO comment class.
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public RegisterUserResponse register(@Valid @RequestBody RegisterUserRequest registerUserRequest) {
        return toDto(userService.register(fromRegisterDtoToDomain(registerUserRequest)));
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginUserRequest loginUserRequest) {
        return userService.login(fromLoginDtoToDomain(loginUserRequest));
    }

    private User fromRegisterDtoToDomain(RegisterUserRequest registerUserRequest) {
        return User.builder()
                .email(registerUserRequest.getEmail())
                .name(registerUserRequest.getName())
                .password(registerUserRequest.getPassword())
                .build();
    }

    private User fromLoginDtoToDomain(LoginUserRequest loginUserRequest) {
        return User.builder()
                .email(loginUserRequest.getEmail())
                .password(loginUserRequest.getPassword())
                .build();
    }

    private RegisterUserResponse toDto(User user) {
        return RegisterUserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .password(user.getPassword())
                .build();
    }

}
