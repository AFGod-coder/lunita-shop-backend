-- Actualizar roles existentes a USER o ADMIN
UPDATE users SET role = 'USER' WHERE role IS NULL OR role NOT IN ('USER', 'ADMIN');
UPDATE users SET role = 'ADMIN' WHERE email LIKE '%admin%' OR role = 'ADMIN';

-- Verificar los cambios
SELECT id, email, role FROM users;

-- Agregar constraint para asegurar valores válidos
ALTER TABLE users
    MODIFY COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER';

ALTER TABLE users
    ADD CONSTRAINT chk_user_role
        CHECK (role IN ('USER', 'ADMIN'));