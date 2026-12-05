-- Migración UNA SOLA VEZ desde la base del avance 2 (01-base.sql).
-- Omítala si ya utilizó base.sql de P1: allí estas columnas y tablas ya existen.
-- No borra usuarios, solicitudes, préstamos ni categorías.
USE presta_u;
ALTER TABLE rol ADD COLUMN rol VARCHAR(25) NULL;
UPDATE rol SET rol = UPPER(nombre);
ALTER TABLE rol MODIFY COLUMN rol VARCHAR(25) NOT NULL, MODIFY COLUMN nombre VARCHAR(30) NULL;
CREATE UNIQUE INDEX uk_rol_codigo ON rol (rol);
ALTER TABLE usuario
    ADD COLUMN username VARCHAR(30) NULL,
    ADD COLUMN password VARCHAR(512) NULL,
    ADD COLUMN apellidos VARCHAR(30) NULL,
    ADD COLUMN ruta_imagen VARCHAR(1024) NULL,
    MODIFY COLUMN id_rol INT NULL,
    MODIFY COLUMN clave_hash VARCHAR(512) NULL;
UPDATE usuario SET username = CONCAT('usuario', id_usuario), password = clave_hash, apellidos = 'Sin registrar';
ALTER TABLE usuario MODIFY COLUMN username VARCHAR(30) NOT NULL,
    MODIFY COLUMN password VARCHAR(512) NOT NULL;
CREATE UNIQUE INDEX uk_usuario_username ON usuario (username);
CREATE TABLE usuario_rol (
    id_usuario INT NOT NULL,
    id_rol INT NOT NULL,
    PRIMARY KEY (id_usuario, id_rol),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE=InnoDB;
INSERT INTO usuario_rol (id_usuario, id_rol) SELECT id_usuario, id_rol FROM usuario WHERE id_rol IS NOT NULL;
CREATE TABLE ruta (
    id_ruta INT AUTO_INCREMENT PRIMARY KEY,
    ruta VARCHAR(255) NOT NULL,
    requiere_rol BOOLEAN NOT NULL DEFAULT TRUE,
    id_rol INT NULL,
    FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE=InnoDB;
INSERT INTO ruta (ruta, requiere_rol, id_rol) VALUES
('/login', FALSE, NULL), ('/registro/**', FALSE, NULL), ('/acceso_denegado', FALSE, NULL),
('/error', FALSE, NULL), ('/css/**', FALSE, NULL), ('/js/**', FALSE, NULL),
('/webjars/**', FALSE, NULL), ('/fav/**', FALSE, NULL), ('/favicon.ico', FALSE, NULL),
('/inventario/**', TRUE, (SELECT id_rol FROM rol WHERE rol='ENCARGADO')),
('/categorias/**', TRUE, (SELECT id_rol FROM rol WHERE rol='ENCARGADO')),
('/usuarios/**', TRUE, (SELECT id_rol FROM rol WHERE rol='ENCARGADO'));
-- Usuarios nuevos de demostración de P1; las cuentas anteriores se conservan.
-- juan / 123 (ENCARGADO); rebeca / 456 (SOLICITANTE). Solo para pruebas locales.
INSERT INTO usuario (username,password,nombre,apellidos,identificacion,correo,telefono,idioma,activo) VALUES
('juan','$2a$10$UgFwzvohntuJs.fuhs4BRO6FiwJCz0rVAutia7Zv3uE7/jeYE6.Ym',
 'Juan','Castro Mora','200000001','juan.encargado@prestau.test','8888-0001','es',1),
('rebeca','$2a$10$zzt27ER7q3hLUTD.ZY1zwuhAEraNcuz5WYxtlt5g.uy12uolj33ay',
 'Rebeca','Contreras Mora','200000002','rebeca.solicitante@prestau.test','8888-0002','es',1);
INSERT INTO usuario_rol (id_usuario,id_rol)
SELECT u.id_usuario,r.id_rol FROM usuario u JOIN rol r ON r.rol='ENCARGADO' WHERE u.username='juan';
INSERT INTO usuario_rol (id_usuario,id_rol)
SELECT u.id_usuario,r.id_rol FROM usuario u JOIN rol r ON r.rol='SOLICITANTE' WHERE u.username='rebeca';
-- Las columnas antiguas id_rol/clave_hash/nombre de rol se conservan por compatibilidad.
-- Spring Security utiliza usuario_rol, password y rol.rol desde esta migración.
