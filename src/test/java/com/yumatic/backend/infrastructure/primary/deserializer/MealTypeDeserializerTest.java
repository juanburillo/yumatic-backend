package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.yumatic.backend.domain.enums.MealType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MealTypeDeserializer")
class MealTypeDeserializerTest {

    @Mock
    private JsonParser jsonParser;
    
    @Mock
    private DeserializationContext deserializationContext;
    
    @InjectMocks
    private MealTypeDeserializer underTest;

    @ParameterizedTest(name = "Input: \"{0}\" → Expected: {1}")
    @CsvSource({
            "BREAKFAST,BREAKFAST",
            "breakfast,BREAKFAST",
            "bReAkFaSt,BREAKFAST"
    })
    @DisplayName("Should return correct meal type for various input formats")
    void shouldReturnCorrectMealTypeForVariousInputFormats(String input, MealType expected) throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(input);

        // Act
        MealType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException with invalid value")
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
