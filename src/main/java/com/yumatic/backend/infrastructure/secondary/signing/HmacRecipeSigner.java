package com.yumatic.backend.infrastructure.secondary.signing;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.service.RecipeSigner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

/**
 * HMAC-SHA256 over the generated content, its language and the user, so saved recipes can be trusted for sharing.
 */
@Component
public class HmacRecipeSigner implements RecipeSigner {

    private static final String ALGORITHM = "HmacSHA256";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SecretKeySpec key;

    public HmacRecipeSigner(@Value("${recipe.signing-secret}") String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("recipe.signing-secret must be at least 32 characters long.");
        }
        this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }

    @Override
    public String sign(Recipe recipe, UUID userId) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hmac(canonical(recipe, userId)));
    }

    @Override
    public boolean verify(Recipe recipe, UUID userId, String signature) {
        if (signature == null || recipe.getLanguage() == null) {
            return false;
        }
        byte[] expected = sign(recipe, userId).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.US_ASCII));
    }

    /**
     * Fixed-order JSON array of every field the user sees, so any edit changes the signature.
     */
    private byte[] canonical(Recipe recipe, UUID userId) {
        try {
            return objectMapper.writeValueAsBytes(Arrays.asList(
                    userId,
                    recipe.getLanguage(),
                    recipe.getTitle(),
                    recipe.getDescription(),
                    recipe.getMealType(),
                    recipe.getDietTypes(),
                    recipe.getCalories(),
                    recipe.getIngredients(),
                    recipe.getPreparationGuide(),
                    recipe.getFinalTips(),
                    recipe.getServings(),
                    recipe.getPrepMinutes(),
                    recipe.getCookMinutes()
            ));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize recipe for signing.", e);
        }
    }

    private byte[] hmac(byte[] data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return mac.doFinal(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not sign recipe.", e);
        }
    }

}
