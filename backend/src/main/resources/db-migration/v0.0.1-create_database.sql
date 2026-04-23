/******************************************************
*	This script creates the database named mrnutsbank_database
*******************************************************/

--terminate any connections to the database which could interfere with deletion
  SELECT pg_terminate_backend(pg_stat_activity.pid)
    FROM pg_stat_activity
    WHERE pg_stat_activity.datname = 'mrnutsbank_database'
      AND pid <> pg_backend_pid();

--delete database
DROP DATABASE IF EXISTS mrnutsbank_database;

--create database
CREATE DATABASE mrnutsbank_database;

--connect to database
\c mrnutsbank_database

--grant all privileges to database user
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;


--Table:user_table
CREATE TABLE users (
id SERIAL NOT NULL,
name VARCHAR(32),
username VARCHAR(32),
password VARCHAR(255), -- 255 char length to accommodate space for the hashed password
email VARCHAR(32),
bio VARCHAR(32),
PRIMARY KEY (id)
);