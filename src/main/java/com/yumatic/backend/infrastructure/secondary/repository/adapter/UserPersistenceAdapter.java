package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.mapper.UserMapper;
import com.yumatic.backend.infrastructure.secondary.repository.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

import static com.yumatic.backend.infrastructure.mapper.UserMapper.toDomain;
import static com.yumatic.backend.infrastructure.mapper.UserMapper.toEntity;

@Repository
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepository {

    private final JpaUserRepository jpaRepository;

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findByCustomerId(String customerId) {
        return jpaRepository.findByCustomerId(customerId).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findByVerificationToken(String token) {
        return jpaRepository.findByVerificationToken(token).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findByPasswordResetToken(String token) {
        return jpaRepository.findByPasswordResetToken(token).map(UserMapper::toDomain);
    }

    @Override
    public User save(User user) {
        return toDomain(jpaRepository.save(toEntity(user)));
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

}
