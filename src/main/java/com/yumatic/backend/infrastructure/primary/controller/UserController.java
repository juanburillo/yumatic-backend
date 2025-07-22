package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.primary.dto.GetUserResponse;
import com.yumatic.backend.infrastructure.primary.dto.LoginUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.yumatic.backend.infrastructure.mapper.UserMapper.*;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterUserResponse register(@Valid @RequestBody RegisterUserRequest request) {
        return toDto(userService.register(toDomain(request)));
    }

    @PostMapping("/auth/login")
    public String login(@Valid @RequestBody LoginUserRequest request) {
        return userService.login(toDomain(request));
    }

    @GetMapping("/users/current")
    public GetUserResponse getCurrentUser() {
        return toGetDto(userService.getCurrentUser());
    }

    @DeleteMapping("/users/current")
    public void deleteCurrentUser() {
        userService.deleteCurrentUser();
    }

}
