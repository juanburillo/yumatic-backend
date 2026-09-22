ALTER TABLE users
ADD COLUMN verification_token_expires_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE users
ADD COLUMN password_reset_token_expires_at TIMESTAMP WITH TIME ZONE;
