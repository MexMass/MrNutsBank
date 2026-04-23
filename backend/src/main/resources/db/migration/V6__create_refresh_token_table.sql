CREATE TABLE refresh_token (
id SERIAL PRIMARY KEY,
token VARCHAR(64) NOT NULL,
expiryDate TIMESTAMP NOT NULL,
user_id INTEGER references users NOT NULL
);