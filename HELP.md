ALTER TABLE products
ADD FULLTEXT INDEX idx_products_fulltext (title, description);