package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.yumatic.backend.domain.enums.MealType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MealTypeDeserializer")
public class MealTypeDeserializerTest {

    @Mock
    private JsonParser jsonParser;
    
    @Mock
    private DeserializationContext deserializationContext;
    
    @InjectMocks
    private MealTypeDeserializer underTest;

    @Test
    @DisplayName("Should return correct meal type with exact enum value")
    void shouldReturnCorrectMealTypeWithExactValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("BREAKFAST");

        // Act
        MealType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(MealType.BREAKFAST);
    }

    @Test
    @DisplayName("Should return correct meal type with lowercase value")
    void shouldReturnCorrectMealTypeWithLowercaseValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("breakfast");

        // Act
        MealType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(MealType.BREAKFAST);
    }

    @Test
    @DisplayName("Should return correct meal type with mixed-cased value")
    void shouldReturnCorrectMealTypeWithMixedCaseValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("bReAkFaSt");

        // Act
        MealType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(MealType.BREAKFAST);
    }

    @Test
    @DisplayName("Should return IllegalArgumentException with invalid value")
    void shouldThrowIllegalArgumentExceptionWithInvalidValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("INVALID_MEAL_TYPE");

        // Act & Assert
        assertThatThrownBy(() -> underTest.deserialize(jsonParser, deserializationContext))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should throw NullPointerException with null value")
    void shouldThrowNullPointerExceptionWithNullValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> underTest.deserialize(jsonParser, deserializationContext))
                .isInstanceOf(NullPointerException.class);
    }

}
