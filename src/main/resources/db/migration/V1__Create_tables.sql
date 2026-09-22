CREATE TABLE users (
    id UUID,
    email VARCHAR(254) NOT NULL UNIQUE,
    name VARCHAR(32) NOT NULL,
    password VARCHAR(128) NOT NULL,
    generation_tokens SMALLINT NOT NULL DEFAULT 3,
    last_generation_date DATE,
    is_pro BOOLEAN NOT NULL DEFAULT FALSE,
    customer_id VARCHAR(255) UNIQUE,
    verification_token UUID,
    password_reset_token UUID,
    PRIMARY KEY (id)
);

CREATE TABLE recipes (
    id UUID,
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    meal_type VARCHAR(32) NOT NULL,
    calories INTEGER NOT NULL,
    preparation_guide TEXT NOT NULL,
    final_tips VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE recipe_diet_types (
    recipe_id UUID NOT NULL,
    diet_type VARCHAR(32) NOT NULL,
    PRIMARY KEY (recipe_id, diet_type),
    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
);

CREATE TABLE recipe_ingredients (
    recipe_id UUID NOT NULL,
    ingredient VARCHAR(255) NOT NULL,
    PRIMARY KEY (recipe_id, ingredient),
    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
);