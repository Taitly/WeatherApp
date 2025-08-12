CREATE TABLE IF NOT EXISTS sessions
(
    id         UUID PRIMARY KEY,
    user_id    INTEGER   NOT NULL REFERENCES users (id),
    expires_at TIMESTAMP NOT NULL
);
