package com.yumatic.backend.infrastructure.security.service;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.security.model.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserDetailsServiceImpl")
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl underTest;

    @Test
    @DisplayName("Should load UserDetails when user exists")
    void shouldLoadUserDetailsWhenUserExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@example.com";
        String password = "TestPassword123";
        User user = new User(
                id,
                email,
                "Test User",
                password,
                (byte) 3,
                null
        );

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        // Act
        UserDetails result = underTest.loadUserByUsername(id.toString());

        // Assert
        verify(userRepository).findById(id);

        assertThat(result)
                .isNotNull()
                .isInstanceOf(UserPrincipal.class)
                .extracting(UserDetails::getUsername, UserDetails::getPassword)
                .containsExactly(email, password);
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when user does not exist")
    void shouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> underTest.loadUserByUsername(id.toString()))
                .isInstanceOf(UsernameNotFoundException.class);
    }

}
