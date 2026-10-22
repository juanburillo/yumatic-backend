package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.exception.NoGenerationTokensLeftException;
import com.yumatic.backend.domain.exception.RecipeGenerationFailedException;
import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.exception.RecipeNotShareableException;
import com.yumatic.backend.domain.exception.SavedRecipesLimitReachedException;
import com.yumatic.backend.domain.model.GeneratedRecipe;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.domain.service.GenerationClient;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.domain.service.RecipeSigner;
import com.yumatic.backend.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final GenerationClient generationClient;
    private final UserService userService;
    private final AuthenticatedUserProvider authUserProvider;
    private final RecipeSigner recipeSigner;

    // Constants.
    private static final int MAX_FREE_SAVED_RECIPES = 10;
    private static final String SHARE_ID_ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int SHARE_ID_LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public GeneratedRecipe generate(Recipe recipe, Language lang) {
        User user = userService.getAuthenticatedUser();
        if (user.isPro()) {
            return signed(requireGenerated(generationClient.generateRecipe(recipe, lang)), lang, user);
        }

        if (userService.hasGenerationTokens()) {
            try {
                return signed(requireGenerated(generationClient.generateRecipe(recipe, lang)), lang, user);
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
    public Recipe save(Recipe recipe, String signature) {
        User user = authUserProvider.getAuthenticatedUser();
        if (!user.isPro() && recipeRepository.countByUserId(user.getId()) >= MAX_FREE_SAVED_RECIPES) {
            throw new SavedRecipesLimitReachedException();
        }
        recipe.setUser(user);
        recipe.setVerified(recipeSigner.verify(recipe, user.getId(), signature));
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

    @Override
    public Recipe share(UUID id) {
        Recipe recipe = findById(id);
        if (!recipe.isShareable()) {
            throw new RecipeNotShareableException();
        }
        if (recipe.getShareId() != null) {
            return recipe;
        }

        recipe.setShareId(newShareId());
        recipe.setSharedAt(Instant.now());
        recipe.setIndexStatus(IndexStatus.PENDING);
        recipe.setIndexReviewedAt(null);
        return recipeRepository.save(recipe);
    }

    @Override
    public void unshare(UUID id) {
        Recipe recipe = findById(id);
        if (recipe.getShareId() == null) {
            return;
        }

        // A later share gets a new id, so old links stay dead.
        recipe.setShareId(null);
        recipe.setSharedAt(null);
        recipe.setIndexStatus(IndexStatus.NONE);
        recipe.setIndexReviewedAt(null);
        recipeRepository.save(recipe);
    }

    @Override
    public Recipe findShared(String shareId) {
        return recipeRepository.findByShareId(shareId)
                .orElseThrow(() -> new RecipeNotFoundException(shareId));
    }

    @Override
    public List<Recipe> findIndexable() {
        return recipeRepository.findIndexable();
    }

    private Recipe requireGenerated(Recipe generated) {
        if (generated == null) {
            throw new RecipeGenerationFailedException();
        }
        return generated;
    }

    private GeneratedRecipe signed(Recipe generated, Language lang, User user) {
        generated.setLanguage(lang);
        return new GeneratedRecipe(generated, recipeSigner.sign(generated, user.getId()));
    }

    private String newShareId() {
        String shareId;
        do {
            StringBuilder builder = new StringBuilder(SHARE_ID_LENGTH);
            for (int i = 0; i < SHARE_ID_LENGTH; i++) {
                builder.append(SHARE_ID_ALPHABET.charAt(RANDOM.nextInt(SHARE_ID_ALPHABET.length())));
            }
            shareId = builder.toString();
        } while (recipeRepository.existsByShareId(shareId));
        return shareId;
    }

}
