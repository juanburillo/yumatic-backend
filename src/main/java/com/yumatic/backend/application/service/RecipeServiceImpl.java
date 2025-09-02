package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.exception.NoGenerationTokensLeftException;
import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.domain.service.GenerationClient;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;

    private final GenerationClient generationClient;

    private final UserService userService;

    private final IngredientRepository  ingredientRepository;

    private final AuthenticatedUserProvider authUserProvider;

    @Override
    public Recipe generate(Recipe recipe, Language lang) {
        if (userService.hasGenerationTokens()) {
            return generationClient.generateRecipe(recipe, lang);
        } else {
            throw new NoGenerationTokensLeftException();
        }
    }

    @Override
    public Recipe findById(UUID id) {
        return recipeRepository.findById(id).orElseThrow(() -> new RecipeNotFoundException(id));
    }

    @Override
    public List<Recipe> findByUserId(UUID userId) {
        return recipeRepository.findByUserId(userId);
    }

    @Override
    public Recipe save(Recipe recipe) {
        recipe.setUser(authUserProvider.getAuthenticatedUser());

        List<Ingredient> ingredients = recipe.getIngredients().stream()
                .map(ingredient -> ingredientRepository.findByName(ingredient.getName())
                        .orElseThrow(() -> new IngredientNotFoundException(ingredient.getName()))).toList();

        recipe.setIngredients(ingredients);

        return recipeRepository.save(recipe);
    }

    @Override
    public void deleteById(UUID id) {
        recipeRepository.findById(id).orElseThrow(() -> new RecipeNotFoundException(id));
        recipeRepository.deleteById(id);
    }

}
