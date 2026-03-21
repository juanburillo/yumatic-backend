package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.model.User;

import java.util.UUID;

public interface UserService {

    User register(User user);

    String login(User user);

    User findById(UUID id);

    User getAuthenticatedUser();

    boolean isUserPro();

    User updateProfile(String email, String name);

    void updatePassword(String currentPassword, String newPassword);

    void deleteAccount(String password);

    boolean hasGenerationTokens();

    void upgradeToPro(UUID userId, String customerId);

    void downgradeFromPro(String customerId);

    void verifyEmail(String token);

    void requestPasswordReset(String email);

    void resetPassword(String token, String newPassword);

}
