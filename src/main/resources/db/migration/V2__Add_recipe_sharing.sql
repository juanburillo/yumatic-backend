-- Generation details, provenance and public sharing for recipes.
ALTER TABLE recipes
    ADD COLUMN language VARCHAR(16),
    ADD COLUMN servings INTEGER,
    ADD COLUMN prep_minutes INTEGER,
    ADD COLUMN cook_minutes INTEGER,
    ADD COLUMN verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN share_id VARCHAR(12) UNIQUE,
    ADD COLUMN shared_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN index_status VARCHAR(16) NOT NULL DEFAULT 'NONE',
    ADD COLUMN index_reviewed_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX recipes_index_status_idx ON recipes (index_status) WHERE share_id IS NOT NULL;
