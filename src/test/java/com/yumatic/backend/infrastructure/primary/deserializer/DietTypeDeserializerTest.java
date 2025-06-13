package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.yumatic.backend.domain.enums.DietType;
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
@DisplayName("DietTypeDeserializer")
class DietTypeDeserializerTest {

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @InjectMocks
    private DietTypeDeserializer underTest;

    @ParameterizedTest(name = "Input: \"{0}\" → Expected: {1}")
    @CsvSource({
            "VEGETARIAN,VEGETARIAN",
            "vegetarian,VEGETARIAN",
            "vEgEtArIaN,VEGETARIAN",
            "'gluten free',GLUTEN_FREE",
            "'gluten-free',GLUTEN_FREE"
    })
    @DisplayName("Should return correct diet type for various input formats")
    void shouldReturnCorrectDietTypeForVariousInputFormats(String input, DietType expected) throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(input);

        // Act
        DietType result = underTest.deserialize(jsonParser, deserializationContext);

        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException with invalid value")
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
