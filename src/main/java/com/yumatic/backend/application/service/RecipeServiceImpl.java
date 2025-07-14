package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.domain.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository repository;

    @Override
    public Recipe findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecipeNotFoundException(id.toString()));
    }

    @Override
    public List<Recipe> findByUserId(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public Recipe save(Recipe recipe) {
        return repository.save(recipe);
    }

    @Override
    public Recipe deleteById(UUID id) {
        return repository.deleteById(id)
                .orElseThrow(() -> new RecipeNotFoundException(id.toString()));
    }

}
