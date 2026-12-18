# Historias de usuario — Clientes y tarjetas

**Área de menú:** 3. Clientes y tarjetas (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización).

| Opción | Historia |
|---|---|
| 3.1 Listar clientes | HU-22 |
| 3.2 Buscar clientes | HU-23 |
| 3.3 Alta de cliente | HU-24 |
| 3.4 Modificar datos de cliente | HU-25 |
| 3.5 Eliminar cliente sin dependencias | HU-26 |
| 3.6 Registrar lote de tarjetas | HU-27 |
| 3.7 Listar tarjetas | HU-28 |
| 3.8 Asignar tarjeta a cliente | HU-29 |
| 3.9 Eliminar tarjeta sin asignar | HU-30 |

> Criterio de contacto en MySQL: teléfono y email son opcionales por separado, pero debe existir al menos uno (`chk_cliente_contacto`); la matrícula es opcional y, si existe, única. El constructor legado de `Cliente` se mantiene para CSV/JSON (ADR 0003).

---

## HU-22 — Listar clientes

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (datos de clientes registrados).
- **Objetivo:** mostrar todos los clientes registrados con su contacto, matrícula y tarjeta si la tienen.
- **Condiciones previas:** base preparada; puede no haber clientes.
- **Opción de menú:** 3. Clientes y tarjetas → 3.1 Listar clientes.
- **Criterios de aceptación:**
  - Lista ordenada por código de cliente con id, código, nombre, teléfono, email, matrícula y número de tarjeta o «Sin tarjeta».
  - Soporta campos opcionales nulos sin error (no se repite el NPE de `Cliente`/`Gasolinera` de Fase 1).
  - Si no hay clientes, mensaje informativo.
- **Situaciones a rechazar:** error de conexión/lectura con mensaje claro y sin listado inventado.
- **Dónde se garantiza:** solo lectura; `UNIQUE(codigo_cliente)` y `UNIQUE(matricula)` en MySQL.
- **Clases y métodos previstos:** `ClienteServicio.listarClientes()`, `ClienteDAO.listarResumen()`, `ClienteMapeador`.
- **Commit previsto:** 5.

## HU-23 — Buscar clientes

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (identificación de clientes registrados).
- **Objetivo:** localizar clientes por texto en nombre, código, teléfono, email o matrícula.
- **Condiciones previas:** puede existir o no algún cliente.
- **Opción de menú:** 3. Clientes y tarjetas → 3.2 Buscar clientes.
- **Criterios de aceptación:**
  - Búsqueda parcial sin distinguir mayúsculas/minúsculas en los campos indicados, ignorando nulos.
  - Muestra resultados con el mismo formato que el listado; si no encuentra, mensaje claro.
  - Usa `PreparedStatement` con parámetros (sin concatenar el texto en SQL).
- **Situaciones a rechazar:** texto de búsqueda vacío: se pide un término válido y no se ejecuta consulta; error de lectura.
- **Dónde se garantiza:** solo lectura parametrizada en Java/DAO; sin reglas de unicidad nuevas.
- **Clases y métodos previstos:** `ClienteServicio.buscarClientes(String texto)`, `ClienteDAO.buscarPorTexto`, `ClienteMapeador`.
- **Commit previsto:** 5.

## HU-24 — Alta de cliente

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (código único, nombre, contacto y matrícula opcional).
- **Objetivo:** registrar un cliente nuevo en MySQL.
- **Condiciones previas:** conexión disponible.
- **Opción de menú:** 3. Clientes y tarjetas → 3.3 Alta de cliente.
- **Criterios de aceptación:**
  - Solicita código de cliente, nombre, teléfono, email y matrícula opcional.
  - Guarda al menos un medio de contacto; normaliza matrícula si se informa.
  - Inserta el cliente y devuelve su id generado; queda sin tarjeta inicialmente (puede asignarse después con HU-29).
- **Situaciones a rechazar:** código de cliente duplicado; matrícula duplicada; teléfono y email ambos vacíos; nombre o código vacíos.
- **Dónde se garantiza:** MySQL: `UNIQUE(codigo_cliente)`, `UNIQUE(matricula)`, `chk_cliente_contacto`, `NOT NULL`; dominio `Cliente` para formato/obligatoriedad.
- **Clases y métodos previstos:** `ClienteServicio.altaCliente(...)`, `Cliente`, `ClienteDAO.insertar`, `ClienteMapeador`.
- **Commit previsto:** 5.

## HU-25 — Modificar datos de cliente

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (datos de contacto y matrícula).
- **Objetivo:** actualizar los datos editables de un cliente existente conservando su id.
- **Condiciones previas:** cliente existente.
- **Opción de menú:** 3. Clientes y tarjetas → 3.4 Modificar datos de cliente.
- **Criterios de aceptación:**
  - Permite cambiar nombre, teléfono, email y matrícula (o dejarla vacía).
  - Mantiene al menos un medio de contacto; no modifica la tarjeta ni las inscripciones desde esta operación.
  - Rechaza matrícula duplicada o contacto vacío.
- **Situaciones a rechazar:** cliente inexistente; ambos contactos vacíos; matrícula de otro cliente; nombre vacío.
- **Dónde se garantiza:** MySQL: `UNIQUE(matricula)` y `chk_cliente_contacto`; dominio `Cliente` para validación de datos.
- **Clases y métodos previstos:** `ClienteServicio.modificarCliente(...)`, `ClienteDAO.actualizar`, `ClienteMapeador`.
- **Commit previsto:** 5.

## HU-26 — Eliminar cliente sin dependencias

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) y política de borrado R2-3.
- **Objetivo:** eliminar físicamente un cliente solo si no tiene ninguna referencia.
- **Condiciones previas:** cliente existente.
- **Opción de menú:** 3. Clientes y tarjetas → 3.5 Eliminar cliente sin dependencias.
- **Criterios de aceptación:**
  - Rechaza la baja si tiene tarjeta asignada, ventas, inscripciones en campañas o pagos de repostaje.
  - Solo elimina si no tiene dependencias; no se usa baja lógica.
- **Situaciones a rechazar:** cliente inexistente; tarjeta asignada; ventas asociadas; inscripciones; pagos antiguos; error FK de integridad.
- **Dónde se garantiza:** MySQL FK `ON DELETE RESTRICT` en tarjeta, venta, inscripción y pago; Java comprueba y muestra la causa.
- **Clases y métodos previstos:** `ClienteServicio.eliminarCliente(int idCliente)`, `ClienteDAO.contarDependencias`, `ClienteDAO.eliminar`.
- **Commit previsto:** 5.

## HU-27 — Registrar lote de tarjetas

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (lote registrado antes de entregar; tarjetas sin titular).
- **Objetivo:** registrar varias tarjetas de fidelización nuevas sin asignar, de forma atómica.
- **Condiciones previas:** conexión disponible.
- **Opción de menú:** 3. Clientes y tarjetas → 3.6 Registrar lote de tarjetas.
- **Criterios de aceptación:**
  - Solicita una lista de números de tarjeta y la fecha de emisión (común al lote o individual si el menú lo permite).
  - Inserta todas las tarjetas con `id_cliente IS NULL` y `fecha_asignacion IS NULL`.
  - Si una tarjeta falla por duplicado o fecha inválida, se revierte el lote completo: no quedan altas parciales.
  - Rechaza números repetidos dentro del mismo lote antes de insertar.
- **Situaciones a rechazar:** lote vacío; número vacío; número ya existente en BD o repetido en el lote; fecha de emisión nula; error a mitad de inserción → rollback completo.
- **Dónde se garantiza:** MySQL: `UNIQUE(numero)`, `NOT NULL`, `chk_tarjeta_asignacion`; Java: transacción de lote y validación de duplicados internos.
- **Clases y métodos previstos:** `ClienteServicio.registrarLoteTarjetas(List<String> numeros, LocalDate fechaEmision)`, `TarjetaFidelizacion`, `TarjetaFidelizacionDAO.insertarLote`, `ClienteMapeador`/`TarjetaMapeador`.
- **Commit previsto:** 5.

## HU-28 — Listar tarjetas de fidelización

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (tarjetas asignadas y sin asignar, fechas de emisión y asignación).
- **Objetivo:** listar todas las tarjetas o filtrar por asignadas/sin asignar.
- **Condiciones previas:** base preparada; puede no haber tarjetas.
- **Opción de menú:** 3. Clientes y tarjetas → 3.7 Listar tarjetas.
- **Criterios de aceptación:**
  - Muestra número, fecha de emisión, cliente asignado (o «Sin asignar») y fecha de asignación si existe.
  - Permite elegir «todas», «asignadas» o «sin asignar».
  - Si no hay resultados, mensaje informativo.
- **Situaciones a rechazar:** filtro no válido; error de lectura.
- **Dónde se garantiza:** solo lectura; la relación 1:1 tarjeta-cliente está garantizada por `UNIQUE(id_cliente)` y la FK.
- **Clases y métodos previstos:** `ClienteServicio.listarTarjetas(FiltroTarjeta)`, `TarjetaFidelizacionDAO.listar`, `TarjetaMapeador`.
- **Commit previsto:** 5.

## HU-29 — Asignar tarjeta sin titular a un cliente

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (una tarjeta por cliente, sin compartir, fechas coherentes).
- **Objetivo:** asignar una tarjeta sin titular a un cliente registrado que no tenga ya tarjeta.
- **Condiciones previas:** tarjeta existente sin cliente; cliente existente sin tarjeta; fecha de asignación no anterior a la emisión.
- **Opción de menú:** 3. Clientes y tarjetas → 3.8 Asignar tarjeta a cliente.
- **Criterios de aceptación:**
  - Solicita tarjeta, cliente y fecha de asignación (no anterior a `fecha_emision`).
  - Actualiza la tarjeta con `id_cliente` y `fecha_asignacion`; el cliente pasa a mostrarla.
  - La asignación es transaccional con bloqueo de tarjeta y cliente para impedir que dos operaciones asignen la misma tarjeta o dos tarjetas al mismo cliente.
- **Situaciones a rechazar:** tarjeta o cliente inexistentes; tarjeta ya asignada; cliente ya tiene tarjeta; fecha de asignación nula o anterior a emisión; concurrencia que intente doble asignación.
- **Dónde se garantiza:** MySQL: `UNIQUE(id_cliente)` y `CHECK` de coherencia `id_cliente`/`fecha_asignacion`, FK; Java: transacción y bloqueo para mensaje claro y control de concurrencia (Q5); dominio `TarjetaFidelizacion.asignar` y `Cliente.registrarTarjeta`.
- **Clases y métodos previstos:** `ClienteServicio.asignarTarjeta(int idTarjeta, int idCliente, LocalDate fechaAsignacion)`, `TarjetaFidelizacion.asignar`, `Cliente.registrarTarjeta`, `TarjetaFidelizacionDAO.bloquearYAsignar`.
- **Commit previsto:** 5.

## HU-30 — Eliminar tarjeta sin asignar

- **Enunciado:** [Fase 1 — Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) y política de borrado R2-3.
- **Objetivo:** eliminar físicamente una tarjeta que todavía no tiene titular.
- **Condiciones previas:** tarjeta existente y sin asignar.
- **Opción de menú:** 3. Clientes y tarjetas → 3.9 Eliminar tarjeta sin asignar.
- **Criterios de aceptación:**
  - Solo permite borrar tarjetas con `id_cliente IS NULL` y `fecha_asignacion IS NULL`.
  - Muestra confirmación/resultado; la tarjeta desaparece de la base.
- **Situaciones a rechazar:** tarjeta inexistente; tarjeta asignada a un cliente (se conserva para trazabilidad); error de integridad.
- **Dónde se garantiza:** Java/servicio comprueba que no esté asignada y ejecuta `DELETE`; MySQL conserva la integridad de la asignación. No hay baja lógica.
- **Clases y métodos previstos:** `ClienteServicio.eliminarTarjetaSinAsignar(int idTarjeta)`, `TarjetaFidelizacionDAO.eliminarSiSinAsignar`.
- **Commit previsto:** 5.
