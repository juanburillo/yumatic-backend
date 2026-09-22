ALTER TABLE users
ADD COLUMN verification_token UUID;

ALTER TABLE users
ADD COLUMN password_reset_token UUID;
