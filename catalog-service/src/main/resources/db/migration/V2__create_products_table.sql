CREATE TABLE products (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name         VARCHAR(120)  NOT NULL,
    description  VARCHAR(1000),
    price        NUMERIC(10,2) NOT NULL CHECK (price > 0),
    active       BOOLEAN       NOT NULL DEFAULT TRUE,
    category_id  BIGINT        NOT NULL REFERENCES categories (id),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_category_id ON products (category_id);