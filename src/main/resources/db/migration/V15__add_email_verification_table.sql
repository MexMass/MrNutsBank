CREATE TABLE email_verification (
id SERIAL PRIMARY KEY,
token VARCHAR(64) NOT NULL,
expiry_date TIMESTAMP NOT NULL,
user_id INTEGER references users NOT NULL
);