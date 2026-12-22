CREATE TABLE categories (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name         VARCHAR(80)  NOT NULL,
    description  VARCHAR(255)
);

CREATE UNIQUE INDEX uk_categories_name ON categories (LOWER(name));