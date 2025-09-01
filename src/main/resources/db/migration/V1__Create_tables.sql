CREATE TABLE users (
    id BINARY(16),
    email VARCHAR(254) NOT NULL UNIQUE,
    name VARCHAR(32) NOT NULL,
    password VARCHAR(128) NOT NULL,
    generation_tokens TINYINT UNSIGNED NOT NULL DEFAULT 3,
    last_generation_date DATE NULL,
    PRIMARY KEY (id)
);

CREATE TABLE ingredients (
    id BIGINT AUTO_INCREMENT,
    name VARCHAR(32) NOT NULL UNIQUE,
    category VARCHAR(32) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE recipes (
    id BINARY(16),
    user_id BINARY(16) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    meal_type VARCHAR(32) NOT NULL,
    diet_type VARCHAR(32) NOT NULL,
    calories INTEGER NOT NULL,
    preparation_guide TEXT NOT NULL,
    final_tips VARCHAR(255),
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE recipe_ingredients (
    recipe_id BINARY(16) NOT NULL,
    ingredient_id BIGINT NOT NULL,
    PRIMARY KEY (recipe_id, ingredient_id),
    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(id) ON DELETE CASCADE
);