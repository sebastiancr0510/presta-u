DROP DATABASE IF EXISTS presta_u;
CREATE DATABASE presta_u
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

DROP USER IF EXISTS 'usuario_presta'@'localhost';
CREATE USER 'usuario_presta'@'localhost' IDENTIFIED BY 'la_Clave';
GRANT SELECT, INSERT, UPDATE, DELETE ON presta_u.* TO 'usuario_presta'@'localhost';
FLUSH PRIVILEGES;

USE presta_u;

-- TABLAS DE USUARIOS Y ROLES
CREATE TABLE rol (
  id_rol INT NOT NULL AUTO_INCREMENT,
  rol VARCHAR(25) NOT NULL UNIQUE,
  PRIMARY KEY (id_rol)
) ENGINE = InnoDB;

CREATE TABLE usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  username VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(512) NOT NULL,
  nombre VARCHAR(60) NOT NULL,
  apellidos VARCHAR(30),
  identificacion VARCHAR(20) NOT NULL UNIQUE,
  correo VARCHAR(75) UNIQUE,
  telefono VARCHAR(25),
  ruta_imagen VARCHAR(1024),
  idioma VARCHAR(5) NOT NULL,
  activo BOOLEAN NOT NULL,
  PRIMARY KEY (id_usuario)
) ENGINE = InnoDB;

CREATE TABLE usuario_rol (
  id_usuario INT NOT NULL,
  id_rol INT NOT NULL,
  PRIMARY KEY (id_usuario, id_rol),
  FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
  FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE = InnoDB;


-- TABLAS DE INVENTARIO
CREATE TABLE categoria (
  id_categoria INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(50) NOT NULL UNIQUE,
  activa BOOLEAN NOT NULL,
  PRIMARY KEY (id_categoria)
) ENGINE = InnoDB;

CREATE TABLE equipo (
  id_equipo INT NOT NULL AUTO_INCREMENT,
  id_categoria INT NOT NULL,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  nombre VARCHAR(80) NOT NULL,
  descripcion VARCHAR(300),
  estado_operativo VARCHAR(20) NOT NULL,
  ruta_imagen VARCHAR(1024),
  activo BOOLEAN NOT NULL,
  PRIMARY KEY (id_equipo),
  FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
) ENGINE = InnoDB;

CREATE TABLE mantenimiento (
  id_mantenimiento INT NOT NULL AUTO_INCREMENT,
  id_equipo INT NOT NULL,
  motivo VARCHAR(150) NOT NULL,
  fecha_inicio DATETIME NOT NULL,
  fecha_fin DATETIME,
  observacion VARCHAR(300),
  PRIMARY KEY (id_mantenimiento),
  FOREIGN KEY (id_equipo) REFERENCES equipo(id_equipo)
) ENGINE = InnoDB;


-- TABLA DE RUTAS (seguridad por rol)
CREATE TABLE ruta (
  id_ruta INT NOT NULL AUTO_INCREMENT,
  ruta VARCHAR(255) NOT NULL,
  requiere_rol BOOLEAN NOT NULL DEFAULT TRUE,
  id_rol INT NULL,
  PRIMARY KEY (id_ruta),
  FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE = InnoDB;


-- DATOS: ROLES
INSERT INTO rol (rol) VALUES ('SOLICITANTE'), ('ENCARGADO');


-- DATOS: CATEGORÍAS Y EQUIPOS
INSERT INTO categoria (nombre, activa) VALUES
    ('Computación', 1),
    ('Calculadoras', 1),
    ('Audio y video', 1),
    ('Redes', 1),
    ('Proyectores', 0);

INSERT INTO equipo (id_categoria, codigo, nombre, descripcion, estado_operativo, ruta_imagen, activo) VALUES
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Computación'),
     'LAP-014', 'Laptop', 'Laptop de 14 pulgadas con 16 GB de RAM.', 'En servicio',
     'https://m.media-amazon.com/images/I/7156U9adB3L._AC_SL1500_.jpg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Computación'),
     'LAP-015', 'Laptop HP Pavilion', 'Laptop de 15 pulgadas con 8 GB de RAM.', 'En servicio',
     'https://m.media-amazon.com/images/I/81TNfcvPbWL._AC_SL1500_.jpg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Computación'),
     'TAB-002', 'Tablet', 'Tablet de 10 pulgadas para lectura y apuntes.', 'En servicio',
     'https://m.media-amazon.com/images/I/61ssqs-SY3L._AC_SL1500_.jpg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Computación'),
     'TAB-009', 'Tablet Samsung Galaxy Tab', 'Tablet de 10 pulgadas.', 'En servicio',
     'https://image-us.samsung.com/SamsungUS/home/mobile/tablets/all-tablets/092923/s9-fe/gray/1.jpg', 0),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Calculadoras'),
     'CAL-007', 'Calculadora científica', 'Calculadora con funciones trigonométricas y logarítmicas.', 'En servicio',
     'https://m.media-amazon.com/images/I/71myDtrYVkL.jpg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Calculadoras'),
     'CAL-008', 'Calculadora gráfica', 'Calculadora con pantalla para graficar funciones.', 'En servicio',
     'https://m.media-amazon.com/images/I/719v5Oq2KTL._AC_.jpg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Audio y video'),
     'CAM-003', 'Cámara Canon EOS', 'Cámara réflex para fotografía y video.', 'En servicio',
     'https://i5.walmartimages.com/asr/6f91b7b7-d8d2-460f-80f5-65f5817d3db5.c2a7b583df36bda857383bf631ad17e9.jpeg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Audio y video'),
     'MIC-004', 'Micrófono Shure SM58', 'Micrófono dinámico para voz.', 'Mantenimiento',
     'https://d1aeri3ty3izns.cloudfront.net/media/47/479589/1200/preview.jpg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Redes'),
     'SWI-005', 'Switch TP-Link 8 puertos', 'Switch de red gigabit de 8 puertos.', 'En servicio',
     'https://mexx-img-2019.s3.amazonaws.com/37625_2.jpeg', 1),
    ((SELECT id_categoria FROM categoria WHERE nombre = 'Proyectores'),
     'PRO-006', 'Proyector Epson PowerLite', 'Proyector para salones.', 'En servicio',
     'https://cuscoinformatico.com/storage-proxy/PowerLite%20FH52+.jpg', 0);


-- DATOS: MANTENIMIENTO DE PRUEBA
INSERT INTO mantenimiento (id_equipo, motivo, fecha_inicio, observacion)
VALUES ((SELECT id_equipo FROM equipo WHERE codigo = 'MIC-004'),
        'Cable de audio dañado', NOW(), 'Pendiente de revisión.');


-- DATOS: RUTAS (seguridad por rol)
INSERT INTO ruta (ruta, requiere_rol, id_rol) VALUES
  ('/login', FALSE, NULL),
  ('/registro/**', FALSE, NULL),
  ('/acceso_denegado', FALSE, NULL),
  ('/error', FALSE, NULL),
  ('/css/**', FALSE, NULL),
  ('/js/**', FALSE, NULL),
  ('/webjars/**', FALSE, NULL),
  ('/favicon.ico', FALSE, NULL),
  ('/inventario/**', TRUE, (SELECT id_rol FROM rol WHERE rol = 'ENCARGADO')),
  ('/categorias/**', TRUE, (SELECT id_rol FROM rol WHERE rol = 'ENCARGADO')),
  ('/usuarios/**', TRUE, (SELECT id_rol FROM rol WHERE rol = 'ENCARGADO')),
  ('/reportes/**', TRUE, (SELECT id_rol FROM rol WHERE rol = 'ENCARGADO')),
  ('/solicitudes/recibidas', TRUE, (SELECT id_rol FROM rol WHERE rol = 'ENCARGADO')),
  ('/prestamos/gestion', TRUE, (SELECT id_rol FROM rol WHERE rol = 'ENCARGADO'));


-- DATOS: USUARIOS DE PRUEBA
-- juan    / 123  -> ENCARGADO
-- rebeca  / 456  -> SOLICITANTE
INSERT INTO usuario (username, password, nombre, apellidos, identificacion, correo, telefono, idioma, activo) VALUES
  ('juan',
   '$2a$10$UgFwzvohntuJs.fuhs4BRO6FiwJCz0rVAutia7Zv3uE7/jeYE6.Ym',
   'Juan', 'Castro Mora', '200000001', 'juan.encargado@prestau.test', '8888-0001', 'es', 1),
  ('rebeca',
   '$2a$10$zzt27ER7q3hLUTD.ZY1zwuhAEraNcuz5WYxtlt5g.uy12uolj33ay',
   'Rebeca', 'Contreras Mora', '200000002', 'rebeca.solicitante@prestau.test', '8888-0002', 'es', 1);

INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u JOIN rol r ON r.rol = 'ENCARGADO' WHERE u.username = 'juan';

INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u JOIN rol r ON r.rol = 'SOLICITANTE' WHERE u.username = 'rebeca';