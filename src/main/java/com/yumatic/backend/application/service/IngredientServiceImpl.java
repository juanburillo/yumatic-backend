package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.domain.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository repository;

    @Override
    public List<Ingredient> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return repository.findByCategory(category);
    }

    /**
     * @throws IngredientNotFoundException if no ingredient is found with the given name.
     */
    @Override
    public Ingredient findByName(String name) {
        return repository.findByName(name)
                .orElseThrow(() -> new IngredientNotFoundException(name));
    }

}
