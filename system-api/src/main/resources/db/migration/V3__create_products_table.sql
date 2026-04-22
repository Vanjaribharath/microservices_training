-- Day 7 — Flyway Migration V3: products table with FK constraints

CREATE TABLE products (
    id          BIGSERIAL       PRIMARY KEY,
    name        VARCHAR(200)    NOT NULL,
    price       NUMERIC(12,2)   NOT NULL CHECK (price >= 0),
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    category_id BIGINT          NOT NULL REFERENCES categories(id),
    supplier_id BIGINT          REFERENCES suppliers(id),
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Day 7 — Indexes on FK columns and frequently queried fields
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_status   ON products(status);
CREATE INDEX idx_products_name     ON products(name);

COMMENT ON TABLE products IS 'Main products table — Day 7 migration';
