package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.model.User;

public interface UserService {

    User register(User user);

    String login(User user);

    User getAuthenticatedUser();

    User updateProfile(String email, String name);

    void updatePassword(String currentPassword, String newPassword);

    void deleteAccount(String password);

    boolean hasGenerationTokens();

}
