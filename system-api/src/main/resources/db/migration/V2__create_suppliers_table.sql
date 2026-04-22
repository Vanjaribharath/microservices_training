-- Day 7 — Flyway Migration V2: suppliers table

CREATE TABLE suppliers (
    id         BIGSERIAL       PRIMARY KEY,
    name       VARCHAR(200)    NOT NULL,
    email      VARCHAR(255),
    phone      VARCHAR(20),
    created_at TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_suppliers_name ON suppliers(name);

COMMENT ON TABLE suppliers IS 'Product suppliers — Day 7 migration';
