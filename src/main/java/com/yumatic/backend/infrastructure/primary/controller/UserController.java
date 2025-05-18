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

/**
 * REST controller for managing users.
 * This class provides endpoints for registering new users
 * and for logging in.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Registers a new user in the database.
     *
     * @param registerUserRequest the request containing email, name, and user password.
     * @return a {@link RegisterUserResponse} object with the saved details.
     */
    @PostMapping("/register")
    public RegisterUserResponse register(@Valid @RequestBody RegisterUserRequest registerUserRequest) {
        return toDto(userService.register(fromRegisterDtoToDomain(registerUserRequest)));
    }

    /**
     * Validates user credentials and logs the user in.
     *
     * @param loginUserRequest the request containing email and password.
     * @return a JWT string.
     */
    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginUserRequest loginUserRequest) {
        return userService.login(fromLoginDtoToDomain(loginUserRequest));
    }

    /**
     * Transforms a {@link RegisterUserRequest} into a {@link User} domain model.
     *
     * @param registerUserRequest a {@link RegisterUserRequest}.
     * @return the corresponding {@link User} model.
     */
    private User fromRegisterDtoToDomain(RegisterUserRequest registerUserRequest) {
        return User.builder()
                .email(registerUserRequest.getEmail())
                .name(registerUserRequest.getName())
                .password(registerUserRequest.getPassword())
                .build();
    }

    /**
     * Transforms a {@link LoginUserRequest} into a {@link User} domain model.
     *
     * @param loginUserRequest a {@link LoginUserRequest}.
     * @return the corresponding {@link User} model.
     */
    private User fromLoginDtoToDomain(LoginUserRequest loginUserRequest) {
        return User.builder()
                .email(loginUserRequest.getEmail())
                .password(loginUserRequest.getPassword())
                .build();
    }

    /**
     * Transforms a {@link User} domain model into a {@link RegisterUserResponse}.
     *
     * @param user a {@link User} domain model.
     * @return the corresponding {@link RegisterUserResponse}.
     */
    private RegisterUserResponse toDto(User user) {
        return RegisterUserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .password(user.getPassword())
                .build();
    }

}
