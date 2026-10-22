package com.yumatic.backend.infrastructure.security.config;

import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.primary.config.WebConfig;
import com.yumatic.backend.infrastructure.primary.controller.PublicRecipeController;
import com.yumatic.backend.infrastructure.primary.controller.RecipeController;
import com.yumatic.backend.infrastructure.security.filter.JwtFilter;
import com.yumatic.backend.infrastructure.security.service.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {RecipeController.class, PublicRecipeController.class}, properties = {
        "security.http-basic.enabled=false",
        "cors.allowed-origins=https://frontend.example",
        "jwt.secret=bXktdmVyeS1zZWNyZXQtdGVzdC1rZXktZm9yLWp3dC10b2tlbnMtMjU2LWJpdHMtbG9uZw=="
})
@Import({SecurityConfig.class, CorsConfig.class, JwtFilter.class, JwtService.class, WebConfig.class})
@DisplayName("SecurityConfig")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @DisplayName("Should return 401 for malformed JWT")
    void shouldReturnUnauthorizedForMalformedJwt() throws Exception {
        String malformedToken = "not-a-jwt";

        mockMvc.perform(get("/api/recipes")
                        .header("Authorization", "Bearer " + malformedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should keep HTTP Basic disabled by default")
    void shouldKeepHttpBasicDisabledByDefault() throws Exception {
        mockMvc.perform(get("/api/recipes").with(httpBasic("user", "password")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"));

        verifyNoInteractions(userDetailsService);
    }

    @Test
    @DisplayName("Should allow CORS only for the configured frontend origin")
    void shouldApplyConfiguredCorsOrigin() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "https://frontend.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://frontend.example"));

        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "https://attacker.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should serve shared recipes without authentication")
    void shouldServeSharedRecipesWithoutAuthentication() throws Exception {
        Recipe recipe = new Recipe();
        recipe.setShareId("abc123def4");
        when(recipeService.findShared("abc123def4")).thenReturn(recipe);

        mockMvc.perform(get("/api/public/recipes/abc123def4"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should keep sharing and non-GET public routes behind authentication")
    void shouldRequireAuthenticationForSharing() throws Exception {
        mockMvc.perform(post("/api/recipes/" + UUID.randomUUID() + "/share"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/public/recipes/abc123def4"))
                .andExpect(status().isUnauthorized());
    }
}
