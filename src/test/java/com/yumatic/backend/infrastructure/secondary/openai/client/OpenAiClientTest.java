package com.yumatic.backend.infrastructure.secondary.openai.client;
/*
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.dto.ChatResponse;
import com.yumatic.backend.infrastructure.secondary.openai.dto.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OpenAiClient")
*/
class OpenAiClientTest {
    /*
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OpenAiClient underTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(underTest, "model", "gpt-4o-mini");
        ReflectionTestUtils.setField(underTest, "apiUrl", "http://fake-api-url.com");
    }

    private GenerateRecipeRequest buildValidRecipeRequest() {
        return new GenerateRecipeRequest(
                List.of("Steak", "Rice"),
                "LUNCH",
                "OMNIVORE",
                500
        );
    }

    @Test
    @DisplayName("Should return parsed RecipeResponse when API returns valid JSON")
    void shouldReturnParsedRecipeResponseWhenApiReturnsValidJson() {
        // Arrange
        GenerateRecipeRequest request = buildValidRecipeRequest();

        String json = """
            {
                "title": "Grilled Steak & Rice",
                "description": "A healthy, high-protein meal.",
                "mealType": "LUNCH",
                "dietType": "OMNIVORE",
                "calories": 500,
                "ingredients": ["Steak", "Rice"],
                "preparationGuide": "Step 1\\nStep 2",
                "finalTips": "Serve hot."
            }
        """;

        ChatResponse response = new ChatResponse(List.of(
                new ChatResponse.Choice(0, new Message("assistant", "```json\n" + json + "\n```"))
        ));

        when(restTemplate.postForObject(anyString(), any(), eq(ChatResponse.class)))
                .thenReturn(response);

        // Act
        GenerateRecipeResponse result = underTest.generateRecipe(request);

        // Assert
        verify(restTemplate).postForObject(anyString(), any(), eq(ChatResponse.class));

        assertThat(result)
                .isNotNull()
                .extracting(GenerateRecipeResponse::getTitle, GenerateRecipeResponse::getCalories)
                .containsExactly("Grilled Steak & Rice", 500);
    }

    @Test
    @DisplayName("Should return null when API returns empty response")
    void shouldReturnNullWhenApiReturnsEmptyResponse() {
        // Arrange
        when(restTemplate.postForObject(anyString(), any(), eq(ChatResponse.class)))
                .thenReturn(null);

        // Act
        GenerateRecipeResponse result = underTest.generateRecipe(buildValidRecipeRequest());

        // Assert
        verify(restTemplate).postForObject(anyString(), any(), eq(ChatResponse.class));

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should return null when JSON parsing fails")
    void shouldReturnNullWhenJsonParsingFails() {
        // Arrange
        ChatResponse response = new ChatResponse(List.of(
           new ChatResponse.Choice(0, new Message("assistant", "```json\n{ invalid json }\n```"))
        ));

        when(restTemplate.postForObject(anyString(), any(), eq(ChatResponse.class)))
                .thenReturn(response);

        // Act
        GenerateRecipeResponse result = underTest.generateRecipe(buildValidRecipeRequest());

        // Assert
        verify(restTemplate).postForObject(anyString(), any(), eq(ChatResponse.class));

        assertThat(result).isNull();
    }
    */
}
