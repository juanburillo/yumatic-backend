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

/**
 * REST controller for generating recipes using the OpenAI API.
 * This class provides an endpoint to create recipes based on user input.
 */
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

    // Logger for logging messages and errors.
    private static final Logger log = LoggerFactory.getLogger(RecipeController.class);

    /**
     * Generates a recipe based on the provided recipe request.
     *
     * @param recipeRequest The request containing ingredients, dietary preferences, and calorie target.
     * @return A RecipeResponse object containing the generated recipe, or null if an error occurs.
     */
    @PostMapping
    public RecipeResponse generateRecipe(@RequestBody RecipeRequest recipeRequest) {
        // Converts the RecipeRequest into a ChatRequest for OpenAI.
        ChatRequest chatRequest = toChatRequest(recipeRequest);

        // Sends the request to the OpenAI API and retrieves the response.
        ChatResponse chatResponse = restTemplate.postForObject(apiUrl, chatRequest, ChatResponse.class);

        // Check if response is valid.
        if (chatResponse == null || chatResponse.getChoices() == null || chatResponse.getChoices().isEmpty()) {
            return null; // Return null if the response is invalid.
        }

        // Extracts the JSON response content from the first choice.
        String jsonResponse = chatResponse.getChoices().get(0).getMessage().getContent().replaceAll("```json|```", "").trim();

        // Attempt to parse JSON response.
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // Parses the JSON response into a RecipeResponse object.
            return objectMapper.readValue(jsonResponse, RecipeResponse.class);
        } catch (JsonProcessingException e) {
            log.error("Error parsing recipe response JSON: {}", e.getMessage());
            return null; // Return null if JSON parsing fails.
        }
    }

    /**
     * Converts a RecipeRequest into a ChatRequest for the OpenAI API.
     *
     * @param recipeRequest The request containing the parameters for recipe generation.
     * @return A ChatRequest object ready to be sent to OpenAI.
     */
    private ChatRequest toChatRequest(RecipeRequest recipeRequest) {
        StringBuilder prompt = new StringBuilder("Generate a recipe in JSON format with the following structure: ");

        // Defines the expected JSON structure for the recipe.
        prompt.append("{ 'title': string, 'description': string, 'mealType': string, 'dietType': string, ");
        prompt.append("'calories': integer, 'ingredients': [string], 'preparationGuide': string, 'finalTips': string }.");

        // Targets a specific calorie count.
        prompt.append(" Target approximately ").append(recipeRequest.getCalories()).append(" kcal");

        // Appends dietary preferences if provided.
        if (recipeRequest.getDietType() != null) {
            prompt.append(" for a ").append(recipeRequest.getDietType()).append(" diet");
        }

        // Appends meal type if provided.
        if (recipeRequest.getMealType() != null) {
            prompt.append(" as a ").append(recipeRequest.getMealType()).append(" meal");
        }

        prompt.append(". Only use the following ingredients: ");

        // Joins the ingredients into a single string.
        String ingredients = String.join(", ", recipeRequest.getIngredients());
        prompt.append(ingredients);

        // Ensures the response is valid JSON.
        prompt.append(". Ensure the response is valid JSON with 'dietType' and 'mealType' fields matching the request.");

        // Constructs and returns the ChatRequest with the model and prompt.
        return new ChatRequest(this.model, prompt.toString());
    }

}
