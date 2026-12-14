package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.model.Recipe;

import java.util.UUID;

/**
 * Signs generated recipe content so a later save can prove it was not altered.
 */
public interface RecipeSigner {

    String sign(Recipe recipe, UUID userId);

    boolean verify(Recipe recipe, UUID userId, String signature);

}
