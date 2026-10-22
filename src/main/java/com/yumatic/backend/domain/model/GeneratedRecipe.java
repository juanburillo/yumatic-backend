package com.yumatic.backend.domain.model;

/**
 * A freshly generated recipe plus the signature that proves its content came from the generator.
 */
public record GeneratedRecipe(Recipe recipe, String signature) {}
