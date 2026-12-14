package com.yumatic.backend.infrastructure.secondary.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "cors.allowed-origins=http://localhost:3000",
        "spring.mail.host=localhost",
        "spring.mail.port=2525",
        "ai.api.key=test",
        "ai.api.model=test-model",
        "stripe.secret-key=sk_test_placeholder",
        "stripe.price-id-monthly=price_monthly",
        "stripe.price-id-yearly=price_yearly",
        "stripe.webhook-secret=whsec_placeholder",
        "stripe.success-url=http://localhost:3000/generator?success=true",
        "stripe.cancel-url=http://localhost:3000/pricing",
        "stripe.portal-return-url=http://localhost:3000/account",
        "app.front-url=http://localhost:3000",
        "app.mail.from=test@example.com",
        "recipe.signing-secret=test-recipe-signing-secret-at-least-32-chars",
        "jwt.secret=bXktdmVyeS1zZWNyZXQtdGVzdC1rZXktZm9yLWp3dC10b2tlbnMtMjU2LWJpdHMtbG9uZw=="
})
@Testcontainers(disabledWithoutDocker = true)
class CleanDatabaseMigrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16.10-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldMigrateAndValidateAnEmptyProductionDatabase() {
        Integer appliedMigrations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success", Integer.class);
        Integer seedUsers = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = 'hello@yumatic.app'", Integer.class);
        Integer expirationColumns = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM information_schema.columns
                WHERE table_name = 'users'
                  AND column_name IN ('verification_token_expires_at', 'password_reset_token_expires_at')
                """, Integer.class);

        Integer sharingColumns = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM information_schema.columns
                WHERE table_name = 'recipes'
                  AND column_name IN ('language', 'servings', 'prep_minutes', 'cook_minutes', 'verified',
                                      'share_id', 'shared_at', 'index_status', 'index_reviewed_at')
                """, Integer.class);

        assertThat(appliedMigrations).isEqualTo(2);
        assertThat(sharingColumns).isEqualTo(9);
        assertThat(seedUsers).isZero();
        assertThat(expirationColumns).isEqualTo(2);
    }
}
