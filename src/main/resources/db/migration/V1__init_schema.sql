CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL UNIQUE,
                            description VARCHAR(255)
);

CREATE TABLE courses (
                         id BIGSERIAL PRIMARY KEY,
                         category_id BIGINT NOT NULL,
                         course_code VARCHAR(30) NOT NULL UNIQUE,
                         title VARCHAR(150) NOT NULL,
                         credits INT NOT NULL CHECK (credits > 0),
                         description TEXT,
                         CONSTRAINT fk_course_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

INSERT INTO categories (name, description) VALUES
                                               ('Backend Engineering', 'Java, Spring Boot, REST APIs, Databases'),
                                               ('Web Development', 'HTML, CSS, Thymeleaf, Modern Web'),
                                               ('Mobile App Dev', 'Cross-platform mobile development')
    ON CONFLICT (name) DO NOTHING;