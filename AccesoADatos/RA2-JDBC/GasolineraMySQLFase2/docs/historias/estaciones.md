# Historias de usuario — Estaciones y surtidores

**Área de menú:** 1. Estaciones y surtidores (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio).

| Opción | Historia |
|---|---|
| 1.1 Listar estaciones | HU-01 |
| 1.2 Consultar ficha de estación | HU-02 |
| 1.3 Alta conjunta de estación | HU-03 |
| 1.4 Modificar datos de estación | HU-04 |
| 1.5 Modificar configuración de facturación | HU-05 |
| 1.6 Añadir surtidor | HU-06 |
| 1.7 Cambiar estado de surtidor | HU-07 |
| 1.8 Retirar surtidor | HU-08 |
| 1.9 Eliminar estación sin dependencias | HU-09 |

---

## HU-01 — Listar estaciones

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (código interno único y datos de cada estación).
- **Objetivo:** mostrar todas las estaciones registradas con sus datos básicos y número de surtidores.
- **Condiciones previas:** base de datos preparada; puede no haber estaciones.
- **Opción de menú:** 1. Estaciones y surtidores → 1.1 Listar estaciones.
- **Criterios de aceptación:**
  - Ordena por código de estación y muestra código, nombre, dirección, teléfono, fecha de apertura y número de surtidores.
  - Si no hay estaciones, informa «No hay estaciones registradas» sin lanzar SQL de error.
  - Solo lee datos; no modifica el catálogo.
- **Situaciones a rechazar:** error de conexión o de lectura: se informa de forma clara y no se muestra un listado parcial falso.
- **Dónde se garantiza:** solo lectura; la unicidad del código es `UNIQUE` en MySQL.
- **Clases y métodos previstos:** `EstacionServicio.listar()`, `EstacionDAO.listarResumen()`, `Consola.mostrarLista(...)`.
- **Commit previsto:** 5 (usa DAO del commit 4).

## HU-02 — Consultar ficha de estación

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (ficha de configuración y surtidores de la estación).
- **Objetivo:** consultar una estación concreta con su configuración de facturación y todos sus surtidores.
- **Condiciones previas:** debe existir al menos una estación o poder buscar por código/id.
- **Opción de menú:** 1. Estaciones y surtidores → 1.2 Consultar ficha de estación.
- **Criterios de aceptación:**
  - Muestra datos de la estación, su configuración (`codigo_configuracion`, `serie_ticket`, `siguiente_numero`, `texto_pie`) y sus surtidores (`codigo_equipo`, `numero_visible`, `combustible`, `estado`).
  - La configuración aparece exactamente una vez y los surtidores ordenados por número visible.
  - Reconstruye el agregado con un único objeto por fila mediante `MapaIdentidad`.
- **Situaciones a rechazar:** estación inexistente: mensaje claro; estación sin configuración o sin surtidores no debería existir por las reglas de alta y se reporta como incoherencia de datos.
- **Dónde se garantiza:** `id_estacion` único en configuración (1:1) y pertenencia de surtidores por FK; la lectura no duplica relaciones.
- **Clases y métodos previstos:** `EstacionServicio.consultarFicha(int idEstacion)`, `EstacionDAO.cargarAgregado(int)`, `EstacionMapeador`, `ConfiguracionFacturacion`, `Surtidor`, `MapaIdentidad`.
- **Commit previsto:** 5 (DAO y mapeo del commit 4).

## HU-03 — Alta conjunta de estación con configuración y primer surtidor

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (estación + ficha única + al menos un surtidor; alta incompleta no confirmada).
- **Objetivo:** registrar en una sola operación una estación, su configuración de facturación y su primer surtidor, de forma atómica.
- **Condiciones previas:** conexión disponible; estación, configuración y surtidor con datos completos.
- **Opción de menú:** 1. Estaciones y surtidores → 1.3 Alta conjunta de estación.
- **Criterios de aceptación:**
  - Pide datos de estación, datos de configuración (`codigo_configuracion`, `serie_ticket`, `siguiente_numero`, `texto_pie`) y primer surtidor (`codigo_equipo`, `numero_visible`, `combustible`, `estado`).
  - Inserta configuración y surtidor en la misma transacción que la estación y confirma solo si todo es válido.
  - `siguiente_numero` es positivo; `numero_visible` es positivo; estación, configuración y surtidor quedan enlazados a los ids generados.
  - Ante cualquier error no queda estación sin configuración, configuración sin estación ni estación sin surtidor.
- **Situaciones a rechazar:** código de estación, `codigo_configuracion`, `codigo_equipo` o `numero_visible` dentro de la misma estación duplicados; campos obligatorios vacíos; fecha nula; número de surtidor no positivo; estado de surtidor inválido. Todos revierten la transacción con mensaje comprensible.
- **Dónde se garantiza:** MySQL: `UNIQUE` e `id_estacion UNIQUE` en configuración, `UNIQUE(codigo_equipo)`, `UNIQUE(id_estacion, numero_visible)` y `CHECK` de valores; Java: transacción y alta conjunta (Q5). No se duplican los `CHECK` como validaciones de persistencia en el servicio.
- **Clases y métodos previstos:** `Estacion.validarParaAlta()`, `Estacion.configurar(ConfiguracionFacturacion)`, `Estacion.registrarSurtidor(Surtidor)`, `EstacionServicio.altaConjunta(...)`, `EstacionDAO.insertarAgregado(...)`.
- **Commit previsto:** 5 (DAO transaccional en commit 4).

## HU-04 — Modificar datos de estación

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (datos identificativos de la estación).
- **Objetivo:** actualizar nombre, dirección, teléfono, fecha de apertura o código de una estación existente.
- **Condiciones previas:** estación existente.
- **Opción de menú:** 1. Estaciones y surtidores → 1.4 Modificar datos de estación.
- **Criterios de aceptación:**
  - Muestra los datos actuales y permite cambiar los campos no vacíos; conserva el mismo `id_estacion`.
  - Valida campos obligatorios y actualiza solo la estación indicada.
- **Situaciones a rechazar:** estación inexistente; código nuevo duplicado (`UNIQUE(codigo)`); nombre, dirección, teléfono vacíos; fecha de apertura nula.
- **Dónde se garantiza:** MySQL para `UNIQUE` y `NOT NULL`; dominio `Estacion` para datos obligatorios.
- **Clases y métodos previstos:** `EstacionServicio.modificarDatos(...)`, `EstacionDAO.actualizarEstacion(Estacion)`, `EstacionMapeador`.
- **Commit previsto:** 5.

## HU-05 — Modificar configuración de facturación

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (código único, serie, siguiente número y texto al pie).
- **Objetivo:** actualizar la ficha de facturación de una estación sin crear fichas independientes ni compartirla con otra estación.
- **Condiciones previas:** estación existente con su configuración única.
- **Opción de menú:** 1. Estaciones y surtidores → 1.5 Modificar configuración de facturación.
- **Criterios de aceptación:**
  - Permite cambiar `codigo_configuracion` (único), `serie_ticket`, `siguiente_numero` y `texto_pie`.
  - Mantiene la misma relación 1:1 con la estación; no permite asociar la ficha a otra estación ni crear una segunda.
  - `siguiente_numero` debe ser positivo; serie y texto no pueden quedar vacíos.
- **Situaciones a rechazar:** estación o configuración inexistente; código de configuración duplicado; `siguiente_numero <= 0`; serie/texto vacíos; intento de asignar una ficha a una estación distinta.
- **Dónde se garantiza:** MySQL: `UNIQUE(codigo_configuracion)`, `UNIQUE(id_estacion)`, `CHECK(siguiente_numero > 0)`, `NOT NULL`; dominio: coherencia de la estación única.
- **Clases y métodos previstos:** `EstacionServicio.modificarConfiguracion(...)`, `EstacionDAO.actualizarConfiguracion(ConfiguracionFacturacion)`, `ConfiguracionFacturacion`.
- **Commit previsto:** 5. La asignación atómica de número de ticket queda pendiente de Q14 (HU-51).

## HU-06 — Añadir surtidor a una estación

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (código de equipo único, número visible por estación y destino obligatorio).
- **Objetivo:** registrar un surtidor nuevo perteneciente a una estación existente.
- **Condiciones previas:** estación existente.
- **Opción de menú:** 1. Estaciones y surtidores → 1.6 Añadir surtidor.
- **Criterios de aceptación:**
  - Solicita estación, código de equipo, número visible, combustible y estado.
  - El surtidor queda asociado a esa estación; el código es único en la empresa y el número visible único dentro de la estación.
  - El estado pertenece a `OPERATIVO`, `AVERIADO` o `FUERA_SERVICIO`.
- **Situaciones a rechazar:** estación inexistente; código de equipo duplicado en cualquier estación; número visible repetido en la misma estación (sí se admite el mismo número en otra estación); número ≤ 0; combustible vacío; estado inválido.
- **Dónde se garantiza:** MySQL: `UNIQUE(codigo_equipo)`, `UNIQUE(id_estacion, numero_visible)`, FK a estación y `CHECK` de número/estado; dominio `Surtidor` y `Estacion.registrarSurtidor`.
- **Clases y métodos previstos:** `EstacionServicio.anadirSurtidor(...)`, `Surtidor`, `Estacion.registrarSurtidor(Surtidor)`, `EstacionDAO.insertarSurtidor(Surtidor)`.
- **Commit previsto:** 5.

## HU-07 — Cambiar estado de un surtidor

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (estado de servicio sin perder pertenencia a la estación).
- **Objetivo:** actualizar el estado de servicio de un surtidor.
- **Condiciones previas:** surtidor existente.
- **Opción de menú:** 1. Estaciones y surtidores → 1.7 Cambiar estado de surtidor.
- **Criterios de aceptación:**
  - Permite pasar entre `OPERATIVO`, `AVERIADO` y `FUERA_SERVICIO`.
  - El surtidor sigue perteneciendo a la misma estación y conserva su número visible.
- **Situaciones a rechazar:** surtidor inexistente; estado nulo o fuera del enum.
- **Dónde se garantiza:** MySQL `CHECK(estado IN (...))` y FK; dominio `Surtidor.cambiarEstado`.
- **Clases y métodos previstos:** `EstacionServicio.cambiarEstadoSurtidor(int idSurtidor, EstadoSurtidor)`, `Surtidor.cambiarEstado`, `EstacionDAO.actualizarEstadoSurtidor`.
- **Commit previsto:** 5.

## HU-08 — Retirar surtidor (no puede ser el último)

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (no se permite retirar el último surtidor).
- **Objetivo:** retirar un surtidor de una estación conservando al menos otro.
- **Condiciones previas:** estación con surtidores; surtidor seleccionado pertenece a esa estación.
- **Opción de menú:** 1. Estaciones y surtidores → 1.8 Retirar surtidor.
- **Criterios de aceptación:**
  - Cuenta los surtidores de la estación con bloqueo dentro de la transacción; solo elimina si quedan al menos dos antes de retirar.
  - El surtidor desaparece de la estación y de la tabla; los demás se conservan.
- **Situaciones a rechazar:** surtidor inexistente o de otra estación; es el último surtidor de la estación → se rechaza sin borrar.
- **Dónde se garantiza:** Java: servicio transaccional con bloqueo de la estación/surtidores (regla multipaso Q5); dominio `Estacion.retirarSurtidor`; MySQL: FK. No se crea trigger de conteo.
- **Clases y métodos previstos:** `EstacionServicio.retirarSurtidor(int idSurtidor)`, `Estacion.retirarSurtidor`, `EstacionDAO.bloquearEstacion`, `EstacionDAO.contarSurtidores`, `EstacionDAO.eliminarSurtidor`.
- **Commit previsto:** 5.

## HU-09 — Eliminar estación sin dependencias

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) y política de borrado R2-3.
- **Objetivo:** eliminar físicamente una estación solo si no tiene dependencias externas.
- **Condiciones previas:** estación existente.
- **Opción de menú:** 1. Estaciones y surtidores → 1.9 Eliminar estación sin dependencias.
- **Criterios de aceptación:**
  - Rechaza la baja si la estación tiene empleados, ventas, incidencias u otras referencias externas.
  - Si no tiene dependencias externas, elimina en una transacción la estación junto con su configuración y sus surtidores (propios del agregado) y confirma.
  - No se añade baja lógica (R2-3).
- **Situaciones a rechazar:** estación inexistente; estación con empleados, ventas o incidencias; cualquier FK externa que la referencie; error de integridad que obligue a rollback.
- **Dónde se garantiza:** MySQL con FK `ON DELETE RESTRICT` como última barrera; Java comprueba dependencias y ejecuta el borrado del agregado en transacción para dar un mensaje claro.
- **Clases y métodos previstos:** `EstacionServicio.eliminarEstacion(int idEstacion)`, `EstacionDAO.contarDependenciasExternas`, `EstacionDAO.eliminarAgregado`.
- **Commit previsto:** 5.
