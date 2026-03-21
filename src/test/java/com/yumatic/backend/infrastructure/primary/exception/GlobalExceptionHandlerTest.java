package com.yumatic.backend.infrastructure.primary.exception;

import com.yumatic.backend.domain.exception.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    @Mock
    private BindingResult bindingResult;

    @Mock
    private MethodArgumentNotValidException methodArgumentNotValidException;

    @InjectMocks
    private GlobalExceptionHandler underTest;

    @Test
    @DisplayName("Should return correct response when handling ActiveSubscriptionException")
    void shouldReturnCorrectResponseWhenHandlingActiveSubscriptionException() {
        // Arrange
        ActiveSubscriptionException exception = new ActiveSubscriptionException();

        // Act
        ResponseEntity<Object> response = underTest.handleActiveSubscription(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 409)
                .containsEntry("error", "Conflict")
                .containsEntry("message", "Account cannot be deleted since it has an active Pro subscription.");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling EmailAlreadyExistsException")
    void shouldReturnCorrectResponseWhenHandlingEmailAlreadyExistsException() {
        // Arrange
        String email = "user@example.com";
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(email);

        // Act
        ResponseEntity<Object> response = underTest.handleEmailAlreadyExists(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 400)
                .containsEntry("error", "Bad Request")
                .containsEntry("message", "Email is already in use: " + email);
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling InvalidTokenException")
    void shouldReturnCorrectResponseWhenHandlingInvalidTokenException() {
        // Arrange
        InvalidTokenException exception = new InvalidTokenException();

        // Act
        ResponseEntity<Object> response = underTest.handleInvalidToken(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 400)
                .containsEntry("error", "Bad Request")
                .containsEntry("message", "Invalid or expired token.");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling NoGenerationTokensLeftException")
    void shouldReturnCorrectResponseWhenHandlingNoGenerationTokensLeftException() {
        // Arrange
        NoGenerationTokensLeftException exception = new NoGenerationTokensLeftException();

        // Act
        ResponseEntity<Object> response = underTest.handleNoGenerationTokensLeft(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 429)
                .containsEntry("error", "Too Many Requests")
                .containsEntry("message", "You used all your generation tokens for today. Try again tomorrow.");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling RecipeGenerationFailedException")
    void shouldReturnCorrectResponseWhenHandlingRecipeGenerationFailedException() {
        // Arrange
        RecipeGenerationFailedException exception = new RecipeGenerationFailedException();

        // Act
        ResponseEntity<Object> response = underTest.handleRecipeGenerationFailed(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 500)
                .containsEntry("error", "Internal Server Error")
                .containsEntry("message", "Recipe generation failed. Please try again.");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling RecipeNotFoundException")
    void shouldReturnCorrectResponseWhenHandlingRecipeNotFoundException() {
        // Arrange
        UUID recipeId = UUID.randomUUID();
        RecipeNotFoundException exception = new RecipeNotFoundException(recipeId);

        // Act
        ResponseEntity<Object> response = underTest.handleRecipeNotFound(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 404)
                .containsEntry("error", "Not Found")
                .containsEntry("message", "Recipe not found: " + recipeId);
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling SavedRecipesLimitReachedException")
    void shouldReturnCorrectResponseWhenHandlingSavedRecipesLimitReachedException() {
        // Arrange
        UUID recipeId = UUID.randomUUID();
        SavedRecipesLimitReachedException exception = new SavedRecipesLimitReachedException();

        // Act
        ResponseEntity<Object> response = underTest.handleSavedRecipesLimitReached(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 429)
                .containsEntry("error", "Too Many Requests")
                .containsEntry("message", "You cannot save more recipes. The limit was reached.");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling UserNotFoundException")
    void shouldReturnCorrectResponseWhenHandlingUserNotFoundException() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UserNotFoundException exception = new UserNotFoundException(userId);

        // Act
        ResponseEntity<Object> response = underTest.handleUserNotFound(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 404)
                .containsEntry("error", "Not Found")
                .containsEntry("message", "User not found: " + userId);
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);
    }

    @Test
    @DisplayName("Should return correct response when handling MethodArgumentNotValidException with single field error")
    void shouldReturnCorrectResponseWhenHandlingMethodArgumentNotValidExceptionWithSingleFieldError() {
        // Arrange
        FieldError fieldError = new FieldError("user", "email", "Email must be specified");

        when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        // Act
        ResponseEntity<Object> response = underTest.handleMethodArgumentNotValid(methodArgumentNotValidException);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 400)
                .containsEntry("error", "Bad Request");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);

        Map<String, String> expectedMessages = Map.of("email", "Email must be specified");
        assertThat(body).containsEntry("message", expectedMessages);
    }

    @Test
    @DisplayName("Should return correct response when handling MethodArgumentNotValidException with multiple field errors")
    void shouldReturnCorrectResponseWhenHandlingMethodArgumentNotValidExceptionWithMultipleFieldErrors() {
        // Arrange
        List<FieldError> fieldErrors = List.of(
                new FieldError("user", "email", "Email must be specified"),
                new FieldError("user", "password", "Password must be specified")
        );

        when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        // Act
        ResponseEntity<Object> response = underTest.handleMethodArgumentNotValid(methodArgumentNotValidException);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body)
                .containsEntry("status", 400)
                .containsEntry("error", "Bad Request");
        assertThat(body.get("timestamp"))
                .isNotNull()
                .isInstanceOf(LocalDateTime.class);

        Map<String, String> messages = (Map<String, String>) body.get("message");
        assertThat(messages)
                .hasSize(2)
                .containsEntry("email", "Email must be specified")
                .containsEntry("password", "Password must be specified");
    }

    @Test
    @DisplayName("All exception handlers include required fields")
    void allExceptionHandlersIncludeRequiredFields() {
        // Arrange
        when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("user", "email", "Email must be specified")
        ));

        // Act & Assert
        ResponseEntity<Object> activeSubscriptionResponse = underTest.handleActiveSubscription(
                new ActiveSubscriptionException()
        );
        validateResponseStructure(activeSubscriptionResponse);

        ResponseEntity<Object> emailAlreadyExistsResponse = underTest.handleEmailAlreadyExists(
                new EmailAlreadyExistsException("user@example.com")
        );
        validateResponseStructure(emailAlreadyExistsResponse);

        ResponseEntity<Object> invalidTokenResponse = underTest.handleInvalidToken(
                new InvalidTokenException()
        );
        validateResponseStructure(invalidTokenResponse);

        ResponseEntity<Object> noGenerationTokensLeftResponse = underTest.handleNoGenerationTokensLeft(
                new NoGenerationTokensLeftException()
        );
        validateResponseStructure(noGenerationTokensLeftResponse);

        ResponseEntity<Object> recipeGenerationFailedResponse = underTest.handleRecipeGenerationFailed(
                new RecipeGenerationFailedException()
        );
        validateResponseStructure(recipeGenerationFailedResponse);

        ResponseEntity<Object> recipeNotFoundResponse = underTest.handleRecipeNotFound(
                new RecipeNotFoundException(UUID.randomUUID())
        );
        validateResponseStructure(recipeNotFoundResponse);

        ResponseEntity<Object> savedRecipesLimitReachedResponse = underTest.handleSavedRecipesLimitReached(
                new SavedRecipesLimitReachedException()
        );
        validateResponseStructure(savedRecipesLimitReachedResponse);

        ResponseEntity<Object> userNotFoundResponse = underTest.handleUserNotFound(
                new UserNotFoundException(UUID.randomUUID())
        );
        validateResponseStructure(userNotFoundResponse);

        ResponseEntity<Object> methodArgumentNotValidResponse = underTest.handleMethodArgumentNotValid(
                methodArgumentNotValidException
        );
        validateResponseStructure(methodArgumentNotValidResponse);
    }

    private void validateResponseStructure(ResponseEntity<Object> response) {
        assertThat(response).isNotNull();
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();

        assertThat(body)
                .containsKey("timestamp")
                .containsKey("status")
                .containsKey("error")
                .containsKey("message");

        assertThat(body.get("timestamp")).isInstanceOf(LocalDateTime.class);
        assertThat(body.get("status")).isInstanceOf(Integer.class);
        assertThat(body.get("error")).isInstanceOf(String.class);
    }

}
