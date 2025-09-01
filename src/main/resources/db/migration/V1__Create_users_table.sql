-- Tabla de usuarios
CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       email VARCHAR(255) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       full_name VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       INDEX idx_email (email),
                       INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar usuario admin por defecto (password: "admin123")
INSERT INTO users (email, password, full_name, role)
VALUES
    ('admin@lunita.com', '$2a$12$GhpkFDN0B6EQfKQBBacBDuYK236Sdfr.ZDHiQNpAhmHQ3cz71ta2C', 'Administrador Principal', 'ADMIN'),
    ('cliente@ejemplo.com', '$2a$12$GhpkFDN0B6EQfKQBBacBDuYK236Sdfr.ZDHiQNpAhmHQ3cz71ta2C', 'Cliente Ejemplo', 'CUSTOMER');

-- Insertar más usuarios de prueba
INSERT INTO users (email, password, full_name, role) VALUES
                                                         ('maria.garcia@email.com', '$2a$12$GhpkFDN0B6EQfKQBBacBDuYK236Sdfr.ZDHiQNpAhmHQ3cz71ta2C', 'María García', 'CUSTOMER'),
                                                         ('juan.lopez@email.com', '$2a$12$GhpkFDN0B6EQfKQBBacBDuYK236Sdfr.ZDHiQNpAhmHQ3cz71ta2C', 'Juan López', 'CUSTOMER'),
                                                         ('ana.martinez@email.com', '$2a$12$GhpkFDN0B6EQfKQBBacBDuYK236Sdfr.ZDHiQNpAhmHQ3cz71ta2C', 'Ana Martínez', 'CUSTOMER');