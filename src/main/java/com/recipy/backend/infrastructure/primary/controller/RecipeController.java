package com.recipy.backend.infrastructure.primary.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipy.backend.infrastructure.primary.dto.RecipeRequest;
import com.recipy.backend.infrastructure.primary.dto.RecipeResponse;
import com.recipy.backend.infrastructure.secondary.openai.dto.ChatRequest;
import com.recipy.backend.infrastructure.secondary.openai.dto.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/v1/recipes")
public class RecipeController {

    private final RestTemplate restTemplate;

    public RecipeController(final RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Value("${openai.api.model}")
    private String model;

    @Value("${openai.api.url}")
    private String apiUrl;

    private static final Logger log = LoggerFactory.getLogger(RecipeController.class);

    @PostMapping
    public RecipeResponse generateRecipe(@RequestBody RecipeRequest recipeRequest) {
        ChatRequest chatRequest = toChatRequest(recipeRequest);

        ChatResponse chatResponse = restTemplate.postForObject(apiUrl, chatRequest, ChatResponse.class);

        // Check if response is valid
        if (chatResponse == null || chatResponse.getChoices() == null || chatResponse.getChoices().isEmpty()) {
            return null;
        }

        String jsonResponse = chatResponse.getChoices().get(0).getMessage().getContent().replaceAll("```json|```", "").trim();

        // Attempt to parse JSON response
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonResponse, RecipeResponse.class);
        } catch (JsonProcessingException e) {
            log.error("Error parsing recipe response JSON: {}", e.getMessage());
            return null;
        }
    }

    private ChatRequest toChatRequest(RecipeRequest recipeRequest) {
        StringBuilder prompt = new StringBuilder("Generate a recipe in JSON format with the following structure: ");

        prompt.append("{ 'title': string, 'description': string, 'mealType': string, 'dietType': string, ");
        prompt.append("'calories': integer, 'ingredients': [string], 'preparationGuide': string, 'finalTips': string }.");

        prompt.append(" Target approximately ").append(recipeRequest.getCalories()).append(" kcal");

        if (recipeRequest.getDietType() != null) {
            prompt.append(" for a ").append(recipeRequest.getDietType()).append(" diet");
        }

        if (recipeRequest.getMealType() != null) {
            prompt.append(" as a ").append(recipeRequest.getMealType()).append(" meal");
        }

        prompt.append(". Only use the following ingredients: ");

        String ingredients = String.join(", ", recipeRequest.getIngredients());
        prompt.append(ingredients);

        prompt.append(". Ensure the response is valid JSON with 'dietType' and 'mealType' fields matching the request.");

        return new ChatRequest(this.model, prompt.toString());
    }

}
