package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    Optional<User> findByCustomerId(String customerId);

    Optional<User> findByVerificationToken(UUID token);

    Optional<User> findByPasswordResetToken(UUID token);

    User save(User user);

    void deleteById(UUID id);

}
