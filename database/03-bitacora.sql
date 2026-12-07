-- Ejecutar después de 02-solicitudes.sql. No elimina ni modifica datos existentes.
-- Octava entidad del modelo original; décima tabla con usuario_rol y ruta de P1.
USE presta_u;
CREATE TABLE IF NOT EXISTS bitacora (
    id_bitacora INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_solicitud INT NOT NULL,
    id_prestamo INT NULL,
    fecha DATETIME NOT NULL,
    accion VARCHAR(30) NOT NULL,
    estado_anterior VARCHAR(20) NOT NULL,
    estado_nuevo VARCHAR(20) NOT NULL,
    detalle VARCHAR(300) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_solicitud) REFERENCES solicitud(id_solicitud),
    FOREIGN KEY (id_prestamo) REFERENCES prestamo(id_prestamo),
    INDEX idx_bitacora_fecha (fecha)
) ENGINE=InnoDB;
