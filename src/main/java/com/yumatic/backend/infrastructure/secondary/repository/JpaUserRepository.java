package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByCustomerId(String customerId);

    Optional<UserEntity> findByVerificationToken(String token);

    Optional<UserEntity> findByPasswordResetToken(String token);

}
