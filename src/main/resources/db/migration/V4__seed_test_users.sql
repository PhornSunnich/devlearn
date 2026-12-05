-- Test user with ROLE_USER Password: User@1234
INSERT INTO users (email, password, role, enabled)
VALUES (
           'user@gmail.com',
           '$2a$10$re3ZPmA28x5fQQg05zKowOZcos068bIkiTHv0NHdCZY.k/3.NkHpe',
           'ROLE_USER',
           TRUE
       )
    ON CONFLICT (email) DO NOTHING;

-- Test user with ROLE_STUDENT Password: Student@1234
INSERT INTO users (email, password, role, enabled)
VALUES (
           'student@gmail.com',
           '$2a$10$j5cxfoMkiAgfY6s5hpYkRueI1Zkje/8XTCoJU9k.kIqX8TB5u8rX6',
           'ROLE_STUDENT',
           TRUE
       )
    ON CONFLICT (email) DO NOTHING;