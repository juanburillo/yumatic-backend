package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.service.IngredientService;
import com.yumatic.backend.infrastructure.mapper.IngredientMapper;
import com.yumatic.backend.infrastructure.primary.dto.GetIngredientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public List<GetIngredientResponse> findIngredients() {
        return ingredientService.findAll()
                .stream()
                .map(IngredientMapper::toDto)
                .toList();
    }

}
