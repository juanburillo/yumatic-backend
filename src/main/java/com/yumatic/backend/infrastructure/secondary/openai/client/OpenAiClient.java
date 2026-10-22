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
                {"title":string,"description":string,"mealType":string,"dietTypes":[string],"calories":integer,"ingredients":[string],"preparationGuide":string,"finalTips":string,"servings":integer,"prepMinutes":integer,"cookMinutes":integer}
                Rules:
                - mealType and dietTypes must exactly match the requested values.
                - calories is per serving and should be close to the requested value.
                - servings is how many portions the ingredient amounts make; prepMinutes and cookMinutes are realistic active preparation and cooking times (cookMinutes is 0 for no-cook dishes).
                - Include proportions in each ingredient.
                - Separate preparationGuide steps with newlines.
                Choosing ingredients:
                - The ingredient list is everything the user has in their kitchen, not a list to use up.
                - First pick ONE dish a good home cook would actually make with some of them, then use only what that dish needs.
                - Use as few ingredients as the dish needs: usually 3 to 7 from the list. Never use more than 8.
                - Never add an ingredient just because it is available. Every ingredient must have a clear role and fit with the rest.
                - Leave out ingredients that do not belong in the dish, even if that means most of the list goes unused.
                - Do not use ingredients that are not in the list, except basic staples (water, salt, pepper, cooking oil).""";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append(generateRecipeRequest.getMealType()).append(" recipe, ")
                .append(String.join(", ", generateRecipeRequest.getDietTypes())).append(" diet, ~")
                .append(generateRecipeRequest.getCalories()).append(" kcal. ")
                .append("Available ingredients (pick only what the dish needs): ")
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
