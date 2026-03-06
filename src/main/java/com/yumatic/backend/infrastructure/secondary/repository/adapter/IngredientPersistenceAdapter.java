package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.infrastructure.mapper.IngredientMapper;
import com.yumatic.backend.infrastructure.secondary.repository.JpaIngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class IngredientPersistenceAdapter implements IngredientRepository {

    private final JpaIngredientRepository jpaRepository;

    @Override
    public List<Ingredient> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(IngredientMapper::toDomain)
                .toList();
    }

}
