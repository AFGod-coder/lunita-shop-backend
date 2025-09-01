-- Tabla de órdenes/pedidos
CREATE TABLE orders (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        user_id BIGINT NOT NULL,
                        status VARCHAR(20) DEFAULT 'CREATED',
                        total DECIMAL(10, 2) NOT NULL DEFAULT 0,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                        INDEX idx_user_id (user_id),
                        INDEX idx_status (status),
                        INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de items de órdenes
CREATE TABLE order_items (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             order_id BIGINT NOT NULL,
                             product_id BIGINT NOT NULL,
                             quantity INT NOT NULL,
                             unit_price DECIMAL(10, 2) NOT NULL,
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                             FOREIGN KEY (product_id) REFERENCES products(id),
                             INDEX idx_order_id (order_id),
                             INDEX idx_product_id (product_id),
                             CONSTRAINT chk_quantity_positive CHECK (quantity > 0),
                             CONSTRAINT chk_unit_price_positive CHECK (unit_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar órdenes de ejemplo
INSERT INTO orders (user_id, status, total) VALUES
                                                (2, 'PAID', 109.98),  -- Cliente 1: Camiseta + Auriculares
                                                (3, 'CREATED', 599.99), -- Cliente 2: Smartphone
                                                (4, 'PAID', 169.98),   -- Cliente 3: Zapatos + Mochila
                                                (5, 'DELIVERED', 1299.99); -- Cliente 4: Laptop

-- Insertar items de órdenes
INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
-- Orden 1: Cliente 1
(1, 1, 2, 19.99),   -- 2 Camisetas
(1, 4, 1, 129.99),  -- 1 Auriculares

-- Orden 2: Cliente 2  
(2, 3, 1, 599.99),  -- 1 Smartphone

-- Orden 3: Cliente 3
(3, 2, 1, 89.99),   -- 1 Zapatos
(3, 5, 1, 49.99),   -- 1 Mochila

-- Orden 4: Cliente 4
(4, 6, 1, 1299.99); -- 1 Laptop