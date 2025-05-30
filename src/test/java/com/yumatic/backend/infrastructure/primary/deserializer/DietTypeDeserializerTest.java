package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.yumatic.backend.domain.enums.DietType;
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
@DisplayName("DietTypeDeserializer")
public class DietTypeDeserializerTest {

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @InjectMocks
    private DietTypeDeserializer underTest;

    @Test
    @DisplayName("Should return correct diet type with exact enum value")
    void shouldReturnCorrectDietTypeWithExactValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("VEGETARIAN");

        // Act
        DietType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(DietType.VEGETARIAN);
    }

    @Test
    @DisplayName("Should return correct diet type with lowercase value")
    void shouldReturnCorrectDietTypeWithLowercaseValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("vegetarian");

        // Act
        DietType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(DietType.VEGETARIAN);
    }

    @Test
    @DisplayName("Should return correct diet type with mixed-cased value")
    void shouldReturnCorrectDietTypeWithMixedCaseValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("vEgEtArIaN");

        // Act
        DietType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(DietType.VEGETARIAN);
    }

    @Test
    @DisplayName("Should return correct diet type with spaces in value")
    void shouldReturnCorrectDietTypeWithSpacesInValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("gluten free");

        // Act
        DietType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(DietType.GLUTEN_FREE);
    }

    @Test
    @DisplayName("Should return correct diet type with hyphens in value")
    void shouldReturnCorrectDietTypeWithHyphensInValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("gluten-free");

        // Act
        DietType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(DietType.GLUTEN_FREE);
    }

    @Test
    @DisplayName("Should return IllegalArgumentException with invalid value")
    void shouldThrowIllegalArgumentExceptionWithInvalidValue() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("INVALID_DIET_TYPE");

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
