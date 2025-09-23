CREATE TABLE IF NOT EXISTS locations
(
    id        SERIAL PRIMARY KEY,
    name      VARCHAR(255)  NOT NULL,
    user_id   INTEGER       NOT NULL REFERENCES users (id),
    latitude  DECIMAL(9, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL
);
