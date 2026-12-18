# Historias de usuario — Modo legado CSV/JSON

**Área de menú:** 10. Modo legado CSV/JSON (submenú con `0. Volver`).
**Enunciado:** [El encargo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-encargo) (conservar las alternativas CSV/JSON, sus funcionalidades y la información que ya manejaban) y [Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (integrar sin reinterpretar ni transformar silenciosamente los registros antiguos).

| Opción | Historia |
|---|---|
| 10.1 Listar clientes | HU-76 |
| 10.2 Alta de cliente legado | HU-77 |
| 10.3 Buscar clientes | HU-78 |
| 10.4 Registrar pago de repostaje | HU-79 |
| 10.5 Consultar pagos | HU-80 |

> Reglas comunes: el modo legado reproduce las operaciones de clientes y pagos de repostaje de Fase 1 sobre los ficheros CSV/JSON existentes, conservando sus formatos y sin escribir en MySQL ni migrar automáticamente a MySQL. Si no existen ficheros JSON, se conserva la comprobación de Fase 1 que ofrece migrar CSV→JSON; esa migración es interna del modo legado. Los errores de E/S se informan con un mensaje claro y no se ocultan con datos simulados. Las correcciones de robustez ante nulos de M-14 no cambian los formatos ni el comportamiento funcional.

---

## HU-76 — Listar clientes (modo legado)

- **Enunciado:** [El encargo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-encargo) y [Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (datos de clientes de la aplicación anterior).
- **Objetivo:** mostrar los clientes almacenados en la persistencia legada (JSON de Fase 1) igual que hacía la aplicación anterior.
- **Condiciones previas:** ficheros legados disponibles o creación de los vacíos por el almacenamiento JSON; si no existen JSON, se conserva la oferta de migrar CSV→JSON de Fase 1.
- **Opción de menú:** 10. Modo legado CSV/JSON → 10.1 Listar clientes.
- **Criterios de aceptación:**
  - Carga los clientes desde el almacenamiento legado y muestra `No hay clientes.` si la lista está vacía.
  - Si hay clientes, muestra la cabecera y cada cliente con id, nombre, teléfono y matrícula, en el mismo formato de Fase 1.
  - No consulta ni modifica MySQL.
- **Situaciones a rechazar:** error de lectura o formato inválido en los ficheros legados: se informa del error sin listado inventado.
- **Dónde se garantiza:** lectura del almacenamiento legado (`AlmacenamientoJSON`/`AlmacenamientoCSV` según conserve la aplicación); sin reglas de MySQL.
- **Clases y métodos previstos:** `LegadoServicio.listarClientesLegado()`, `Gasolinera.listarClientes()`, `AlmacenamientoJSON`/`AlmacenamientoCSV`, `Consola`.
- **Commit previsto:** 5.

## HU-77 — Alta de cliente legado

- **Enunciado:** [El encargo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-encargo) y [Los clientes y las tarjetas de fidelización](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-clientes-y-las-tarjetas-de-fidelización) (funcionalidad de alta de cliente de la aplicación anterior).
- **Objetivo:** registrar un cliente en la persistencia legada conservando el formato y las validaciones de Fase 1.
- **Condiciones previas:** almacenamiento legado disponible.
- **Opción de menú:** 10. Modo legado CSV/JSON → 10.2 Alta de cliente legado.
- **Criterios de aceptación:**
  - Solicita nombre, teléfono y matrícula; todos son obligatorios en este flujo legado.
  - Asigna el siguiente id como máximo id existente + 1 (empezando en 1 si no hay clientes), normaliza la matrícula a mayúsculas y guarda el cliente en el fichero JSON legado con los campos de Fase 1 (`id`, `nombre`, `telefono`, `matricula`).
  - Rechaza una matrícula duplicada sin distinguir mayúsculas/minúsculas; la comprobación es nula-segura (M-14).
  - Muestra confirmación con el id registrado; no escribe en MySQL.
- **Situaciones a rechazar:** nombre, teléfono o matrícula vacíos; matrícula ya registrada; error de escritura en el almacenamiento legado.
- **Dónde se garantiza:** dominio legado `Cliente` (obligatoriedad y normalización) y comprobación de duplicado en `Gasolinera`/`LegadoServicio`; la persistencia es el fichero legado, no MySQL.
- **Clases y métodos previstos:** `LegadoServicio.altaClienteLegado(...)`, `Gasolinera.altaCliente`, `Gasolinera.matriculaExiste`, `Cliente`, `AlmacenamientoJSON`.
- **Commit previsto:** 5.

## HU-78 — Buscar clientes (modo legado)

- **Enunciado:** [El encargo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-encargo) (funcionalidad de búsqueda de clientes de la aplicación anterior).
- **Objetivo:** localizar clientes legados por texto en nombre, teléfono o matrícula como en Fase 1.
- **Condiciones previas:** almacenamiento legado disponible; puede no haber clientes.
- **Opción de menú:** 10. Modo legado CSV/JSON → 10.3 Buscar clientes.
- **Criterios de aceptación:**
  - Solicita un texto no vacío y busca coincidencias parciales sin distinguir mayúsculas/minúsculas en nombre, teléfono o matrícula.
  - Tolera teléfono o matrícula nulos sin lanzar `NullPointerException` (M-14).
  - Si hay coincidencias, muestra cabecera y filas con el mismo formato que el listado; si no, muestra `No se han encontrado clientes.`.
  - No consulta ni modifica MySQL.
- **Situaciones a rechazar:** texto de búsqueda vacío; error de lectura de ficheros legados.
- **Dónde se garantiza:** búsqueda en memoria sobre los clientes legados cargados; sin intervención de MySQL.
- **Clases y métodos previstos:** `LegadoServicio.buscarClientesLegado(String texto)`, `Gasolinera.buscarClientes`, `AlmacenamientoJSON`, `Consola`.
- **Commit previsto:** 5.

## HU-79 — Registrar pago de repostaje (modo legado)

- **Enunciado:** [El encargo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-encargo) y [Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (conservar los campos y comportamientos de `Pagos` de la práctica anterior).
- **Objetivo:** registrar un pago de repostaje legado para un cliente existente conservando los campos, tipos y formato de Fase 1.
- **Condiciones previas:** almacenamiento legado disponible; debe existir al menos un cliente.
- **Opción de menú:** 10. Modo legado CSV/JSON → 10.4 Registrar pago de repostaje.
- **Criterios de aceptación:**
  - Muestra los clientes y solicita un id de cliente positivo y existente.
  - Solicita fecha en formato `dd/MM/yyyy` (vacía = fecha actual), importe en euros, litros y combustible; importe y litros deben ser mayores que cero y tener como máximo dos decimales; combustible no puede estar vacío.
  - Asigna el siguiente id como máximo id de pagos + 1 y guarda el pago en el fichero JSON legado con los campos `id`, `id_cliente`, `fecha`, `importe`, `litros`, `combustible`, conservando la fecha ISO y los valores numéricos en el formato legado.
  - Muestra el resultado con el formato de Fase 1; no inserta ninguna fila en la tabla `pago` de MySQL ni transforma los pagos históricos.
- **Situaciones a rechazar:** no hay clientes; id de cliente ≤ 0 o inexistente; fecha no válida; importe o litros ≤ 0 o con más de dos decimales; combustible vacío; error de escritura.
- **Dónde se garantiza:** validaciones de Fase 1 en `LegadoServicio`/`Gasolinera` y constructor de `Pago` legado; persistencia en JSON legado; MySQL no interviene.
- **Clases y métodos previstos:** `LegadoServicio.registrarPagoRepostajeLegado(...)`, `Gasolinera.registrarPago`, `Gasolinera.siguienteIdPago`, `Pago`, `AlmacenamientoJSON`, `Consola`.
- **Commit previsto:** 5.

## HU-80 — Consultar pagos (modo legado)

- **Enunciado:** [El encargo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-encargo) y [Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (consultar los pagos de repostaje existentes sin reinterpretarlos).
- **Objetivo:** mostrar los pagos de repostaje almacenados en el modo legado con el formato de Fase 1.
- **Condiciones previas:** almacenamiento legado disponible; puede no haber pagos.
- **Opción de menú:** 10. Modo legado CSV/JSON → 10.5 Consultar pagos.
- **Criterios de aceptación:**
  - Si no hay pagos, muestra `No hay pagos.`.
  - Si hay pagos, muestra la cabecera de Fase 1 y cada pago con id, nombre del cliente, fecha `dd/MM/yyyy`, importe, litros y combustible.
  - Si un pago referencia un cliente ausente, muestra el id o un aviso claro en lugar de fallar por referencia nula (M-14).
  - Es de solo lectura y no consulta ni modifica MySQL.
- **Situaciones a rechazar:** error de lectura o formato inválido en los ficheros legados.
- **Dónde se garantiza:** lectura del almacenamiento legado y búsqueda del cliente en la lista legada; sin MySQL.
- **Clases y métodos previstos:** `LegadoServicio.listarPagosLegado()`, `Gasolinera.listarPagos`, `Gasolinera.buscarCliente`, `Pago`, `AlmacenamientoJSON`, `Consola`.
- **Commit previsto:** 5.
