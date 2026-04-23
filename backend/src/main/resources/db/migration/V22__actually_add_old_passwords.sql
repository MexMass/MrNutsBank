CREATE TABLE old_password (
id SERIAL PRIMARY KEY,
password VARCHAR(255) NOT NULL,
user_id INTEGER references users NOT NULL
);