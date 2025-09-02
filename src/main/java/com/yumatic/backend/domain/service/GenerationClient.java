package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.model.Recipe;

public interface GenerationClient {

    Recipe generateRecipe(Recipe recipe, Language lang);

}
