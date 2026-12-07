# Avance P2: criterios de aceptación y demostración

## Historias y criterios
| HU | Historia específica | Prioridad | Criterios de aceptación |
|---|---|---|---|
| 11 | Como encargado, quiero consultar las solicitudes recibidas y filtrar por estado y texto para localizar las que debo revisar. | Alta | Listado global ordenado por creación; filtro PENDIENTE/APROBADA/RECHAZADA/CANCELADA; búsqueda por nombre/usuario/equipo/código/motivo; filtros combinables y mensaje sin resultados. Solo ENCARGADO. |
| 12 | Como encargado, quiero aprobar o rechazar una solicitud pendiente y dejar constancia de mi decisión. | Alta | Solo PENDIENTE; rechazo exige motivo; máximo 300 caracteres; aprobación verifica equipo/categoría activos, periodo futuro, reserva aprobada superpuesta y préstamo sin devolver. Decisión y bitácora se confirman juntas o se revierten. No permite una segunda revisión del estado ya modificado. |
| 13 | Como encargado, quiero registrar la entrega de una solicitud aprobada para generar su préstamo. | Alta | Solo APROBADA; entrega durante el intervalo aprobado; equipo activo, categoría activa y en servicio; sin otro préstamo abierto; un préstamo por solicitud; hora real del servidor y vencimiento de la reserva; préstamo y bitácora en una transacción. |
| 14 | Como encargado, quiero confirmar la devolución física y liberar el equipo para nuevas solicitudes. | Alta | Modal de confirmación; solo préstamo sin devolver; fecha real del servidor no anterior a entrega; devolución y bitácora atómicas; equipo vuelve a solicitables si sigue operativo/activo. No permite una segunda devolución. |
| 17 | Como encargado, quiero consultar todos los préstamos por estado y buscar por solicitante o equipo. | Media | Activo = sin devolución y vencimiento no pasado; Atrasado = sin devolución y vencimiento pasado; Devuelto = devolución registrada. Filtro y búsqueda combinables. El solicitante no accede al listado global. |
| 19 | Como encargado, quiero consultar reportes por periodo y la bitácora para revisar la actividad del sistema. | Media | Periodo válido con ambos días incluidos; solicitudes por creación, préstamos por entrega; contadores y detalle coherentes; bitácora por fecha/acción/texto; encargado, fecha, solicitud, cambio y observación visibles; sin edición/borrado de bitácora por pantalla. |

## Prueba manual en una base local
Ejecutar las migraciones y, si se necesita, los datos opcionales según README. No ejecutar de nuevo scripts de datos ya utilizados.

| Paso | Acción | Resultado esperado |
|---|---|---|
| 1 | Entrar como rebeca e intentar `/reportes` y `/solicitudes/recibidas`. | Acceso denegado. |
| 2 | Entrar como juan. Buscar P2: y filtrar PENDIENTE. | Aparecen las solicitudes de revisión de prueba. |
| 3 | Rechazar sin observación. | Mensaje de validación; la solicitud permanece pendiente y no hay bitácora de rechazo. |
| 4 | Aprobar una pendiente futura y rechazar otra con motivo. | Estados y observaciones guardados; bitácora identifica a juan. |
| 5 | Abrir una aprobada con retiro futuro e intentar entrega anticipada. | Operación impedida; no genera préstamo. |
| 6 | Registrar la entrega de P2: entrega disponible hoy. | Se genera un préstamo activo; el equipo no aparece entre los solicitables. |
| 7 | Repetir el envío de entrega. | No genera otro préstamo. |
| 8 | Consultar Gestión de préstamos con cada estado y con búsqueda. | Resultados coherentes; los datos opcionales aportan Atrasado y Devuelto. |
| 9 | Confirmar devolución de un activo o atrasado. | Fecha real registrada, estado Devuelto y equipo libre de ese préstamo. |
| 10 | Repetir la devolución. | Se impide y no genera otro evento. |
| 11 | Consultar reporte incluyendo hoy y bitácora con filtro ENTREGAR_EQUIPO. | Totales coherentes y evento con encargado/solicitud/préstamo. |
| 12 | Usar un periodo invertido. | Mensaje de error sin generar reporte. |
| 13 | Comparar gráfico y tabla. | Mismas tres cantidades. |
| 14 | Revisar SELECT en MySQL. | Mismos estados y fechas que en las pantallas. |

## Explicación técnica breve
- Las clases nuevas mantienen Controller → Service → Repository → entidades JPA → MySQL.
- Las consultas utilizan JPQL parametrizado; los formularios conservan estado y texto de búsqueda.
- La transacción se coloca en cada operación pública del servicio. El guardado de la bitácora ocurre dentro de ese método, sin REQUIRES_NEW ni excepciones ocultas. Se exige guardar ambas escrituras.
- UsuarioService de P1 obtiene la identidad de Spring Security. No se recibe el encargado por un input oculto.
- Una devolución no borra el préstamo. La fecha de devolución finaliza su ocupación; el mantenimiento y la inactivación siguen respetándose.
- No se incorporaron bloqueos de concurrencia; dos peticiones simultáneas requieren un control adicional futuro. La atomicidad de una transacción no implica que varias peticiones queden serializadas.

## Relación con los PDF
Semanas 3-5: entidades, JpaRepository, servicios, validaciones y CRUD. Semana 6: relaciones entre tablas. Semana 8: consultas JPQL, parámetros, rangos y ordenamiento. Semanas 9-10: Spring Security, usuarios y roles integrados de P1. Semana 12: operaciones de negocio mediante servicios. Thymeleaf, fragmentos, formularios y Bootstrap siguen las semanas 2-5. Chart.js se explica por separado como investigación adicional.

Las pruebas automatizadas de verificación se ejecutan fuera del código entregado; no se agregan frameworks de prueba nuevos al proyecto del curso. Consultar README para instalar y grabar el flujo.

## Verificación realizada
- Compilación y empaquetado con JDK 21.
- Diez comprobaciones externas con H2: permisos y CSRF, filtros, validaciones, préstamo/devolución, repetición de acciones y rollback por fallo de bitácora en las tres operaciones.
- MySQL 8.4.7: ejecución de scripts desde la base original, migración conservando las ocho solicitudes previas y comprobación de las diez tablas físicas.
- Aplicación real con MySQL mediante HTTP: login de P1, pantallas, aprobación, rechazo, entrega, prevención de duplicado, devolución, reportes, recurso local Chart.js, acceso denegado al solicitante y rollback real por fallo de bitácora.
- Se normalizan las marcas nuevas a segundos para coincidir con DATETIME de MySQL y evitar que su redondeo bloquee una devolución inmediata.

Las pruebas externas no se incluyen como materia del curso ni agregan dependencias al pom entregado. La integración final debe revisarla el equipo en su entorno local.
