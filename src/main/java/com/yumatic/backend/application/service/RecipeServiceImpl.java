package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.domain.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository repository;

    private final AuthenticatedUserProvider authUserProvider;

    @Override
    public Recipe findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new RecipeNotFoundException(id));
    }

    @Override
    public List<Recipe> findByUserId(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public Recipe save(Recipe recipe) {
        recipe.setUser(authUserProvider.getAuthenticatedUser());
        return repository.save(recipe);
    }

    @Override
    public void deleteById(UUID id) {
        repository.findById(id).orElseThrow(() -> new RecipeNotFoundException(id));
        repository.deleteById(id);
    }

}
