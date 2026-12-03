CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL,
                       enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- BCrypt hash for: Admin@1234
INSERT INTO users (email, password, role, enabled)
VALUES (
           'sunnichphorn@gmail.com',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           'ROLE_ADMIN',
           TRUE
       )
    ON CONFLICT (email) DO NOTHING;