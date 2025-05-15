package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepository {

    private final JpaUserRepository repository;

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.empty();
    }

}
