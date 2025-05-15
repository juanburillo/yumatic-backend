package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaUserRepository extends JpaRepository<UserEntity, Long> {

    Optional<User> findByEmail(String email);

}
