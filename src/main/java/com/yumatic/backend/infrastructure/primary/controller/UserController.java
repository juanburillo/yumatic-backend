package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.primary.dto.*;
import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.yumatic.backend.infrastructure.mapper.UserMapper.*;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterUserResponse register(
            @Validated(ValidationSequences.Complete.class) @RequestBody RegisterUserRequest request
    ) {
        return toRegisterDto(userService.register(toDomain(request)));
    }

    @PostMapping("/auth/login")
    public String login(
            @Validated(ValidationSequences.Complete.class) @RequestBody LoginUserRequest request
    ) {
        return userService.login(toDomain(request));
    }

    @GetMapping("/users/me")
    public GetUserResponse getAuthenticatedUser() {
        return toGetDto(userService.getAuthenticatedUser());
    }

    @GetMapping("/users/me/pro")
    public boolean isUserPro() {
        return userService.isUserPro();
    }

    @PatchMapping("/users/me/profile")
    public UpdateUserProfileResponse updateProfile(
            @Validated(ValidationSequences.Complete.class) @RequestBody UpdateUserProfileRequest request
    ) {
        return toUpdateDto(userService.updateProfile(request.getEmail(), request.getName()));
    }

    @PatchMapping("/users/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassword(
            @Validated(ValidationSequences.Complete.class) @RequestBody UpdateUserPasswordRequest request
    ) {
        userService.updatePassword(request.getCurrentPassword(), request.getNewPassword());
    }

    @DeleteMapping("/users/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(
            @Validated({ValidationSequences.Complete.class}) @RequestBody DeleteUserRequest request
    ) {
        userService.deleteAccount(request.getPassword());
    }

    @PostMapping("/auth/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@RequestParam UUID token) {
        userService.verifyEmail(token);
    }

    @PostMapping("/auth/resend-verification")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resendVerification(@RequestParam String email) {
        userService.resendVerification(email);
    }

    @PostMapping("/auth/forgot-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void requestPasswordReset(@RequestParam String email) {
        userService.requestPasswordReset(email);
    }

    @PostMapping("/auth/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(
            @Validated({ValidationSequences.Complete.class}) @RequestBody ResetPasswordRequest request
    ) {
        userService.resetPassword(request.getToken(), request.getNewPassword());
    }

}
