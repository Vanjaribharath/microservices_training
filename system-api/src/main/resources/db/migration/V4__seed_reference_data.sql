-- Day 7 — Flyway Migration V4: seed data for development
-- Provides categories and suppliers to test product CRUD from Day 8 onward

INSERT INTO categories (name, description) VALUES
    ('Electronics',     'Electronic devices and accessories'),
    ('Clothing',        'Apparel and fashion items'),
    ('Books',           'Educational and entertainment books'),
    ('Food & Beverages','Consumable food and drink products'),
    ('Hardware',        'Industrial and construction materials');

INSERT INTO suppliers (name, email, phone) VALUES
    ('TechSupply Co.',   'orders@techsupply.com',   '+91-9001234567'),
    ('Fashion Imports',  'contact@fashionimports.in','+91-9001234568'),
    ('BookWorld',        'supply@bookworld.in',      '+91-9001234569');
