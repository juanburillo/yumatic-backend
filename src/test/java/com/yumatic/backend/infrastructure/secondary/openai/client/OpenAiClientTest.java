package com.yumatic.backend.infrastructure.secondary.openai.client;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Recipe;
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
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OpenAiClient")
class OpenAiClientTest {

    @Mock
    private WebClient openAiWebClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    @SuppressWarnings("rawtypes")
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private OpenAiClient underTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(underTest, "model", "gpt-4o-mini");
        ReflectionTestUtils.setField(underTest, "apiUrl", "http://fake-api-url.com");
        ReflectionTestUtils.setField(underTest, "requestTimeout", Duration.ofSeconds(35));

        when(openAiWebClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        //noinspection unchecked
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
    }

    private Recipe buildValidRecipe() {
        return new Recipe(
                null, null, null, null,
                MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                List.of("Steak", "Rice"),
                null, null
        );
    }

    @Test
    @DisplayName("Should return parsed Recipe when API returns valid JSON")
    void shouldReturnParsedRecipeWhenApiReturnsValidJson() {
        // Arrange
        String json = """
                {
                    "title": "Grilled Steak & Rice",
                    "description": "A healthy, high-protein meal.",
                    "mealType": "LUNCH",
                    "dietTypes": ["OMNIVORE"],
                    "calories": 500,
                    "ingredients": ["200g Steak, seasoned", "1 cup White Rice, cooked"],
                    "preparationGuide": "Step 1\\nStep 2",
                    "finalTips": "Serve hot."
                }
                """;

        ChatResponse response = new ChatResponse(List.of(
                new ChatResponse.Choice(0, new Message("assistant", json))
        ));

        when(responseSpec.bodyToMono(ChatResponse.class)).thenReturn(Mono.just(response));

        // Act
        Recipe result = underTest.generateRecipe(buildValidRecipe(), Language.ENGLISH);

        // Assert
        verify(openAiWebClient).post();

        assertThat(result)
                .isNotNull()
                .extracting(Recipe::getTitle, Recipe::getCalories)
                .containsExactly("Grilled Steak & Rice", 500);
    }

    @Test
    @DisplayName("Should return null when API returns empty response")
    void shouldReturnNullWhenApiReturnsEmptyResponse() {
        // Arrange
        when(responseSpec.bodyToMono(ChatResponse.class)).thenReturn(Mono.empty());

        // Act
        Recipe result = underTest.generateRecipe(buildValidRecipe(), Language.ENGLISH);

        // Assert
        verify(openAiWebClient).post();

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should return null when JSON parsing fails")
    void shouldReturnNullWhenJsonParsingFails() {
        // Arrange
        ChatResponse response = new ChatResponse(List.of(
                new ChatResponse.Choice(0, new Message("assistant", "{ invalid json }"))
        ));

        when(responseSpec.bodyToMono(ChatResponse.class)).thenReturn(Mono.just(response));

        // Act
        Recipe result = underTest.generateRecipe(buildValidRecipe(), Language.ENGLISH);

        // Assert
        verify(openAiWebClient).post();

        assertThat(result).isNull();
    }

}
