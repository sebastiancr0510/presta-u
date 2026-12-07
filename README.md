# Presta U
Sistema web para gestionar préstamos de equipos universitarios: catálogo, solicitudes, entregas, devoluciones y seguimiento.

## Equipo
- Sebastián Campos Rojas: P2.
- Fiorella Maria Piña Solano: P1.
- Universidad Fidélitas. SC-403 Desarrollo de Aplicaciones Web y Patrones.
- Profesor: Allam Mauricio Fernández Rivera.

## Avance P2
Se integró la rama `feature/autenticacion-roles` de P1 conservando sus commits. Las nuevas pantallas usan sus fragmentos y su usuario autenticado. No utilizan el usuario demo del avance 2.

| Historia | Función | Ruta del encargado |
|---|---|---|
| HU-11 | Solicitudes recibidas; búsqueda por solicitante/equipo/motivo y filtro de estado | `/solicitudes/recibidas` |
| HU-12 | Aprobar o rechazar pendientes, validar reservas y registrar bitácora en una transacción | Detalle de solicitud recibida |
| HU-13 | Registrar entrega durante el periodo aprobado; generar un préstamo único y bitácora | Detalle de solicitud aprobada |
| HU-14 | Confirmar devolución; guardar fecha real, liberar ocupación y registrar bitácora | `/prestamos/gestion` |
| HU-17 | Consulta global de préstamos activos, atrasados y devueltos con búsqueda y filtro | `/prestamos/gestion` |
| HU-19 | Reporte de solicitudes creadas y préstamos entregados por periodo; bitácora por fecha, acción y texto | `/reportes`, `/reportes/bitacora` |

Los endpoints anteriores y sus acciones POST requieren el rol ENCARGADO en el servidor. SOLICITANTE conserva sus vistas personales. Los formularios POST mantienen la protección CSRF de Spring Security.

### Bitácora y transacciones
`GestionPrestamosService.revisar`, `entregar` y `devolver` utilizan `@Transactional`. Cada método guarda su operación y un registro de bitácora dentro de la misma transacción. Si falla cualquiera de las escrituras, no se confirma el conjunto. No se oculta la excepción dentro del servicio.

La bitácora guarda fecha/hora del servidor, encargado autenticado, acción, solicitud, préstamo cuando corresponde, estado anterior, estado nuevo y observación. Solo tiene pantalla de consulta; no hay formularios para editarla ni eliminarla. No se inventan registros para operaciones históricas o datos de prueba.

La bitácora es la octava entidad del modelo original. Al integrar la autenticación de P1, `usuario_rol` y `ruta` elevan el total a **10 tablas físicas**, decisión confirmada por el equipo: rol, usuario, usuario_rol, categoria, equipo, mantenimiento, ruta, solicitud, prestamo y bitacora.

### Disponibilidad de equipos
El estado operativo sigue indicando En servicio/Mantenimiento. La ocupación se obtiene del préstamo con devolución nula. Al entregar, el equipo deja de aparecer entre los solicitables. Al devolver, vuelve a estar disponible si está activo, su categoría está activa y se encuentra en servicio. Se conservan los controles de reservas aprobadas por intervalo. Devolver no reactiva un equipo inactivo ni quita un mantenimiento.

## Instalación y actualización
Requisitos: **JDK 21**, Maven 3.9+ y MySQL 8.0/8.4 (motor InnoDB). El proyecto Maven está en la carpeta interna `presta-u/`.

1. Obtener esta rama del repositorio. No reemplazar `application-local.properties` ni compartir su contraseña.
2. Elegir UNO de los siguientes casos de base de datos.

### A. Ya tiene la base del avance 2 (la utilizada por Sebastián)
Conservar sus solicitudes, categorías y préstamos. En MySQL Workbench ejecutar:
1. `database/03-bitacora.sql`.
2. `database/04-integracion-autenticacion.sql`, **una sola vez**. Agrega las columnas y tablas de P1 sin borrar los registros existentes. Mantiene sus IDs y copia los roles anteriores a usuario_rol. Las columnas antiguas se conservan por compatibilidad y la aplicación utiliza las nuevas. Las claves antiguas que decían `pendiente` no son contraseñas válidas: usar las cuentas de prueba indicadas abajo.
3. Opcional: `database/05-datos-avance-p2.sql`, **una sola vez**, para una demostración con fechas recientes. Agrega cuatro equipos de prueba, cinco solicitudes y dos préstamos; no borra registros existentes.

### B. Base nueva y vacía
1. `database/01-base.sql`.
2. `database/02-solicitudes.sql`.
3. Opcional, antes de migrar: `presta-u/src/main/resources/data-solicitudes.sql`, una sola vez, para los datos del avance 2.
4. Continuar con los pasos del caso A.

### C. Ya usa la base de autenticación de P1
Si ya existen `usuario.username`, `usuario.password`, `rol.rol`, `usuario_rol` y `ruta`, **NO ejecutar 04**.
1. Ejecutar `database/02-solicitudes.sql` y `database/03-bitacora.sql`.
2. Opcional: ejecutar una sola vez `database/05-datos-avance-p2.sql` con los usuarios y categoría de prueba de P1.

**No ejecutar `presta-u/src/main/resources/base.sql` sobre una base con información:** es el script original de P1 y contiene `DROP DATABASE`. Para la instalación nueva se usa el caso B. Si no reconoce su esquema, revisar `SHOW TABLES` y `DESCRIBE usuario` antes de migrar.

### Conexión y ejecución
Dentro de `presta-u/`, copiar `application-local.properties.example` como `application-local.properties` y configurar:
```properties
spring.datasource.username=SU_USUARIO_MYSQL
spring.datasource.password=SU_CLAVE_MYSQL
```
La conexión predeterminada es `jdbc:mysql://localhost:3306/presta_u`. También admite `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `SERVER_PORT`. El archivo local está excluido de Git. La propiedad antigua del usuario demo ya no se utiliza.

Ejecutar `mvn spring-boot:run`. En NetBeans abrir la carpeta que contiene `pom.xml`, seleccionar JDK 21 y ejecutar desde esa carpeta.

Abrir <http://localhost:8080/login>.

| Cuenta local de prueba de P1 | Clave | Rol |
|---|---|---|
| juan | 123 | ENCARGADO |
| rebeca | 456 | SOLICITANTE |

Estas claves son exclusivamente para la demostración local. Las cuentas registradas mediante la aplicación conservan las validaciones de P1.

## Demostración de P2
1. Entrar como juan. Abrir Solicitudes recibidas y buscar `P2:`. Filtrar PENDIENTE.
2. Aprobar `P2: revisar y aprobar`. Rechazar `P2: revisar y rechazar` indicando el motivo. Intentar rechazar sin motivo para ver la validación.
3. Abrir `P2: entrega disponible hoy`, que ya tiene una aprobación de prueba. Registrar entrega. Su periodo empieza ayer y termina dentro de dos días; permite mostrar el flujo sin esperar al retiro de una solicitud futura.
4. Abrir Gestión de préstamos. Filtrar Activo/Atrasado/Devuelto. Confirmar la devolución de la entrega reciente.
5. Abrir Reportes, seleccionar el periodo que incluye hoy y consultar la bitácora. Deben verse el encargado y las operaciones reales realizadas.
6. Entrar como rebeca: sus vistas muestran solo sus registros y las rutas de encargado están prohibidas.

Los datos opcionales tienen fechas relativas a su ejecución. No reutilizar el script para refrescarlas: generaría duplicados en los códigos de equipo. No modificar aprobaciones existentes solo para simular operaciones.

En MySQL se puede verificar sin alterar registros:
```sql
SELECT id_solicitud, estado, observacion FROM presta_u.solicitud ORDER BY id_solicitud DESC;
SELECT id_prestamo, id_solicitud, entrega, vencimiento, devolucion FROM presta_u.prestamo ORDER BY id_prestamo DESC;
SELECT id_bitacora, id_usuario, id_solicitud, accion, estado_anterior, estado_nuevo, detalle FROM presta_u.bitacora ORDER BY id_bitacora DESC;
```

## Reportes e investigación adicional
El periodo incluye ambos días completos: desde las 00:00 del día inicial hasta antes de las 00:00 del día posterior al final. Solicitudes se filtran por `creada` y préstamos por `entrega`. Los contadores muestran su **estado actual**, no su estado histórico al cierre del periodo. La bitácora se filtra por la fecha en que ocurrió cada operación.

Chart.js 4.4.8 muestra un gráfico de barras de préstamos por estado. Es la investigación adicional autorizada, no un tema presentado como visto en clase. La biblioteca se incluye localmente con su licencia MIT; no necesita CDN al ejecutar el gráfico. La tabla sigue siendo consultable si JavaScript está deshabilitado. Ver [investigación](docs/INVESTIGACION_CHARTJS.md).

## Estructura y materia utilizada
- `domain`: entidades JPA, ManyToOne, enum y resumen de reporte sin tabla adicional.
- `repository`: JpaRepository y consultas JPQL parametrizadas.
- `service`: validaciones, operaciones transaccionales, listas y contadores con ciclos/condicionales.
- `controller`: formularios MVC, Model, redirecciones y mensajes.
- `templates/gestion` y `templates/reportes`: Thymeleaf y Bootstrap con fragmentos de P1.
- `static/js/reportes.js`: única ampliación de investigación de P2; `vendor` contiene Chart.js y su licencia.
- `database`: scripts de base, bitácora, migración y demostración.

Se sigue la estructura de las semanas 3-6 (JPA, CRUD y relaciones), 8 (consultas y filtros), 9-10 (seguridad, usuarios y roles) y 12 (operaciones transaccionales por servicios). No se incorporaron REST, React, microservicios, procedimientos almacenados, bloqueos JPA ni una infraestructura nueva de CI.

## Estado general de historias
| HU | Estado de esta rama |
|---|---|
| 01 | Registro integrado de P1 |
| 02 | Login y cierre de sesión integrados de P1 |
| 03 | Catálogo de P1 |
| 04 | Búsqueda y filtro de catálogo de P1 |
| 05 | Detalle de equipo y enlace a solicitud |
| 06 | Nueva solicitud con usuario autenticado |
| 07 | Solicitudes propias y detalle con usuario autenticado |
| 08 | Cancelación de pendientes propias |
| 09 | Historial de préstamos propios |
| 10 | Perfil integrado de P1 |
| 11 | Solicitudes recibidas con filtro y búsqueda |
| 12 | Aprobación/rechazo y bitácora atómicos |
| 13 | Entrega, préstamo y bitácora atómicos |
| 14 | Devolución, liberación de ocupación y bitácora atómicos |
| 15 | Inventario/mantenimiento de P1; restricciones completas sobre reservas pendientes de revisión |
| 16 | Categorías restringidas a ENCARGADO |
| 17 | Consulta global de préstamos por estado |
| 18 | Administración de usuarios y asignación de roles integrados de P1 |
| 19 | Reportes por periodo, bitácora e investigación Chart.js |
| 20 | Idiomas/perfil/cambio de contraseña de P1; nuevas vistas P2 todavía en español |

## Límites y entrega
- Las validaciones evitan repetir una operación ya confirmada, y cada operación con su bitácora es atómica. No se implementa serialización de peticiones simultáneas sobre el mismo equipo; ese control no forma parte de los ejemplos utilizados. No se promete resolver aprobaciones concurrentes.
- Las nuevas pantallas de P2 se presentan en español; el menú conserva ES/EN de P1.
- La autenticación/perfil corresponden al trabajo integrado de P1.
- La revisión cruzada de código fue establecida como parte del flujo de trabajo del equipo. Sin embargo, no se registraron aprobaciones de revisión que permitan confirmar su realización en todos los pull requests. Por este motivo, no se contabilizan revisiones que no estén respaldadas por el historial del repositorio.

## Ramas y documentación
`main`: entrega; `develop`: integración; `feature/p2-operaciones-bitacora`: este avance para revisión. Ver [acuerdo de ramas](CONTRIBUTING.md), [backlog](BACKLOG.md) y [criterios y prueba manual](docs/AVANCE_P2.md).

## Prototipo
- [Prototipo navegable en Figma](https://www.figma.com/proto/V1pfsM94xh7CFtefzMbpg7/Prototipo-Final-Presta-U?node-id=2-3&p=f&t=oCkg5Wy5G1WKbrLY-0&scaling=min-zoom&content-scaling=fixed&page-id=0%3A1&starting-point-node-id=2%3A3).
- [Archivo de diseño en Figma](https://www.figma.com/design/V1pfsM94xh7CFtefzMbpg7/Prototipo-Final-Presta-U?node-id=0-1).
- [Exportación PDF de las 22 pantallas](Prototipo_Final_Presta_U.pdf): copia suministrada por el equipo el 4 de octubre de 2026, consultable sin acceso a Figma.
- [Guía de pantallas y revisión](PROTOTIPO.md): correspondencia con historias y aspectos por comprobar.

El diseño incluye pantallas del solicitante y del encargado. El PDF es una evidencia visual estática; la navegación interactiva se consulta en Figma y queda pendiente de verificación. Los mapas de navegación y datos están en el documento del avance.
