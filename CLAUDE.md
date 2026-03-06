# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Important

NEVER read `application-dev.yml` or `.env.prod` — these files contain real secrets (API keys, passwords, JWT secrets).

## Commands

```bash
# Run the application (dev profile active by default)
mvn spring-boot:run

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=ClassName

# Build the JAR
mvn package

# Run production stack locally (requires .env.prod)
docker-compose --env-file .env.prod up -d
docker-compose down
docker-compose down -v  # also removes the DB volume
```

## Architecture

This project follows **Hexagonal Architecture** (Ports & Adapters), organized into three layers:

### `domain`
Pure business logic with no framework dependencies.
- `model/` — plain Java domain objects (`User`, `Recipe`, `Ingredient`)
- `service/` — service interfaces (ports) and cross-cutting service interfaces (`AuthenticatedUserProvider`, `GenerationClient`, `PasswordEncoderService`, `TokenGeneratorService`)
- `repository/` — repository interfaces (ports)
- `exception/` — domain exceptions
- `enums/` — `DietType`, `MealType`, `IngredientCategory`, `Language`

### `application`
Service implementations that orchestrate domain logic.
- `service/` — `*ServiceImpl` classes implementing `domain.service` interfaces using domain repositories and ports

### `infrastructure`
All framework and external system concerns, split into three sub-layers:

**`infrastructure.primary`** (inbound adapters)
- `controller/` — REST controllers; depend only on `domain.service` interfaces
- `dto/` — request/response DTOs
- `deserializer/` — custom Jackson deserializers for enums
- `exception/GlobalExceptionHandler` — maps domain exceptions to HTTP responses
- `validation/` — custom validation sequences

**`infrastructure.secondary`** (outbound adapters)
- `entity/` — JPA entities (`UserEntity`, `RecipeEntity`, `IngredientEntity`)
- `repository/` — Spring Data JPA interfaces (`Jpa*Repository`)
- `repository/adapter/` — implement `domain.repository` interfaces, mapping between JPA entities and domain models
- `openai/` — `OpenAiClient` implements `GenerationClient` using Spring WebFlux `WebClient`

**`infrastructure.security`**
- `config/` — `SecurityConfig`, `CorsConfig`, `EncoderConfig`
- `filter/JwtFilter` — JWT authentication filter
- `service/` — implements security-related domain service interfaces (`AuthenticationServiceImpl`, `JwtService`, `AuthenticatedUserProviderImpl`, etc.)
- `model/UserPrincipal` — Spring Security `UserDetails` wrapper

### Key patterns
- **Domain models are not JPA entities.** `infrastructure.mapper.*Mapper` classes handle conversion between domain models, JPA entities, and DTOs.
- **Repository adapters** in `infrastructure.secondary.repository.adapter` implement domain repository interfaces, translating between domain models and JPA entities.
- **Service interfaces** live in `domain.service`; implementations live in `application.service` (business logic) or `infrastructure.security.service` (security concerns).
- **CORS** is configured per-profile via `cors.allowed-origins` in each `application-{profile}.yml`.

## Configuration & Profiles

| Profile | File | Usage |
|---------|------|-------|
| `dev` (default) | `application-dev.yml` | Local development — gitignored, must be created manually |
| `prod` | `application-prod.yml` | Production — all values from env vars |

`application.yml` holds shared config (JPA, Flyway, OpenAI URL) and sets `spring.profiles.active: dev`. In Railway, override with `SPRING_PROFILES_ACTIVE=prod`.

## Database Migrations

Flyway migrations are in `src/main/resources/db/migration/` using the `V{n}__{description}.sql` naming convention. `baseline-on-migrate: true` is set globally.

## OpenAI Integration

`OpenAiClient` implements the `GenerationClient` domain port. It builds a prompt from the recipe request, calls the OpenAI chat completions API via `WebClient`, and parses the JSON response back into a domain `Recipe`. The model is configured per-profile via `openai.api.model`.