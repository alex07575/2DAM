# Historias de usuario — Incidencias

**Área de menú:** 8. Incidencias (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo).

| Opción | Historia |
|---|---|
| 8.1 Listar incidencias | HU-63 |
| 8.2 Consultar incidencia | HU-64 |
| 8.3 Alta de incidencia | HU-65 |
| 8.4 Modificar descripción de incidencia | HU-66 |
| 8.5 Cambiar estado de incidencia | HU-67 |
| 8.6 Asignar, cambiar o retirar responsable | HU-68 |
| 8.7 Eliminar incidencia | HU-69 |

> Reglas comunes: una incidencia pertenece a una estación y puede no tener responsable; el responsable actual es un empleado, no debe confundirse con el supervisor ni con las funciones del empleado. Solo se conserva el responsable actual, sin historial de asignaciones. Estados válidos: `ABIERTA`, `EN_CURSO`, `RESUELTA` y `CERRADA`.

---

## HU-63 — Listar incidencias

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) (referencia única, descripción, fecha y hora de apertura, estado y responsable actual).
- **Objetivo:** mostrar las incidencias registradas, con filtros opcionales por estación, estado y responsable.
- **Condiciones previas:** base preparada; puede no haber incidencias.
- **Opción de menú:** 8. Incidencias → 8.1 Listar incidencias.
- **Criterios de aceptación:**
  - Lista por fecha de apertura (más recientes primero) o referencia, mostrando id, referencia, estación, descripción resumida, fecha/hora de apertura, estado y responsable o «Sin asignar».
  - Permite filtrar opcionalmente por estación, estado y responsable; los filtros vacíos no restringen; el resultado vacío muestra un mensaje informativo.
  - Usa `PreparedStatement` con parámetros para los filtros.
- **Situaciones a rechazar:** filtro de estado no válido; error de lectura o de conexión con mensaje claro.
- **Dónde se garantiza:** solo lectura; `CHECK` de estado, `UNIQUE(referencia)` y FKs de estación/responsable en MySQL.
- **Clases y métodos previstos:** `IncidenciaServicio.listarIncidencias(FiltroIncidencia)`, `IncidenciaDAO.listar(FiltroIncidencia)`, `FiltroIncidencia`, `IncidenciaMapeador`.
- **Commit previsto:** 5.

## HU-64 — Consultar incidencia

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) (datos completos de una incidencia y responsable actual).
- **Objetivo:** consultar una incidencia concreta por id o referencia con todos sus datos.
- **Condiciones previas:** incidencia existente.
- **Opción de menú:** 8. Incidencias → 8.2 Consultar incidencia.
- **Criterios de aceptación:**
  - Busca por id o referencia y muestra id, referencia, estación, descripción completa, fecha/hora de apertura, estado y responsable actual (o «Sin asignar»).
  - Reconstruye la estación y el empleado responsable mediante el mapeo y el mapa de identidad cuando corresponda.
- **Situaciones a rechazar:** incidencia inexistente; error de lectura o datos de referencia incoherentes.
- **Dónde se garantiza:** solo lectura; FKs de estación y responsable.
- **Clases y métodos previstos:** `IncidenciaServicio.consultarIncidencia(int idIncidencia)` y `consultarIncidencia(String referencia)`, `IncidenciaDAO.buscarPorId` / `buscarPorReferencia`, `IncidenciaMapeador`, `EstacionDAO`, `EmpleadoDAO`.
- **Commit previsto:** 5.

## HU-65 — Alta de incidencia

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) (referencia única, estación, descripción, fecha/hora de apertura, estado; puede no conocerse responsable).
- **Objetivo:** registrar una incidencia nueva en una estación, sin responsable obligatorio.
- **Condiciones previas:** estación existente; si se informa responsable, empleado existente.
- **Opción de menú:** 8. Incidencias → 8.3 Alta de incidencia.
- **Criterios de aceptación:**
  - Solicita referencia única, estación, descripción, fecha/hora de apertura (por defecto actual) y estado inicial válido (por defecto `ABIERTA`); permite dejar el responsable sin asignar o indicar uno existente.
  - Inserta la incidencia con `id_responsable` `NULL` cuando no se asigna y devuelve el id generado.
  - La incidencia no requiere relación con supervisor ni con funciones del empleado.
- **Situaciones a rechazar:** referencia duplicada o vacía; estación inexistente; descripción vacía; fecha/hora nula; estado fuera del enum; responsable inexistente.
- **Dónde se garantiza:** MySQL: `UNIQUE(referencia)`, `CHECK` de estado, `NOT NULL` y FKs de estación y responsable; dominio `Incidencia` para campos obligatorios y estado.
- **Clases y métodos previstos:** `IncidenciaServicio.altaIncidencia(...)`, `Incidencia`, `IncidenciaDAO.insertar`, `IncidenciaMapeador`.
- **Commit previsto:** 5.

## HU-66 — Modificar descripción de incidencia

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) (descripción de la incidencia).
- **Objetivo:** actualizar la descripción de una incidencia existente sin cambiar su referencia, estación, fecha de apertura, estado ni responsable.
- **Condiciones previas:** incidencia existente.
- **Opción de menú:** 8. Incidencias → 8.4 Modificar descripción de incidencia.
- **Criterios de aceptación:**
  - Muestra la descripción actual, solicita la nueva y actualiza solo `descripcion`.
  - Conserva la misma fila e id y no altera los demás campos.
- **Situaciones a rechazar:** incidencia inexistente; descripción vacía; error de escritura.
- **Dónde se garantiza:** MySQL `NOT NULL` y tipo de columna; dominio `Incidencia.cambiarDescripcion` (previsto) y DAO que actualiza solo la descripción.
- **Clases y métodos previstos:** `IncidenciaServicio.modificarDescripcion(int idIncidencia, String descripcion)`, `Incidencia.cambiarDescripcion`, `IncidenciaDAO.actualizarDescripcion`.
- **Commit previsto:** 5.

## HU-67 — Cambiar estado de incidencia

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) (estado de la incidencia).
- **Objetivo:** cambiar el estado de una incidencia a cualquiera de los valores válidos del enum.
- **Condiciones previas:** incidencia existente.
- **Opción de menú:** 8. Incidencias → 8.5 Cambiar estado de incidencia.
- **Criterios de aceptación:**
  - Muestra el estado actual y permite elegir `ABIERTA`, `EN_CURSO`, `RESUELTA` o `CERRADA`; actualiza solo `estado` y conserva los demás datos.
  - El enunciado no define un flujo cerrado de transiciones: no se inventan transiciones prohibidas distintas de pertenecer al enum.
- **Situaciones a rechazar:** incidencia inexistente; estado nulo o fuera del enum; error de escritura.
- **Dónde se garantiza:** MySQL `chk_incidencia_estado` (`CHECK` de valores) y dominio `Incidencia.cambiarEstado`; el servicio/DAO no duplica la lista de estados como regla de persistencia.
- **Clases y métodos previstos:** `IncidenciaServicio.cambiarEstado(int idIncidencia, Incidencia.EstadoIncidencia estado)`, `Incidencia.cambiarEstado`, `IncidenciaDAO.actualizarEstado`.
- **Commit previsto:** 5.

## HU-68 — Asignar, cambiar o retirar responsable de incidencia

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) (incidencia sin asignar o con un único empleado responsable; la asignación puede cambiar; solo se conserva el responsable actual).
- **Objetivo:** asignar un empleado como responsable de una incidencia, cambiarlo por otro o retirarlo dejándola sin responsable.
- **Condiciones previas:** incidencia existente; empleado destino existente cuando no se retira.
- **Opción de menú:** 8. Incidencias → 8.6 Asignar, cambiar o retirar responsable.
- **Criterios de aceptación:**
  - Muestra el responsable actual y permite indicar un empleado existente o dejar vacío para retirarlo.
  - Actualiza únicamente `id_responsable`; si se retira, queda `NULL`; no guarda historial de responsables anteriores.
  - El responsable puede ser cualquier empleado existente, sin que el enunciado exija que sea de la misma estación ni que tenga una función concreta; no se confunde con el supervisor.
- **Situaciones a rechazar:** incidencia inexistente; empleado indicado inexistente; error de escritura.
- **Dónde se garantiza:** MySQL FK `fk_incidencia_responsable` y nulabilidad de la columna; servicio/DAO comprueba la existencia para dar un mensaje claro y actualiza la columna.
- **Clases y métodos previstos:** `IncidenciaServicio.asignarResponsable(int idIncidencia, Integer idEmpleado)`, `Incidencia.asignarResponsable`, `IncidenciaDAO.actualizarResponsable`, `EmpleadoDAO.buscarPorId`.
- **Commit previsto:** 5.

## HU-69 — Eliminar incidencia

- **Enunciado:** [Fase 1 — Las incidencias de trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-incidencias-de-trabajo) y política de borrado R2-3.
- **Objetivo:** eliminar físicamente una incidencia registrada por error o que ya no debe conservarse, sin baja lógica.
- **Condiciones previas:** incidencia existente.
- **Opción de menú:** 8. Incidencias → 8.7 Eliminar incidencia.
- **Criterios de aceptación:**
  - Muestra la incidencia y elimina su fila físicamente; no se añade columna de baja lógica.
  - Comprueba que no existan dependencias que la referencien; en el esquema actual ninguna tabla hija referencia `incidencia`, por lo que la FK de sus padres no impide borrar la incidencia.
- **Situaciones a rechazar:** incidencia inexistente; error de integridad si en el futuro alguna tabla la referenciase; error de escritura.
- **Dónde se garantiza:** Java/servicio ejecuta `DELETE` parametrizado tras comprobar la existencia; MySQL mantiene las FKs de la propia incidencia y cualquier futura FK con `ON DELETE RESTRICT`.
- **Clases y métodos previstos:** `IncidenciaServicio.eliminarIncidencia(int idIncidencia)`, `IncidenciaDAO.eliminar`, `IncidenciaDAO.contarDependencias` (preparado para futuras referencias).
- **Commit previsto:** 5.
