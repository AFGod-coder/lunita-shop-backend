-- Tabla de logs de auditoría
CREATE TABLE audit_logs (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            user_id BIGINT NULL,
                            action VARCHAR(100) NOT NULL,
                            entity_type VARCHAR(50) NOT NULL,
                            entity_id BIGINT NULL,
                            details TEXT,
                            ip_address VARCHAR(45),
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            INDEX idx_user_id (user_id),
                            INDEX idx_action (action),
                            INDEX idx_entity (entity_type, entity_id),
                            INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar logs de ejemplo
INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address) VALUES
                                                                                          (1, 'CUSTOMER_LOGIN', 'User', 1, 'Inicio de sesión exitoso', '192.168.1.100'),
                                                                                          (1, 'PRODUCT_CREATE', 'Product', 1, 'Producto creado: Camiseta Básica Negra', '192.168.1.100'),
                                                                                          (2, 'ORDER_CREATE', 'Order', 1, 'Orden creada con 2 items', '192.168.1.101');