# Historias de usuario — Personal y funciones

**Área de menú:** 2. Personal y funciones (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo).

| Opción | Historia |
|---|---|
| 2.1 Listar empleados | HU-10 |
| 2.2 Consultar ficha de empleado | HU-11 |
| 2.3 Alta de empleado | HU-12 |
| 2.4 Modificar datos de empleado | HU-13 |
| 2.5 Cambiar estación de adscripción | HU-14 |
| 2.6 Asignar, cambiar o retirar supervisor | HU-15 |
| 2.7 Asignar función | HU-16 |
| 2.8 Finalizar asignación de función | HU-17 |
| 2.9 Recuperar función | HU-18 |
| 2.10 Consultar historial de funciones | HU-19 |
| 2.11 Listar catálogo de funciones | HU-20 |
| 2.12 Eliminar empleado sin dependencias | HU-21 |

> Nota común (R2-5): el límite de devolución del cajero, la acreditación y caducidad del expendedor, el presupuesto de compras y el nivel de autorización son datos descriptivos. Se validan al crear/editar y se muestran, pero no generan rechazos en otras operaciones.

---

## HU-10 — Listar empleados

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (número interno, identidad, contacto, incorporación y estación).
- **Objetivo:** mostrar el personal registrado con su estación y funciones vigentes de forma resumida.
- **Condiciones previas:** base preparada; puede no haber empleados.
- **Opción de menú:** 2. Personal y funciones → 2.1 Listar empleados.
- **Criterios de aceptación:**
  - Lista ordenada por número interno con id, número interno, nombre, estación y funciones vigentes (código/nombre).
  - Si no hay empleados, muestra mensaje informativo.
  - Un empleado sin funciones aparece igualmente y se indica «Sin funciones».
- **Situaciones a rechazar:** error de conexión/lectura: mensaje claro sin listado simulado.
- **Dónde se garantiza:** solo lectura; `UNIQUE(numero_interno)` en MySQL.
- **Clases y métodos previstos:** `PersonalServicio.listarEmpleados()`, `EmpleadoDAO.listarResumen()`, `EmpleadoMapeador`.
- **Commit previsto:** 5.

## HU-11 — Consultar ficha de empleado

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (datos, supervisión, funciones y condiciones específicas).
- **Objetivo:** mostrar la ficha completa de un empleado con estación, supervisor, asignaciones y detalles de función.
- **Condiciones previas:** empleado existente.
- **Opción de menú:** 2. Personal y funciones → 2.2 Consultar ficha de empleado.
- **Criterios de aceptación:**
  - Muestra datos personales y de contacto, fecha de incorporación, estación actual y supervisor (o «Sin supervisor»).
  - Muestra todas las asignaciones con función, fechas de inicio/fin y detalle correspondiente (`limite_devolucion`, `numero_acreditacion`/`caducidad`, `presupuesto_compras`, `nivel_autorizacion`).
  - Los detalles se muestran como datos informativos; no se aplican reglas de rechazo por sus valores (R2-5).
  - Si no tiene funciones, lo indica sin error.
- **Situaciones a rechazar:** empleado inexistente; incoherencia de datos (asignación sin detalle) se informa como dato inválido.
- **Dónde se garantiza:** lectura mapeada; `Funcion.codigo → TipoFuncion` (Q10) y `AsignacionFuncion` por composición con `DetalleFuncion`.
- **Clases y métodos previstos:** `PersonalServicio.consultarFicha(int idEmpleado)`, `EmpleadoDAO.cargarFicha`, `EmpleadoMapeador`, `DetalleFuncion` y subclases, `MapaIdentidad`.
- **Commit previsto:** 5.

## HU-12 — Alta de empleado

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (datos obligatorios y adscripción a una estación).
- **Objetivo:** registrar un empleado adscrito a una estación existente, con supervisor opcional y sin funciones iniciales obligatorias.
- **Condiciones previas:** estación existente; supervisor opcional debe existir.
- **Opción de menú:** 2. Personal y funciones → 2.3 Alta de empleado.
- **Criterios de aceptación:**
  - Solicita número interno, documento, nombre, teléfono/email (al menos uno), fecha de incorporación, estación y supervisor opcional.
  - Inserta el empleado; puede quedar sin ninguna asignación de función.
  - Si se indica supervisor, no es el propio empleado y no se crea ciclo de supervisión.
- **Situaciones a rechazar:** número interno o documento duplicados; ambos contactos vacíos; fecha o estación nulas/inexistentes; supervisor inexistente, el mismo empleado o ciclo.
- **Dónde se garantiza:** MySQL: `UNIQUE(numero_interno)`, `UNIQUE(documento_identidad)`, `CHECK` de contacto, FK de estación/supervisor y `CHECK` de autosupervisión directa; Java: detección de ciclos y transacción de alta.
- **Clases y métodos previstos:** `PersonalServicio.altaEmpleado(...)`, `Empleado`, `EmpleadoDAO.insertar`, `EmpleadoDAO.buscarPorId`, `Empleado.asignarSupervisor`.
- **Commit previsto:** 5.

## HU-13 — Modificar datos de empleado

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (identidad y contacto).
- **Objetivo:** actualizar nombre, documento, teléfono, email o fecha de incorporación de un empleado sin cambiar su identidad interna.
- **Condiciones previas:** empleado existente.
- **Opción de menú:** 2. Personal y funciones → 2.4 Modificar datos de empleado.
- **Criterios de aceptación:**
  - Muestra los valores actuales y actualiza los campos elegidos; conserva id, número interno y estación salvo que se use HU-14.
  - Mantiene al menos un medio de contacto.
- **Situaciones a rechazar:** empleado inexistente; documento duplicado; nombre vacío; intentar dejar teléfono y email vacíos a la vez.
- **Dónde se garantiza:** MySQL: `UNIQUE(documento_identidad)`, `CHECK` de contacto, `NOT NULL`; dominio `Empleado`.
- **Clases y métodos previstos:** `PersonalServicio.modificarEmpleado(...)`, `EmpleadoDAO.actualizarDatos`, `EmpleadoMapeador`.
- **Commit previsto:** 5.

## HU-14 — Cambiar estación de adscripción

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (una única estación, cambios sin alterar ventas anteriores).
- **Objetivo:** trasladar a un empleado a otra estación conservando su identidad y sus ventas históricas en la estación original.
- **Condiciones previas:** empleado y estación destino existentes.
- **Opción de menú:** 2. Personal y funciones → 2.5 Cambiar estación de adscripción.
- **Criterios de aceptación:**
  - Actualiza `id_estacion` del empleado.
  - Las ventas anteriores conservan su `id_estacion` propio y no cambian.
  - El empleado mantiene número interno, fecha de incorporación, supervisor y funciones.
- **Situaciones a rechazar:** empleado o estación inexistentes; estación destino nula; intento de adscribir a una estación inexistente.
- **Dónde se garantiza:** MySQL FK `empleado.id_estacion`; Java actualiza solo la adscripción y no toca `venta.id_estacion`.
- **Clases y métodos previstos:** `PersonalServicio.cambiarEstacion(int idEmpleado, int idEstacion)`, `Empleado.cambiarEstacion`, `EmpleadoDAO.actualizarEstacion`.
- **Commit previsto:** 5.

## HU-15 — Asignar, cambiar o retirar supervisor

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (supervisor único, sin autosupervisión ni ciclos).
- **Objetivo:** asignar un supervisor a un empleado, cambiarlo o retirarlo, manteniendo el grafo de supervisión acíclico.
- **Condiciones previas:** empleado existente; supervisor destino existente o vacío para retirar.
- **Opción de menú:** 2. Personal y funciones → 2.6 Asignar, cambiar o retirar supervisor.
- **Criterios de aceptación:**
  - Permite fijar un supervisor, sustituirlo por otro o dejarlo vacío (`NULL`).
  - No permite que un empleado se supervise a sí mismo ni que se forme un ciclo directo o indirecto.
  - Un supervisor puede supervisar a varios empleados; el supervisor no tiene que ser jefe de estación.
  - La operación es transaccional y bloquea a los empleados implicados para evitar ciclos concurrentes.
- **Situaciones a rechazar:** empleado o supervisor inexistente; supervisor = empleado; ciclo detectado recorriendo la cadena de supervisores; intento de supervisión concurrente que formaría ciclo.
- **Dónde se garantiza:** MySQL: FK y `CHECK (id_supervisor IS NULL OR id_supervisor <> id_empleado)` para autosupervisión directa; Java: detección de ciclos multipaso con transacción y `SELECT ... FOR UPDATE` (Q5). El dominio `Empleado.asignarSupervisor` mantiene la misma regla para objetos en memoria, sin duplicar la comprobación de persistencia en SQL.
- **Clases y métodos previstos:** `PersonalServicio.cambiarSupervisor(int idEmpleado, Integer idSupervisor)`, `Empleado.asignarSupervisor`, `EmpleadoDAO.bloquearPorIds`, `EmpleadoDAO.actualizarSupervisor`.
- **Commit previsto:** 5. La prueba de ciclo concurrente se cubrirá en el commit 6.

## HU-16 — Asignar función con detalle

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (funciones asignables, periodos sin solape, condiciones específicas).
- **Objetivo:** crear una asignación de función para un empleado con fecha de inicio y detalle compatible.
- **Condiciones previas:** empleado y función existentes; detalle correspondiente al tipo de función.
- **Opción de menú:** 2. Personal y funciones → 2.7 Asignar función.
- **Criterios de aceptación:**
  - Solicita empleado, función (por código), fecha de inicio y detalle específico obligatorio: `DetalleCajero`, `DetalleExpendedor`, `DetalleResponsableTienda` o `DetalleJefeEstacion`.
  - Valida el detalle como dato (texto obligatorio, importe/plazo positivo, caducidad no nula) y lo persiste en la tabla de detalle que corresponda.
  - Rechaza el solape de dos periodos de la misma función para el mismo empleado; sí permite funciones diferentes simultáneas.
  - Un empleado puede tener una asignación nueva de la misma función si no solapa con periodos existentes (recuperación, HU-18).
  - La asignación se crea en una transacción junto con su detalle.
- **Situaciones a rechazar:** empleado o función inexistentes; detalle ausente o incompatible con el tipo; inicio nulo; fecha de fin anterior al inicio (no se usa fin en el alta nueva); solape con otra asignación de la misma función (incluye extremos de fecha); inicio duplicado para empleado/función.
- **Dónde se garantiza:** MySQL: `UNIQUE(id_empleado, id_funcion, fecha_inicio)`, `CHECK` de fechas, `UNIQUE(id_asignacion)` en cada tabla de detalle y FK; Java: comprobación de solape en servicio transaccional con bloqueo y validación de detalle obligatorio (Q10). Los `CHECK` de importes/fechas de detalle viven en MySQL.
- **Clases y métodos previstos:** `PersonalServicio.asignarFuncion(int idEmpleado, String codigoFuncion, LocalDate inicio, DetalleFuncion detalle)`, `AsignacionFuncion`, `Empleado.agregarAsignacion`, `AsignacionFuncionDAO.insertarConDetalle`, `FuncionDAO.buscarPorCodigo`.
- **Commit previsto:** 5.

## HU-17 — Finalizar asignación de función

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (conservar inicio, fin y condiciones; historial intacto).
- **Objetivo:** cerrar una asignación vigente estableciendo su fecha de fin sin borrar ni reescribir el periodo.
- **Condiciones previas:** asignación vigente (`fecha_fin IS NULL`).
- **Opción de menú:** 2. Personal y funciones → 2.8 Finalizar asignación de función.
- **Criterios de aceptación:**
  - Fija `fecha_fin` en la asignación seleccionada; exige `fecha_fin >= fecha_inicio`.
  - Mantiene el detalle y las fechas anteriores; no elimina la fila.
  - Después de finalizada, la función puede recuperarse mediante una asignación nueva (HU-18).
- **Situaciones a rechazar:** asignación inexistente; asignación ya finalizada; fecha de fin nula o anterior al inicio.
- **Dónde se garantiza:** MySQL: `CHECK(fecha_fin IS NULL OR fecha_fin >= fecha_inicio)`; Java/servicio impide reabrir o finalizar dos veces con bloqueo; dominio `AsignacionFuncion.finalizar`.
- **Clases y métodos previstos:** `PersonalServicio.finalizarAsignacion(int idAsignacion, LocalDate fin)`, `AsignacionFuncion.finalizar`, `AsignacionFuncionDAO.actualizarFin`.
- **Commit previsto:** 5.

## HU-18 — Recuperar función tras un periodo finalizado

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (abandonar y recuperar una función con nuevas condiciones).
- **Objetivo:** volver a asignar una función a un empleado después de un periodo finalizado, creando una nueva asignación con sus propias condiciones.
- **Condiciones previas:** empleado y función existentes; existe al menos una asignación finalizada de esa función (o al menos no hay solape con las existentes).
- **Opción de menú:** 2. Personal y funciones → 2.9 Recuperar función.
- **Criterios de aceptación:**
  - Muestra el historial de esa función y pide nueva fecha de inicio y nuevo detalle.
  - Inserta una nueva fila en `asignacion_funcion` (y detalle) sin modificar la asignación anterior.
  - Las condiciones del detalle pueden ser distintas de las del periodo anterior.
- **Situaciones a rechazar:** empleado/función inexistentes; solape con un periodo existente de la misma función (aunque esté finalizado si las fechas coinciden); detalle incompatible; intento de reutilizar/modificar la asignación antigua.
- **Dónde se garantiza:** Java: servicio transaccional con bloqueo y comprobación de solape; MySQL: `UNIQUE(id_empleado, id_funcion, fecha_inicio)` y `CHECK` de fechas. La nueva alta es la misma regla de HU-16; no se duplica una segunda implementación.
- **Clases y métodos previstos:** `PersonalServicio.recuperarFuncion(...)` (delega en la lógica de asignación), `AsignacionFuncionDAO.insertarConDetalle`, `AsignacionFuncion.solapa`.
- **Commit previsto:** 5.

## HU-19 — Consultar historial de funciones de un empleado

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (historial anterior intacto).
- **Objetivo:** mostrar todas las asignaciones de un empleado, vigentes y finalizadas, con sus detalles.
- **Condiciones previas:** empleado existente (puede no tener asignaciones).
- **Opción de menú:** 2. Personal y funciones → 2.10 Consultar historial de funciones.
- **Criterios de aceptación:**
  - Lista ordenada por fecha de inicio descendente o ascendente clara, con función, inicio, fin (o «Vigente») y detalle.
  - Incluye periodos recuperados como filas separadas; no mezcla ni fusiona periodos.
  - Si no hay asignaciones, mensaje informativo.
- **Situaciones a rechazar:** empleado inexistente; datos de detalle incoherentes se reportan con error de lectura.
- **Dónde se garantiza:** solo lectura; las FK y tablas de detalle conservan la integridad.
- **Clases y métodos previstos:** `PersonalServicio.historialFunciones(int idEmpleado)`, `AsignacionFuncionDAO.listarPorEmpleado`, `DetalleFuncionMapeador`.
- **Commit previsto:** 5.

## HU-20 — Listar catálogo de funciones

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) (tipos de función y previsión de nuevas funciones).
- **Objetivo:** mostrar las funciones disponibles con su código, nombre y tipo Java asociado.
- **Condiciones previas:** base preparada.
- **Opción de menú:** 2. Personal y funciones → 2.11 Listar catálogo de funciones.
- **Criterios de aceptación:**
  - Lista todas las filas de `funcion` con `codigo`, `nombre` y el `TipoFuncion` reconocido.
  - Informa del punto de extensión (ADR 0004): añadir una función exige tocar enum/detalle/mapeo, no solo insertar una fila.
  - Una fila con código desconocido se reporta como configuración no soportada en lugar de inventar un tipo.
- **Situaciones a rechazar:** código de función sin correspondencia en `TipoFuncion` (error de configuración); error de lectura.
- **Dónde se garantiza:** MySQL `UNIQUE(codigo)` y `UNIQUE(nombre)`; Java mapea códigos conocidos a `Funcion.TipoFuncion` (Q10).
- **Clases y métodos previstos:** `PersonalServicio.listarFunciones()`, `FuncionDAO.listar()`, `Funcion` con `codigo`, `FuncionMapeador`.
- **Commit previsto:** 5.

## HU-21 — Eliminar empleado sin dependencias

- **Enunciado:** [Fase 1 — El personal y la organización del trabajo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-personal-y-la-organización-del-trabajo) y política de borrado R2-3.
- **Objetivo:** eliminar físicamente un empleado únicamente si no deja dependencias ni rompe el historial.
- **Condiciones previas:** empleado existente.
- **Opción de menú:** 2. Personal y funciones → 2.12 Eliminar empleado sin dependencias.
- **Criterios de aceptación:**
  - Rechaza la baja si el empleado tiene asignaciones de función, ventas, devoluciones, incidencias asignadas o supervisa a otros empleados.
  - Si no tiene ninguna dependencia, elimina la fila y confirma; no hay baja lógica.
- **Situaciones a rechazar:** empleado inexistente; cualquier dependencia anterior. El mensaje indica la causa principal y no se oculta con un borrado en cascada.
- **Dónde se garantiza:** MySQL: FK `ON DELETE RESTRICT` (asignación, venta, devolución, incidencia, supervisor); Java comprueba y traduce el rechazo antes de intentar el borrado.
- **Clases y métodos previstos:** `PersonalServicio.eliminarEmpleado(int idEmpleado)`, `EmpleadoDAO.contarDependencias`, `EmpleadoDAO.eliminar`.
- **Commit previsto:** 5.
