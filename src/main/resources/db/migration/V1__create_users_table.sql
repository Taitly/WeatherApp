CREATE SCHEMA IF NOT EXISTS weather_app;
SET search_path TO weather_app;

CREATE TABLE IF NOT EXISTS users
(
    id       SERIAL PRIMARY KEY,
    login    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);
