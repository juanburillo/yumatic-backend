package com.yumatic.backend.application.service;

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

}
