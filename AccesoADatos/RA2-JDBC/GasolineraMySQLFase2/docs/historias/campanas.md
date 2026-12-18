# Historias de usuario — Campañas

**Área de menú:** 5. Campañas (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales).

| Opción | Historia |
|---|---|
| 5.1 Listar campañas | HU-44 |
| 5.2 Consultar campaña e inscripciones | HU-45 |
| 5.3 Alta de campaña | HU-46 |
| 5.4 Modificar campaña | HU-47 |
| 5.5 Eliminar campaña sin inscripciones | HU-48 |
| 5.6 Inscribir cliente en campaña | HU-49 |
| 5.7 Desinscribir cliente de campaña | HU-50 |

> Regla común (R2-6): la fecha de inscripción solo debe ser una fecha válida no nula; no se restringe al periodo de la campaña. La inscripción requiere cliente registrado, no tarjeta.

---

## HU-44 — Listar campañas

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) (código único, nombre, descripción y fechas).
- **Objetivo:** mostrar todas las campañas con sus fechas y número de inscritos.
- **Condiciones previas:** base preparada; puede no haber campañas.
- **Opción de menú:** 5. Campañas → 5.1 Listar campañas.
- **Criterios de aceptación:**
  - Lista por código con id, nombre, fecha inicio, fecha fin y número de inscripciones.
  - Una campaña sin inscritos aparece con 0; si no hay campañas, mensaje informativo.
- **Situaciones a rechazar:** error de lectura.
- **Dónde se garantiza:** solo lectura; `UNIQUE(codigo)` y `CHECK(fecha_fin >= fecha_inicio)` en MySQL.
- **Clases y métodos previstos:** `CampaniaServicio.listarCampanias()`, `CampaniaDAO.listarResumen`, `CampaniaMapeador`.
- **Commit previsto:** 5.

## HU-45 — Consultar campaña e inscripciones

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) (inscritos y fecha de cada inscripción).
- **Objetivo:** consultar una campaña con su descripción, fechas y lista de clientes inscritos.
- **Condiciones previas:** campaña existente (puede no tener inscritos).
- **Opción de menú:** 5. Campañas → 5.2 Consultar campaña e inscripciones.
- **Criterios de aceptación:**
  - Muestra datos de la campaña y, si existen, código/nombre del cliente y fecha de inscripción de cada uno.
  - Si no hay inscritos, lo indica expresamente.
  - La consulta funciona aunque el cliente no tenga tarjeta.
- **Situaciones a rechazar:** campaña inexistente; error de lectura.
- **Dónde se garantiza:** solo lectura; FK de inscripción a cliente y campaña; `UNIQUE(id_cliente, id_campania)`.
- **Clases y métodos previstos:** `CampaniaServicio.consultarCampania(int idCampania)`, `CampaniaDAO.cargarConInscripciones`, `InscripcionCampaniaDAO.listarPorCampania`, `InscripcionCampania`.
- **Commit previsto:** 5.

## HU-46 — Alta de campaña

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) (campaña sin inscritos; fechas válidas).
- **Objetivo:** registrar una campaña nueva sin inscritos inicialmente.
- **Condiciones previas:** conexión disponible.
- **Opción de menú:** 5. Campañas → 5.3 Alta de campaña.
- **Criterios de aceptación:**
  - Solicita código único, nombre, descripción opcional, fecha de inicio y fecha de fin.
  - Valida `fecha_fin >= fecha_inicio`; la descripción puede quedar vacía.
  - Inserta la campaña y devuelve su id; puede no tener ningún inscrito.
- **Situaciones a rechazar:** código duplicado o vacío; nombre vacío; fechas nulas; fecha fin anterior a inicio.
- **Dónde se garantiza:** MySQL: `UNIQUE(codigo)`, `NOT NULL`, `chk_campania_fechas`; dominio `Campania` para fechas.
- **Clases y métodos previstos:** `CampaniaServicio.altaCampania(...)`, `Campania`, `CampaniaDAO.insertar`, `CampaniaMapeador`.
- **Commit previsto:** 5.

## HU-47 — Modificar campaña

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) (datos y fechas de la campaña).
- **Objetivo:** actualizar nombre, descripción, fechas o código de una campaña existente.
- **Condiciones previas:** campaña existente.
- **Opción de menú:** 5. Campañas → 5.4 Modificar campaña.
- **Criterios de aceptación:**
  - Actualiza los campos indicados manteniendo id y sin borrar inscripciones existentes.
  - Mantiene `fecha_fin >= fecha_inicio`.
  - Permite descripción vacía; el código sigue siendo único.
- **Situaciones a rechazar:** campaña inexistente; código nuevo duplicado; nombre vacío; fechas nulas o fin anterior a inicio.
- **Dónde se garantiza:** MySQL: `UNIQUE(codigo)`, `chk_campania_fechas`, `NOT NULL`; dominio `Campania` valida fechas al reconstruir/actualizar.
- **Clases y métodos previstos:** `CampaniaServicio.modificarCampania(...)`, `Campania.actualizarDatos` (previsto), `CampaniaDAO.actualizar`.
- **Commit previsto:** 5.

## HU-48 — Eliminar campaña sin inscripciones

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) y política de borrado R2-3.
- **Objetivo:** eliminar físicamente una campaña que no tiene inscripciones.
- **Condiciones previas:** campaña existente sin inscripciones.
- **Opción de menú:** 5. Campañas → 5.5 Eliminar campaña sin inscripciones.
- **Criterios de aceptación:**
  - Rechaza la baja si tiene alguna inscripción (FK RESTRICT).
  - Si no tiene inscripciones, elimina la fila y confirma; no hay baja lógica.
- **Situaciones a rechazar:** campaña inexistente; campaña con inscripciones; error de integridad.
- **Dónde se garantiza:** MySQL FK `inscripcion_campania.id_campania ON DELETE RESTRICT`; Java comprueba y da un mensaje claro.
- **Clases y métodos previstos:** `CampaniaServicio.eliminarCampania(int idCampania)`, `CampaniaDAO.contarInscripciones`, `CampaniaDAO.eliminar`.
- **Commit previsto:** 5.

## HU-49 — Inscribir cliente en campaña

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) (varias campañas por cliente, sin duplicar, fecha conservada).
- **Objetivo:** inscribir a un cliente registrado en una campaña con una fecha de inscripción.
- **Condiciones previas:** cliente registrado y campaña existentes; el cliente no está ya inscrito en esa campaña.
- **Opción de menú:** 5. Campañas → 5.6 Inscribir cliente en campaña.
- **Criterios de aceptación:**
  - Solicita cliente, campaña y fecha de inscripción no nula; no exige tarjeta al cliente.
  - Inserta la inscripción aunque la fecha esté fuera del periodo de la campaña (R2-6).
  - Un cliente puede inscribirse en varias campañas; la fecha se conserva.
  - Detecta duplicados y conflictos concurrentes para no insertar dos veces la misma pareja.
- **Situaciones a rechazar:** cliente o campaña inexistentes; fecha de inscripción nula; cliente ya inscrito en esa campaña (incluida concurrencia).
- **Dónde se garantiza:** MySQL: `UNIQUE(id_cliente, id_campania)`, FK y `NOT NULL` de fecha; Java/servicio traduce el duplicado a mensaje y puede bloquear para evitar carrera. No se añade restricción de rango de fechas (R2-6).
- **Clases y métodos previstos:** `CampaniaServicio.inscribirCliente(int idCliente, int idCampania, LocalDate fechaInscripcion)`, `InscripcionCampania`, `Campania.registrarInscripcion`, `Cliente.registrarInscripcion`, `InscripcionCampaniaDAO.insertar`.
- **Commit previsto:** 5.

## HU-50 — Desinscribir cliente de campaña

- **Enunciado:** [Fase 1 — Las campañas promocionales](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-campañas-promocionales) y política de borrado R2-3.
- **Objetivo:** eliminar una inscripción concreta de un cliente en una campaña.
- **Condiciones previas:** inscripción existente.
- **Opción de menú:** 5. Campañas → 5.7 Desinscribir cliente de campaña.
- **Criterios de aceptación:**
  - Localiza la pareja cliente-campaña y elimina físicamente la inscripción.
  - El cliente y la campaña permanecen; la campaña puede quedarse sin inscritos.
  - La operación es independiente de si la fecha está dentro del periodo de la campaña.
- **Situaciones a rechazar:** cliente, campaña o inscripción inexistente; error de escritura.
- **Dónde se garantiza:** servicio/DAO con `DELETE` parametrizado; MySQL mantiene FKs; no hay baja lógica.
- **Clases y métodos previstos:** `CampaniaServicio.desinscribirCliente(int idCliente, int idCampania)`, `InscripcionCampaniaDAO.eliminarPorClienteYCampania` (y retirada de la colección si se trabaja con objetos en memoria).
- **Commit previsto:** 5.
