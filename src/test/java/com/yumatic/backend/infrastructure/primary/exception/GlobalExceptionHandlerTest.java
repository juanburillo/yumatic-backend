package com.yumatic.backend.infrastructure.primary.exception;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.exception.InvalidCredentialsException;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler")
public class GlobalExceptionHandlerTest {

    @Mock
    private BindingResult bindingResult;

    @Mock
    private MethodArgumentNotValidException methodArgumentNotValidException;

    @InjectMocks
    private GlobalExceptionHandler underTest;

    @Test
    @DisplayName("Should return correct response when handling EmailAlreadyExistsException")
    void shouldReturnCorrectResponseWhenHandlingEmailAlreadyExistsException() {
        // Arrange
        String email = "test@example.com";
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(email);

        // Act
        ResponseEntity<Object> response = underTest.handleEmailAlreadyExists(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body.get("status")).isEqualTo(400);
        assertThat(body.get("error")).isEqualTo("Bad Request");
        assertThat(body.get("message")).isEqualTo("Email is already in use: " + email);
        assertThat(body.get("timestamp")).isNotNull();
        assertThat(body.get("timestamp") instanceof LocalDateTime).isTrue();
    }

    @Test
    @DisplayName("Should return correct response when handling IngredientNotFoundException")
    void shouldReturnCorrectResponseWhenHandlingIngredientNotFoundException() {
        // Arrange
        String ingredientName = "Rotten Carrot";
        IngredientNotFoundException exception = new IngredientNotFoundException(ingredientName);

        // Act
        ResponseEntity<Object> response = underTest.handleIngredientNotFound(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body.get("status")).isEqualTo(404);
        assertThat(body.get("error")).isEqualTo("Not Found");
        assertThat(body.get("message")).isEqualTo("Ingredient not found: " + ingredientName);
        assertThat(body.get("timestamp")).isNotNull();
        assertThat(body.get("timestamp") instanceof LocalDateTime).isTrue();
    }

    @Test
    @DisplayName("Should return correct response when handling InvalidCredentialsException")
    void shouldReturnCorrectResponseWhenHandlingInvalidCredentialsException() {
        // Arrange
        InvalidCredentialsException exception = new InvalidCredentialsException();

        // Act
        ResponseEntity<Object> response = underTest.handleInvalidCredentials(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body.get("status")).isEqualTo(401);
        assertThat(body.get("error")).isEqualTo("Unauthorized");
        assertThat(body.get("message")).isEqualTo("Invalid credentials");
        assertThat(body.get("timestamp")).isNotNull();
        assertThat(body.get("timestamp") instanceof LocalDateTime).isTrue();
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
        assertThat(body.get("status")).isEqualTo(400);
        assertThat(body.get("error")).isEqualTo("Bad Request");
        assertThat(body.get("timestamp")).isNotNull();
        assertThat(body.get("timestamp") instanceof LocalDateTime).isTrue();

        Map<String, String> expectedMessages = Map.of("email", "Email must be specified");
        assertThat(expectedMessages).isEqualTo(body.get("message"));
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
        assertThat(body.get("status")).isEqualTo(400);
        assertThat(body.get("error")).isEqualTo("Bad Request");
        assertThat(body.get("timestamp")).isNotNull();
        assertThat(body.get("timestamp") instanceof LocalDateTime).isTrue();

        Map<String, String> messages = (Map<String, String>) body.get("message");
        assertThat(messages).hasSize(2);
        assertThat(messages.get("email")).isEqualTo("Email must be specified");
        assertThat(messages.get("password")).isEqualTo("Password must be specified");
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
        ResponseEntity<Object> emailAlreadyExistsResponse = underTest.handleEmailAlreadyExists(
                new EmailAlreadyExistsException("test@example.com")
        );
        validateResponseStructure(emailAlreadyExistsResponse);

        ResponseEntity<Object> ingredientNotFoundResponse = underTest.handleIngredientNotFound(
                new IngredientNotFoundException("Rotten Carrot")
        );
        validateResponseStructure(ingredientNotFoundResponse);

        ResponseEntity<Object> invalidCredentialsResponse = underTest.handleInvalidCredentials(
                new InvalidCredentialsException()
        );
        validateResponseStructure(invalidCredentialsResponse);

        ResponseEntity<Object> methodArgumentNotValidResponse = underTest.handleMethodArgumentNotValid(
                methodArgumentNotValidException
        );
        validateResponseStructure(methodArgumentNotValidResponse);
    }

    private void validateResponseStructure(ResponseEntity<Object> response) {
        assertThat(response).isNotNull();
        assertThat(response.getBody()).isNotNull();

        Map<String, Object> body = (Map<String, Object>) response.getBody();

        assertThat(body.containsKey("timestamp")).isTrue();
        assertThat(body.containsKey("status")).isTrue();
        assertThat(body.containsKey("error")).isTrue();
        assertThat(body.containsKey("message")).isTrue();

        assertThat(body.get("timestamp") instanceof LocalDateTime).isTrue();
        assertThat(body.get("status") instanceof Integer).isTrue();
        assertThat(body.get("error") instanceof String).isTrue();
    }

}
