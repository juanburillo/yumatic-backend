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
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toDomain;
import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toGenerateRequestDto;

@Component
@RequiredArgsConstructor
public class OpenAiClient implements GenerationClient {

    private final WebClient openAiWebClient;

    @Value("${openai.api.url}")
    private String apiUrl;

    @Value("${openai.api.model}")
    private String model;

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
                .block();

        // Check if response is valid.
        if (chatResponse == null || chatResponse.getChoices() == null || chatResponse.getChoices().isEmpty()) {
            return null;
        }

        // Extract the JSON response content from the first choice.
        String jsonResponse = chatResponse.getChoices().get(0).getMessage().getContent().replaceAll("```json|```", "").trim();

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
        StringBuilder prompt = new StringBuilder("Generate a recipe in JSON format with the following structure: ");

        // Define the expected JSON structure for the recipe.
        prompt.append("{ \"title\": string, \"description\": string, \"mealType\": string, \"dietType\": string, ");
        prompt.append("\"calories\": integer, \"ingredients\": [string], \"preparationGuide\": string, \"finalTips\": string }.");

        // Calories.
        prompt.append(" Target approximately ").append(generateRecipeRequest.getCalories()).append(" kcal");

        // Diet type.
        prompt.append(" for a ").append(generateRecipeRequest.getDietType()).append(" diet");

        // Meal type.
        prompt.append(" as a ").append(generateRecipeRequest.getMealType()).append(" meal");

        // Ingredients.
        prompt.append(". Only use these ingredients (no need to use all): ");
        String ingredients = String.join(", ", generateRecipeRequest.getIngredients());
        prompt.append(ingredients);
        prompt.append(". Include the ingredient proportions.");

        // Ensure the response is valid JSON.
        prompt.append("Ensure the response is valid JSON with \"dietType\" and \"mealType\" fields matching the request. Separate the preparation guide steps with line breaks.");

        if (!lang.equals(Language.ENGLISH)) {
            prompt.append("The \"title\", \"description\", \"ingredients\", \"preparationGuide\", and \"finalTips\" fields must be in ")
                    .append(lang)
                    .append(". Translate the ingredients if needed. The rest must be in ENGLISH.");
        }

        return new ChatRequest(this.model, prompt.toString());
    }

}
