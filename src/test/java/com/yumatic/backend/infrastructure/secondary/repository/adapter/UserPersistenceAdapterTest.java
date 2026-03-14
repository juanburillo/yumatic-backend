package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import com.yumatic.backend.infrastructure.secondary.repository.JpaUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserPersistenceAdapter")
class UserPersistenceAdapterTest {

    @Mock
    private JpaUserRepository jpaRepository;

    @InjectMocks
    private UserPersistenceAdapter underTest;

    @Nested
    @DisplayName("findByEmail()")
    class FindByEmailTests {
        @Test
        @DisplayName("Should return user with the given email")
        void shouldReturnUserWithTheGivenEmail() {
            // Arrange
            UUID id = UUID.randomUUID();
            String email = "user@example.com";
            String name = "Test User";
            String password = "TestPassword123";
            byte generationTokens = 3;
            UserEntity entity = new UserEntity(
                    id,
                    email,
                    name,
                    password,
                    generationTokens,
                    null,
                    false,
                    null
            );

            when(jpaRepository.findByEmail(email)).thenReturn(Optional.of(entity));

            // Act
            Optional<User> result = underTest.findByEmail(email);

            // Assert
            verify(jpaRepository).findByEmail(email);

            assertThat(result).isPresent();
            assertThat(result.get())
                    .extracting(User::getId, User::getEmail, User::getName, User::getPassword)
                    .containsExactly(id, email, name, password);
        }

        @Test
        @DisplayName("Should return empty optional when user is not found")
        void shouldReturnEmptyOptionalWhenUserIsNotFound() {
            // Arrange
            String email = "nonexistent@example.com";

            when(jpaRepository.findByEmail(email)).thenReturn(Optional.empty());

            // Act
            Optional<User> result = underTest.findByEmail(email);

            // Assert
            verify(jpaRepository).findByEmail(email);

            assertThat(result).isNotPresent();
        }
    }

    @Nested
    @DisplayName("save()")
    class SaveTests {
        @Test
        @DisplayName("Should save user and return mapped domain model")
        void shouldSaveUserAndReturnMappedDomainModel() {
            // Arrange
            UUID id = UUID.randomUUID();
            String email = "user@example.com";
            String name = "Test User";
            String password = "TestPassword123";
            byte generationTokens = 3;

            User user = new User(
                    id,
                    email,
                    name,
                    password,
                    generationTokens,
                    null,
                    false,
                    null
            );

            UserEntity entity = new UserEntity(
                    id,
                    email,
                    name,
                    password,
                    generationTokens,
                    null,
                    false,
                    null
            );

            when(jpaRepository.save(any(UserEntity.class))).thenReturn(entity);

            // Act
            User result = underTest.save(user);

            // Assert
            verify(jpaRepository).save(any(UserEntity.class));

            assertThat(result)
                    .extracting(User::getId, User::getEmail, User::getName, User::getPassword)
                    .containsExactly(id, email, name, password);
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteByIdTests {
        @Test
        @DisplayName("Should delete user by ID")
        void shouldDeleteUserById() {
            // Arrange
            UUID id = UUID.randomUUID();

            // Act
            underTest.deleteById(id);

            // Arrange
            verify(jpaRepository).deleteById(id);
        }
    }

}
