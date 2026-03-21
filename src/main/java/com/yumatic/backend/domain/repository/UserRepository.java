package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    Optional<User> findByCustomerId(String customerId);

    Optional<User> findByVerificationToken(String token);

    Optional<User> findByPasswordResetToken(String token);

    User save(User user);

    void deleteById(UUID id);

}
