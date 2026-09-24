CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    name VARCHAR(32) NOT NULL,
    password VARCHAR(128) NOT NULL,
    generation_tokens SMALLINT NOT NULL DEFAULT 3,
    last_generation_date DATE,
    is_pro BOOLEAN NOT NULL DEFAULT FALSE,
    customer_id VARCHAR(255) UNIQUE,
    verification_token UUID,
    password_reset_token UUID,
    verification_token_expires_at TIMESTAMP WITH TIME ZONE,
    password_reset_token_expires_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE recipes (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    meal_type VARCHAR(32) NOT NULL,
    calories INTEGER NOT NULL,
    preparation_guide TEXT NOT NULL,
    final_tips VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE recipe_diet_types (
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    diet_type VARCHAR(32) NOT NULL,
    PRIMARY KEY (recipe_id, diet_type)
);

CREATE TABLE recipe_ingredients (
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    ingredient VARCHAR(255) NOT NULL,
    PRIMARY KEY (recipe_id, ingredient)
);

CREATE TABLE stripe_webhook_events (
    event_id VARCHAR(255) PRIMARY KEY,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL
);
