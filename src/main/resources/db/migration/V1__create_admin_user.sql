CREATE TABLE IF NOT EXISTS `usuario` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(100) NOT NULL,
    `role` VARCHAR(20) NOT NULL
);

INSERT INTO usuario (username, password, role)
VALUES (
    'admin',
    -- A senha é 'admin'. O hash abaixo foi gerado usando BCrypt.
    '{bcrypt}$2a$12$IDTGhGgnkqDLFGnmwqf5teE0fqMH4sQu6uH0j7L3lGjGV0j47QzJy',
    'ROLE_ADMIN'
);