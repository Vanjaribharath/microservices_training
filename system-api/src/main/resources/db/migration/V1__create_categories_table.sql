-- Day 7 — Flyway Migration V1: categories table
-- Infrastructure as Code: schema is version-controlled

CREATE TABLE categories (
    id          BIGSERIAL       PRIMARY KEY,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    description VARCHAR(500),
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_categories_name ON categories(name);

COMMENT ON TABLE  categories         IS 'Product categories — Day 7 migration';
COMMENT ON COLUMN categories.name    IS 'Unique category name';
