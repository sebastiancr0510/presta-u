-- Datos opcionales: UNA SOLA VEZ, después de integrar autenticación y bitácora.
-- Funciona tanto con la base migrada como con la base de P1. No altera equipos existentes.
USE presta_u;
START TRANSACTION;
SET @solicitante = (SELECT id_usuario FROM usuario WHERE username='rebeca');
SET @categoria = (SELECT id_categoria FROM categoria WHERE nombre='Computación');
INSERT INTO equipo (id_categoria,codigo,nombre,descripcion,estado_operativo,activo) VALUES
(@categoria,'P2-ENTREGA','Equipo de prueba para entrega','Demostración del ciclo de préstamo.','En servicio',1),
(@categoria,'P2-REVISION','Equipo de prueba para revisión','Demostración de aprobación y rechazo.','En servicio',1),
(@categoria,'P2-ATRASO','Equipo de prueba con atraso','Demostración de devolución atrasada.','En servicio',1),
(@categoria,'P2-DEVUELTO','Equipo de prueba devuelto','Demostración de historial.','En servicio',1);
INSERT INTO solicitud (id_usuario,id_equipo,inicio,fin,motivo,estado,creada) VALUES (@solicitante,(SELECT id_equipo FROM equipo WHERE codigo='P2-REVISION'),DATE_ADD(NOW(),INTERVAL 2 DAY),DATE_ADD(NOW(),INTERVAL 3 DAY),'P2: revisar y aprobar','PENDIENTE',NOW());
INSERT INTO solicitud (id_usuario,id_equipo,inicio,fin,motivo,estado,creada) VALUES (@solicitante,(SELECT id_equipo FROM equipo WHERE codigo='P2-REVISION'),DATE_ADD(NOW(),INTERVAL 4 DAY),DATE_ADD(NOW(),INTERVAL 5 DAY),'P2: revisar y rechazar','PENDIENTE',NOW());
INSERT INTO solicitud (id_usuario,id_equipo,inicio,fin,motivo,estado,creada) VALUES (@solicitante,(SELECT id_equipo FROM equipo WHERE codigo='P2-ENTREGA'),DATE_ADD(NOW(),INTERVAL -1 DAY),DATE_ADD(NOW(),INTERVAL 2 DAY),'P2: entrega disponible hoy','APROBADA',NOW());
INSERT INTO solicitud (id_usuario,id_equipo,inicio,fin,motivo,estado,creada) VALUES (@solicitante,(SELECT id_equipo FROM equipo WHERE codigo='P2-ATRASO'),DATE_ADD(NOW(),INTERVAL -5 DAY),DATE_ADD(NOW(),INTERVAL -2 DAY),'P2: préstamo atrasado','APROBADA',NOW());
INSERT INTO prestamo (id_solicitud,entrega,vencimiento,devolucion) VALUES (LAST_INSERT_ID(),DATE_ADD(NOW(),INTERVAL -5 DAY),DATE_ADD(NOW(),INTERVAL -2 DAY),NULL);
INSERT INTO solicitud (id_usuario,id_equipo,inicio,fin,motivo,estado,creada) VALUES (@solicitante,(SELECT id_equipo FROM equipo WHERE codigo='P2-DEVUELTO'),DATE_ADD(NOW(),INTERVAL -8 DAY),DATE_ADD(NOW(),INTERVAL -6 DAY),'P2: préstamo devuelto','APROBADA',NOW());
INSERT INTO prestamo (id_solicitud,entrega,vencimiento,devolucion) VALUES (LAST_INSERT_ID(),DATE_ADD(NOW(),INTERVAL -8 DAY),DATE_ADD(NOW(),INTERVAL -6 DAY),DATE_SUB(NOW(),INTERVAL 6 DAY));
COMMIT;
