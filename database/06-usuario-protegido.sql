-- =========================================================
-- PRESTA U: migración para usuario protegido (admin)
-- Ejecutar SOLO sobre una base ya creada con la versión anterior de 01-base.sql.
-- En una base nueva, 01-base.sql ya incluye esta columna y este usuario.
-- =========================================================
USE presta_u;

ALTER TABLE usuario ADD COLUMN protegido BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO usuario (username, password, nombre, apellidos, identificacion, correo, telefono, idioma, activo, protegido)
VALUES ('admin',
        '$2a$10$J.zxBipEithagTfti7vdq.JEm.7xjSLMELd9JXqMptPS8P/HqQHke',
        'Administrador', 'Presta U', '100000000', 'admin@prestau.test', '8888-0000', 'es', 1, 1);

INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u JOIN rol r ON r.rol = 'ENCARGADO' WHERE u.username = 'admin';
