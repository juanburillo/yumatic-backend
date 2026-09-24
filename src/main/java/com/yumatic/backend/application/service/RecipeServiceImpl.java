package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.exception.NoGenerationTokensLeftException;
import com.yumatic.backend.domain.exception.RecipeGenerationFailedException;
import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.exception.SavedRecipesLimitReachedException;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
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
    private final AuthenticatedUserProvider authUserProvider;

    // Constants.
    private static final int MAX_FREE_SAVED_RECIPES = 10;

    @Override
    public Recipe generate(Recipe recipe, Language lang) {
        if (userService.getAuthenticatedUser().isPro()) {
            return generationClient.generateRecipe(recipe, lang);
        }

        if (userService.hasGenerationTokens()) {
            try {
                Recipe generated = generationClient.generateRecipe(recipe, lang);
                if (generated == null) {
                    throw new RecipeGenerationFailedException();
                }
                return generated;
            } catch (RuntimeException exception) {
                userService.restoreGenerationToken();
                throw exception;
            }
        } else {
            throw new NoGenerationTokensLeftException();
        }
    }

    @Override
    public Recipe findById(UUID id) {
        UUID userId = authUserProvider.getAuthenticatedUser().getId();
        return recipeRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RecipeNotFoundException(id));
    }

    @Override
    public List<Recipe> findAll() {
        User user = authUserProvider.getAuthenticatedUser();
        UUID userId = user.getId();

        if (user.isPro()) {
            return recipeRepository.findByUserId(userId);
        }
        return recipeRepository.findByUserId(userId, MAX_FREE_SAVED_RECIPES);
    }

    @Override
    public Recipe save(Recipe recipe) {
        User user = authUserProvider.getAuthenticatedUser();
        if (!user.isPro() && recipeRepository.countByUserId(user.getId()) >= MAX_FREE_SAVED_RECIPES) {
            throw new SavedRecipesLimitReachedException();
        }
        recipe.setUser(user);
        return recipeRepository.save(recipe);
    }

    @Override
    public void deleteById(UUID id) {
        UUID userId = authUserProvider.getAuthenticatedUser().getId();
        recipeRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RecipeNotFoundException(id));
        recipeRepository.deleteById(id);
    }

    @Override
    public int count() {
        return recipeRepository.countByUserId(authUserProvider.getAuthenticatedUser().getId());
    }

}
