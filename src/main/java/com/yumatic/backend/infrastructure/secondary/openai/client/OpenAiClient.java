package com.yumatic.backend.infrastructure.secondary.openai.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.service.GenerationClient;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.dto.ChatRequest;
import com.yumatic.backend.infrastructure.secondary.openai.dto.ChatResponse;
import com.yumatic.backend.infrastructure.secondary.openai.dto.Message;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toDomain;
import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toGenerateRequestDto;

@Component
@RequiredArgsConstructor
public class OpenAiClient implements GenerationClient {

    private final WebClient openAiWebClient;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.api.model}")
    private String model;

    @Value("${ai.api.request-timeout}")
    private Duration requestTimeout;

    private static final Logger log = LoggerFactory.getLogger(OpenAiClient.class);

    public Recipe generateRecipe(Recipe recipe, Language lang) {
        // Convert the RecipeRequest into a ChatRequest for OpenAI.
        ChatRequest chatRequest = toChatRequest(toGenerateRequestDto(recipe), lang);

        // Send the request to the OpenAI API.
        ChatResponse chatResponse = openAiWebClient.post()
                .uri(apiUrl)
                .bodyValue(chatRequest)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .block(requestTimeout);

        // Check if response is valid.
        if (chatResponse == null || chatResponse.getChoices() == null || chatResponse.getChoices().isEmpty()) {
            return null;
        }

        // Extract the JSON response content from the first choice.
        String jsonResponse = chatResponse.getChoices().get(0).getMessage().getContent().trim();

        // Attempt to parse JSON response.
        try {
            GenerateRecipeResponse response = new ObjectMapper().readValue(jsonResponse, GenerateRecipeResponse.class);
            return toDomain(response);
        } catch (JsonProcessingException e) {
            log.error("Error parsing recipe response JSON: {}", e.getMessage());
            return null;
        }
    }

    private ChatRequest toChatRequest(GenerateRecipeRequest generateRecipeRequest, Language lang) {
        String systemPrompt = """
                You are a recipe generator. Return ONLY valid JSON with this exact schema:
                {"title":string,"description":string,"mealType":string,"dietTypes":[string],"calories":integer,"ingredients":[string],"preparationGuide":string,"finalTips":string}
                Rules:
                - mealType and dietTypes must exactly match the requested values.
                - Include proportions in each ingredient.
                - Separate preparationGuide steps with newlines.""";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append(generateRecipeRequest.getMealType()).append(" recipe, ")
                .append(String.join(", ", generateRecipeRequest.getDietTypes())).append(" diet, ~")
                .append(generateRecipeRequest.getCalories()).append(" kcal. ")
                .append("Ingredients (use any, not necessarily all): ")
                .append(String.join(", ", generateRecipeRequest.getIngredients())).append(".");

        if (!lang.equals(Language.ENGLISH)) {
            userPrompt.append(" Translate title, description, ingredients, preparationGuide, and finalTips to ")
                    .append(lang).append(". All other fields in ENGLISH.");
        }

        ChatRequest chatRequest = new ChatRequest();
        chatRequest.setModel(this.model);
        chatRequest.setMessages(List.of(
                new Message("system", systemPrompt),
                new Message("user", userPrompt.toString())
        ));
        chatRequest.setN(1);
        chatRequest.setTemperature(0.5);
        chatRequest.setResponseFormat(Map.of("type", "json_object"));
        return chatRequest;
    }

}
