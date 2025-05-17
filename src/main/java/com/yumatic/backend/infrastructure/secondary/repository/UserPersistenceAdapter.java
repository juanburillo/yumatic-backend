package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Persistence adapter for managing User entities.
 * This class implements the UserRepository interface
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
     * @return an Optional containing the found User, or empty if not found.
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    /**
     * Saves a User to the database.
     *
     * @param user the domain User to persist.
     * @return the saved User.
     */
    @Override
    public User save(User user) {
        return toDomain(repository.save(toEntity(user)));
    }

    /**
     * Converts a domain User to a UserEntity.
     *
     * @param user the User to convert.
     * @return the corresponding UserEntity.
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
     * Converts a UserEntity to a domain User.
     *
     * @param entity the UserEntity to convert.
     * @return the corresponding User domain model.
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
