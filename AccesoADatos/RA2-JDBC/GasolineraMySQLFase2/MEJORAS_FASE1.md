# Mejoras detectadas en Fase 1 — Gasolinera MySQL · Fase 2

Este documento registra **qué dejó mal o incompleto Fase 1** (datos, scripts SQL, dominio y documentación), con su ubicación, el tratamiento acordado y el estado de la comprobación. No incluye JDBC, menús ni servicios nuevos: eso es alcance de Fase 2.

**Estado general:** detecciones registradas antes de empezar el refactor (commit 2). Se marcarán como corregidas y verificadas al cerrar los commits 3 a 6. La copia `PracticaGasolineras` se conserva congelada como referencia.

## Resumen de estado

| ID | Área | Defecto o carencia | Tratamiento acordado | Commit | Estado |
|---|---|---|---|---|---|
| M-01 | Datos | Dos importes de devolución erróneos | Corregir 1,20 → 1,50 y 0,12 → 1,00 (R2-4) | 3 | Pendiente |
| M-02 | Datos | No hay empleado sin funciones | Añadir EMP-007 sin asignaciones (R2-4) | 3 | Pendiente |
| M-03 | Datos | Cuatro tablas principales con menos de 5 registros | Ampliar estaciones, proveedores, campañas y ventas (R2-4) | 3 | Pendiente |
| M-04 | Datos | Referencias de ticket incoherentes con serie/siguiente número | Alinear a `serie-número` y siguiente número libre (R2-8) | 3 | Pendiente |
| M-05 | Scripts | `04_comprobaciones.sql` no es idempotente e incompleto | Reescribir con mutaciones revertidas y cobertura completa | 3 | Pendiente |
| M-06 | Scripts | `CREATE DATABASE`/`USE gasolinera_fase1` dentro de los scripts | Quitar `USE`/creación; la BD se elige al conectar | 3 | Pendiente |
| M-07 | Scripts | Triggers con `DELIMITER`/`BEGIN...END` y autosupervisión duplicada | Triggers de una sentencia y `CHECK` de autosupervisión | 3 | Pendiente |
| M-08 | Dominio/SQL | Estado `ANULADA` muerto en enum y `CHECK` | Eliminar de `EstadoVenta` y del `CHECK` (R2-1) | 3 | Pendiente |
| M-09 | Dominio | `Venta` compara estaciones por referencia | Comparar por identidad lógica (id/`equals`) | 3 | Pendiente |
| M-10 | Dominio | `LineaVenta` no admite reconstrucción con precio/importe persistidos | Fábrica de reconstrucción (Q6) | 3 | Pendiente |
| M-11 | Dominio | `Devolucion` recalcula el reintegro y se autoañade a la línea | Fábrica de reconstrucción sin recalcular | 3 | Pendiente |
| M-12 | Dominio | `PagoTienda` se autoañade a la venta en el constructor | Fábrica de reconstrucción sin autoalta | 3 | Pendiente |
| M-13 | Dominio | Contador de tickets en RAM y sin formato `serie-número` | Formato en Java y reserva atómica pendiente de Q14 | 3/5 | Pendiente (Q14) |
| M-14 | Dominio | `Cliente` con NPE por null/unboxing y dos constructores incompatibles | Constructores/fábricas y métodos nulos seguros sin romper legado | 3 | Pendiente |
| M-15 | Dominio | `Pago` exige id > 0 y usa `double`/`LocalDate` | Constructor/fábrica con id opcional y mapeo a `pago` (Q18) | 3/4 | Pendiente |
| M-16 | Dominio | No se puede eliminar un acuerdo ni se aplica la regla del último | Operación de eliminación y validación en servicio | 3/5 | Pendiente |
| M-17 | Dominio | `Funcion` sin `codigo` y mapeo de `RESP_TIENDA` no resuelto | Añadir `codigo` y mapeo explícito código→enum (Q10) | 3 | Pendiente |
| M-18 | Scripts | Detalles de función sin obligatoriedad a nivel de asignación | Validar detalle obligatorio en servicio/BD según Q10 | 3/5 | Pendiente |
| M-19 | Documentación | `AccesoADatos/CONTEXT.md` citaba documentos inexistentes | Corregido el mapa en el commit 1 | 1 | Corregido |
| M-20 | Documentación | `README.md` y `CONTEXT.md` describen Fase 1 y cifras antiguas | Actualizar al cerrar Fase 2 | 6 | Pendiente |
| M-21 | Documentación | `STYLE.md` decía «paquete por defecto» y «no añadir paquetes» | Actualizado con la estructura de capas | 1 | Corregido |

## Detalle de detecciones

### Datos de ejemplo (`03_datos.sql`)

- **M-01 — Importes de devolución incorrectos (líneas 124-125).** `id_linea 5` (producto `CAF-001`, 1 × 1,50 = 1,50) tenía `1.20`; `id_linea 6` (`GRA-001`, 0,100 × 10,00 = 1,00) tenía `0.12`. Se corregirán a `1.50` y `1.00`. Comprobación: `04_comprobaciones.sql` recalcula/verifica la suma acumulada y el importe de cada devolución.
- **M-02 — Falta un empleado sin funciones.** Los seis empleados tienen al menos una asignación; el enunciado pide uno sin funciones. Se añadirá `EMP-007` sin filas en `asignacion_funcion`. Comprobación: consulta de empleados sin asignaciones devuelve al menos uno.
- **M-03 — Menos de cinco registros en tablas principales.** Había 3 estaciones, 4 proveedores, 4 campañas y 4 ventas (10 líneas). Se ampliará a 5 cada una (R2-4): dos estaciones nuevas con su configuración y surtidores, un proveedor con acuerdo, una campaña y una venta con líneas y pago. Las tablas catálogo o de asociación no se rellenan artificialmente. Comprobación: conteos de `04_comprobaciones.sql`.
- **M-04 — Tickets incoherentes con la numeración.** Las ventas usaban `TICKET-001`..`TICKET-004`, mientras las configuraciones tenían series `A/1001`, `N/2001`, `S/3001`. Se alinearán las referencias al formato automático `serie-número` y se actualizará `siguiente_numero` al primer hueco libre de cada estación (R2-8). La generación automática queda en el servicio de ventas y la reserva atómica en Q14.

### Scripts SQL (`01_esquema.sql` … `04_comprobaciones.sql`)

- **M-05 — `04_comprobaciones.sql` no idempotente e incompleto.** Ejecuta `UPDATE producto SET precio_venta = 11.00` y deja el catálogo modificado; al repetirlo los resultados cambian. Faltan comprobaciones de devoluciones acumuladas, reglas multipaso y resultados esperados explícitos. Se reescribirá para que sus mutaciones se reviertan o se hagan en transacción con `ROLLBACK`, y para cubrir las reglas comprobables desde SQL.
- **M-06 — `CREATE DATABASE`/`USE` dentro de los scripts.** `01_esquema.sql:2-5` crea y selecciona `gasolinera_fase1`; `02`, `03` y `04` repiten `USE`. Eso impide ejecutar el mismo script sobre `gasolinera_fase2_pruebas` desde JDBC (Q16). Se eliminarán y la base se elegirá en la conexión.
- **M-07 — Triggers con bloque y autosupervisión por trigger.** `02_triggers.sql:7-39` usa `DELIMITER //`, `BEGIN...END`, `IF` y tres triggers, incluidos dos de autosupervisión. El lector JDBC simple separa por `;`. Se sustituirán por:
  - `CHECK (id_supervisor IS NULL OR id_supervisor <> id_empleado)` en `empleado`.
  - Un único trigger de historial de precio con `INSERT ... SELECT ... WHERE NOT (OLD.precio_venta <=> NEW.precio_venta)`.
- **M-08 — Estado `ANULADA` sin regla.** Solo aparecía en `Venta.EstadoVenta` y en `chk_venta_estado`; ningún apartado del enunciado define anulación. Se elimina del enum y el `CHECK` queda con `ABIERTA` y `PAGADA` (R2-1).
- **M-18 — Detalle de función no obligatorio en el esquema.** `asignacion_funcion` no obliga a tener una fila en la tabla de detalle correspondiente. Se reforzará en el servicio (y se documentará la limitación si no se puede expresar como restricción simple); el detalle compatible sigue siendo obligatorio en Java.

### Dominio Java

- **M-09 — `Venta.java:25` compara estaciones por referencia.** `empleado.getEstacion() != estacion` falla al reconstruir instancias equivalentes de BD. Se compara por identidad lógica (`id`/`equals`), manteniendo la validación de empleado adscrito a la estación de la venta.
- **M-10 — `LineaVenta` depende del precio actual.** El constructor toma `producto.getPrecioVenta()` y no permite cargar precio aplicado e importe persistidos; al reconstruir un ticket antiguo se corrompería el importe. Se añadirá fábrica de reconstrucción con cantidad, precio aplicado, importe y orden persistidos (Q6).
- **M-11 — `Devolucion` recalcula y autoañade.** El constructor llama a `linea.calcularReintegro` y `linea.registrarDevolucion`; cargar una devolución histórica recalcularía con el estado actual. Se añadirá fábrica de reconstrucción que acepta el importe persistido y enlaza sin duplicar; el alta nueva sigue calculando y validando.
- **M-12 — `PagoTienda` se autoañade a la venta.** El constructor invoca `venta.agregarPago(this)` y falla al reconstruir una venta cerrada. Igual que M-11: fábrica de reconstrucción sin autoalta y enlace explícito desde el mapeador.
- **M-13 — Numeración de tickets en memoria.** `ConfiguracionFacturacion.obtenerSiguienteNumero()` solo incrementa un `long` en RAM y no construye la referencia. Se fija el formato `serie-número` (R2-8) y la reserva atómica en BD queda pendiente de Q14 (procedimiento recomendado o alternativa Java con bloqueo).
- **M-14 — `Cliente` con null/unboxing y constructores incompatibles.** `getId()` devuelve `int` desde un `Integer` potencialmente nulo; `compareTo` resta ids; `Gasolinera.matriculaExiste` y `buscarClientes` llaman a `toLowerCase`/`equalsIgnoreCase` sobre teléfono/matrícula nulos; el constructor legado exige teléfono y el nuevo exige código y contacto. Se añadirán fábricas de reconstrucción y métodos nulos seguros sin cambiar los constructores legados que leen CSV/JSON (Q6/Q3).
- **M-15 — `Pago` rígido para JDBC.** Exige `id > 0`, usa `double` y `LocalDate`, y no encaja directamente con `pago` (`tipo`, `fecha_hora`, claves opcionales). Se conserva el constructor legado y se añade constructor/fábrica con id opcional y mapeo a la tabla unificada (Q18).
- **M-16 — Regla del último acuerdo sin operación.** `AcuerdoSuministro` registra el acuerdo en proveedor y producto, pero no existe forma de eliminarlo ni de comprobar que no sea el último de ninguna de las dos partes. Se añadirá en servicio con transacción y bloqueo; `validarParaCatalogo()` no se invoca automáticamente en Fase 1.
- **M-17 — `Funcion` sin código.** La tabla `funcion` guarda `codigo` (`RESP_TIENDA`, etc.) pero `Funcion` solo guarda el enum y nombre. Se añade `codigo` y mapeo explícito al enum (Q10); necesario para reconstruir asignaciones y respetar el punto de extensión del ADR 0004.
- **M-18 — Detalle de función no obligatorio** (ver Scripts/Java): se exigirá detalle compatible en la asignación; los valores siguen siendo informativos (R2-5).

### Comprobado sin defecto en Fase 1

- La fila `(9, 100.00)` de `detalle_cajero` para la asignación 9 (EMP-006) **ya existe** en `03_datos.sql:40`; no necesita corrección.
- Los datos de ejemplo ya cubren clientes con y sin tarjeta, tarjetas sin asignar, personal con y sin supervisor, funciones simultáneas y recuperadas, productos de ambas modalidades, proveedores/productos con varios acuerdos, campaña sin inscritos, cliente sin campañas, incidencias sin asignar y con responsable múltiple, venta con varios pagos y devoluciones parciales sucesivas.
- La modalidad de producto ya es estructural en Java (subclases) y está protegida para productos vendidos por la FK compuesta `(id_producto, modalidad)`. Se mantiene así, sin trigger nuevo (R2-7).
- El ODT `AUDITORIA_IA.odt` se conserva intacto (Q20).

### Documentación

- **M-19 — Referencias falsas en `AccesoADatos/CONTEXT.md`.** Citaba `MODELO_RELACIONAL.md`, `REGLAS_NEGOCIO.md` y `JDBC_FUTURO.md`, que no existían. Corregido en el commit 1.
- **M-20 — README y CONTEXT desactualizados.** `README.md` afirma que no hay JDBC y mantiene cifras antiguas de datos (3 estaciones, 4 proveedores, 4 campañas, 4 ventas, 10 líneas); `CONTEXT.md` y `CAMBIOS.md` reflejan solo Fase 1. Se actualizarán al cerrar la entrega (commit 6).
- **M-21 — `STYLE.md` con reglas obsoletas de paquetes.** «Paquete por defecto» y «no añadir paquetes» contradecían el PDF. Corregido en el commit 1 con la estructura de capas.

## Criterio de cierre

Cada entrada solo pasará a **Corregido y verificado** cuando exista una comprobación ejecutada y reproducible (script SQL, prueba de integración o demo JDBC) que demuestre el resultado esperado. Las limitaciones que sigan pendientes por decisiones abiertas (por ejemplo Q14) se marcarán expresamente como tales.
