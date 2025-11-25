CREATE TABLE users (
id SERIAL PRIMARY KEY,
name VARCHAR(32) NOT NULL,
username VARCHAR(32) UNIQUE NOT NULL,
password VARCHAR(255) NOT NULL, -- 255 char length to accommodate space for the hashed password
email VARCHAR(32) UNIQUE NOT NULL,
bio VARCHAR(255)
);