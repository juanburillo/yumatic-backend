package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Persistence adapter for managing {@link UserEntity}.
 * <p>
 * This class implements the {@link UserRepository} interface
 * and uses JPA to interact with the database.
 */
@Repository
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepository {

    private final JpaUserRepository repository;

    /**
     * Finds a user by its email.
     *
     * @param email the email.
     * @return an {@link Optional} containing the found {@link User}, or empty if not found.
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    /**
     * Saves a user to the database.
     *
     * @param user the domain {@link User} to persist.
     * @return the saved {@link User}.
     */
    @Override
    public User save(User user) {
        return toDomain(repository.save(toEntity(user)));
    }

    /**
     * Converts a domain {@link User} to a {@link UserEntity}.
     *
     * @param user the {@link User} to convert.
     * @return the corresponding {@link UserEntity}.
     */
    private UserEntity toEntity(User user) {
        return UserEntity.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .password(user.getPassword())
                .build();
    }

    /**
     * Converts a {@link UserEntity} to a domain {@link User}.
     *
     * @param entity the {@link UserEntity} to convert.
     * @return the corresponding {@link User} domain model.
     */
    private User toDomain(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .name(entity.getName())
                .password(entity.getPassword())
                .build();
    }

}
