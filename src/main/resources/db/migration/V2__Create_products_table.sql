-- Tabla de productos
CREATE TABLE products (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(255) NOT NULL,
                          category VARCHAR(100) NOT NULL,
                          description TEXT,
                          price DECIMAL(10, 2) NOT NULL,
                          stock INT NOT NULL DEFAULT 0,
                          active BOOLEAN DEFAULT true,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          INDEX idx_category (category),
                          INDEX idx_active (active),
                          INDEX idx_price (price),
                          FULLTEXT idx_search (name, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de imágenes de productos
CREATE TABLE product_images (
                                product_id BIGINT NOT NULL,
                                image_url VARCHAR(500) NOT NULL,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                PRIMARY KEY (product_id, image_url),
                                FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
                                INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar productos demo
INSERT INTO products (name, category, description, price, stock) VALUES
                                                                     ('Camiseta Básica Negra', 'Ropa', 'Camiseta de algodón 100% de alta calidad. Disponible en tallas S, M, L, XL. Material suave y transpirable.', 19.99, 100),
                                                                     ('Zapatos Deportivos Runner', 'Calzado', 'Zapatos para running con amortiguación de última generación. Ideales para corredores profesionales y aficionados.', 89.99, 50),
                                                                     ('Smartphone Ultra X', 'Electrónica', 'Último modelo con 128GB almacenamiento, cámara de 108MP, batería de 5000mAh y pantalla AMOLED de 6.7 pulgadas.', 599.99, 25),
                                                                     ('Auriculares Bluetooth', 'Electrónica', 'Auriculares inalámbricos con cancelación de ruido activa. Batería de 30 horas de duración y carga rápida.', 129.99, 75),
                                                                     ('Mochila Impermeable', 'Accesorios', 'Mochila resistente al agua con múltiples compartimentos. Capacidad de 25L, ideal para viajes y uso diario.', 49.99, 30),
                                                                     ('Laptop Gamer Pro', 'Electrónica', 'Laptop para gaming con procesador i7, 16GB RAM, RTX 3060 y SSD de 1TB. Pantalla de 144Hz.', 1299.99, 15),
                                                                     ('Reloj Inteligente', 'Electrónica', 'Smartwatch con monitor de ritmo cardíaco, GPS, resistencia al agua y batería de 7 días de duración.', 199.99, 40),
                                                                     ('Silla Ergonómica', 'Hogar', 'Silla de oficina ergonómica con soporte lumbar ajustable, reposabrazos y altura regulable.', 299.99, 20),
                                                                     ('Tablet Android', 'Electrónica', 'Tablet de 10 pulgadas con 64GB almacenamiento, 4GB RAM y cámara de 8MP. Perfecta para trabajo y entretenimiento.', 249.99, 35),
                                                                     ('Cámara DSLR', 'Electrónica', 'Cámara réflex digital con sensor de 24MP, grabación de video 4K y kit de lente 18-55mm.', 799.99, 12);

-- Insertar imágenes de productos
INSERT INTO product_images (product_id, image_url) VALUES
                                                       (1, 'https://example.com/images/tshirt1.jpg'),
                                                       (1, 'https://example.com/images/tshirt2.jpg'),
                                                       (2, 'https://example.com/images/shoes1.jpg'),
                                                       (2, 'https://example.com/images/shoes2.jpg'),
                                                       (3, 'https://example.com/images/phone1.jpg'),
                                                       (3, 'https://example.com/images/phone2.jpg'),
                                                       (4, 'https://example.com/images/headphones1.jpg'),
                                                       (4, 'https://example.com/images/headphones2.jpg'),
                                                       (5, 'https://example.com/images/backpack1.jpg'),
                                                       (5, 'https://example.com/images/backpack2.jpg'),
                                                       (6, 'https://example.com/images/laptop1.jpg'),
                                                       (7, 'https://example.com/images/smartwatch1.jpg'),
                                                       (8, 'https://example.com/images/chair1.jpg'),
                                                       (9, 'https://example.com/images/tablet1.jpg'),
                                                       (10, 'https://example.com/images/camera1.jpg');