CREATE TABLE stock_movements (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id  BIGINT      NOT NULL,
    type        VARCHAR(20) NOT NULL CHECK (type IN ('ENTRY', 'RESERVATION', 'WRITE_OFF', 'RELEASE', 'RETURN')),
    quantity    INTEGER     NOT NULL CHECK (quantity > 0),
    order_id    BIGINT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_stock_movements_product_id ON stock_movements (product_id);