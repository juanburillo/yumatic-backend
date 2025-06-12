package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.primary.dto.LoginUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterUserResponse register(@Valid @RequestBody RegisterUserRequest request) {
        return toDto(userService.register(toDomain(request)));
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginUserRequest request) {
        return userService.login(toDomain(request));
    }

    private User toDomain(RegisterUserRequest dto) {
        return new User(
                null,
                dto.getEmail(),
                dto.getName(),
                dto.getPassword()
        );
    }

    private User toDomain(LoginUserRequest dto) {
        return new User(
                null,
                dto.getEmail(),
                null,
                dto.getPassword()
        );
    }

    private RegisterUserResponse toDto(User domain) {
        return new RegisterUserResponse(
                domain.getId(),
                domain.getEmail(),
                domain.getName(),
                domain.getPassword()
        );
    }

}
