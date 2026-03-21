ALTER TABLE users ADD COLUMN (
    verification_token VARCHAR(36),
    password_reset_token VARCHAR(36)
);