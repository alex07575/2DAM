# Historias de usuario — Demostraciones JDBC

**Área de menú:** 11. Demostraciones JDBC (submenú con `0. Volver`).
**Enunciado y PDF:** [Fase 1 — La base de datos y las comprobaciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-base-de-datos-y-las-comprobaciones) (trigger, transacción y reversión) y requisitos JDBC de Fase 2 (transacciones, concurrencia, `PreparedStatement`, `ResultSet`, `CallableStatement` y reconstrucción O/R).

| Opción | Historia |
|---|---|
| 11.1 Demostrar trigger de historial de precios | HU-81 |
| 11.2 Demostrar transacción y rollback en alta conjunta | HU-82 |
| 11.3 Demostrar procedimiento con `CallableStatement` | HU-83 |
| 11.4 Demostrar devoluciones concurrentes con bloqueo | HU-84 |
| 11.5 Demostrar recorrido JDBC y reconstrucción | HU-85 |

> Reglas comunes: las demostraciones que modifican datos se ejecutan sobre la base de pruebas `gasolinera_fase2_pruebas` (Q16/Q16b) y reinician o limpian sus datos antes/después para no alterar los datos de ejemplo de `gasolinera_fase2`; si la conexión de pruebas no está disponible, se informa y no se simula el resultado. Todas usan `Connection`, `Statement`/`PreparedStatement`/`CallableStatement` y `ResultSet` dentro de `try-with-resources`, capturan `SQLException` mostrando un mensaje claro y no ocultan fallos. Las demos no son la implementación única de una regla: ejercitan las mismas reglas ya garantizadas en los servicios, DAOs o MySQL.

---

## HU-81 — Demostrar el trigger de historial de precios

- **Enunciado:** [Fase 1 — El registro automático de cambios de precio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-registro-automático-de-cambios-de-precio) (cambio real genera historial; mismo precio o cambio de descripción no; el historial lo hace MySQL, no Java).
- **Objetivo:** demostrar desde JDBC que el trigger de MySQL registra solo los cambios reales de precio y que Java no inserta el historial.
- **Condiciones previas:** base de pruebas preparada con el script de triggers; producto existente.
- **Opción de menú:** 11. Demostraciones JDBC → 11.1 Demostrar trigger de historial de precios.
- **Criterios de aceptación:**
  - Lee y muestra el precio actual de un producto y el número de filas de `historial_precio` para ese producto.
  - Ejecuta un `UPDATE` con el mismo precio y otro que cambia solo la descripción: en ambos casos el número de entradas históricas no aumenta.
  - Ejecuta un `UPDATE` con un precio válido distinto: el trigger inserta exactamente una fila nueva con producto, precio anterior, precio nuevo y fecha/hora; Java no ejecuta ningún `INSERT` en `historial_precio`.
  - Muestra el antes y después y deja la base de pruebas en estado limpio o reiniciado.
- **Situaciones a rechazar:** producto inexistente; precio nuevo nulo, ≤ 0 o con más de dos decimales; trigger ausente o no se produce la entrada esperada (se informa como fallo de la demostración); error SQL.
- **Dónde se garantiza:** MySQL con `trg_producto_historial_precio` (sentencia única, InnoDB); Java solo actualiza `producto` y consulta `historial_precio`.
- **Clases y métodos previstos:** `DemoJDBC.demoTriggerHistorialPrecio()`, `ProductoDAO.buscarPorId`, `ProductoDAO.actualizarPrecio`, `ProductoDAO.actualizarDescripcion`, `HistorialPrecioDAO.listarPorProducto`, `UtilidadBDPruebas.reiniciar`.
- **Commit previsto:** 6 (trigger corregido en commit 3, DAO en commit 4).

## HU-82 — Demostrar transacción y rollback en alta conjunta

- **Enunciado:** [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) y [Fase 1 — El trabajo de diseño](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-trabajo-de-diseño) (una operación confirmada no puede quedar incompleta; altas conjuntas).
- **Objetivo:** demostrar con JDBC que una alta conjunta se confirma entera o se revierte entera cuando falla un paso intermedio.
- **Condiciones previas:** base de pruebas preparada y con conexión propia de la demostración.
- **Opción de menú:** 11. Demostraciones JDBC → 11.2 Demostrar transacción y rollback en alta conjunta.
- **Criterios de aceptación:**
  - Desactiva el autocommit (`setAutoCommit(false)`), registra los conteos iniciales y ejecuta un alta conjunta en la que el primer paso se inserta correctamente y un paso posterior viola una restricción (por ejemplo, una configuración con un `codigo_configuracion` ya existente).
  - Captura el error, ejecuta `rollback()` y comprueba que no quedan filas parciales de la estación ni de su configuración/surtidor.
  - Ejecuta después un alta conjunta válida, hace `commit()` y comprueba desde una conexión nueva que las filas existen y están enlazadas por los ids generados.
  - Restaura el autocommit o cierra la conexión correctamente y deja la base de pruebas limpia.
- **Situaciones a rechazar:** la violación esperada no ocurre; quedan filas parciales tras el rollback; el commit deja datos incompletos; cualquier `SQLException` se muestra sin darlo por éxito.
- **Dónde se garantiza:** transacciones InnoDB y restricciones MySQL; el límite transaccional se demuestra con JDBC/DAO (Q5).
- **Clases y métodos previstos:** `DemoJDBC.demoTransaccionYRollback()`, `EstacionDAO.insertarEstacion`, `EstacionDAO.insertarConfiguracion`, `EstacionServicio.altaConjunta`, `ConexionBD`, `UtilidadBDPruebas.reiniciar`.
- **Commit previsto:** 6.

## HU-83 — Demostrar procedimiento almacenado con `CallableStatement`

- **Enunciado y PDF:** requisito de Fase 2 de usar un procedimiento almacenado desde JDBC con `CallableStatement`; decisión Q14 **pendiente** (recomendación: `sp_reservar_numero_ticket`).
- **Objetivo:** demostrar desde JDBC la reserva atómica del siguiente número de ticket mediante un procedimiento almacenado, si Q14 aprueba esa alternativa.
- **Condiciones previas:** Q14 resuelto y procedimiento creado en los scripts SQL; estación con configuración de facturación en la base de pruebas.
- **Opción de menú:** 11. Demostraciones JDBC → 11.3 Demostrar procedimiento con `CallableStatement`.
- **Criterios de aceptación (si Q14 aprueba `sp_reservar_numero_ticket`):**
  - Prepara la llamada con `CallableStatement` y parámetros `?`, incluido el parámetro de salida (`registerOutParameter`), y lee el resultado con el getter adecuado.
  - El procedimiento reserva el siguiente número de la configuración con bloqueo de fila y devuelve serie/número o la referencia `serie-número`; dos llamadas consecutivas no repiten número.
  - La llamada se integra en la transacción de la venta: si la transacción se revierte, el contador no queda consumido ni queda una venta parcial.
  - Si Q14 no está cerrado o el procedimiento no existe, la opción muestra «Demostración pendiente de decisión Q14 / procedimiento no instalado» y termina limpiamente, sin simular el resultado.
- **Situaciones a rechazar:** procedimiento ausente o Q14 pendiente (mensaje explícito); estación o configuración inexistente; parámetros inválidos; `SQLException` o rollback que deje una venta parcial.
- **Dónde se garantiza:** MySQL con el procedimiento y su bloqueo/actualización atómica (si Q14 lo aprueba); Java usa `CallableStatement` y la misma transacción del servicio de ventas. No se adelanta una implementación en el commit 2.
- **Clases y métodos previstos:** `DemoJDBC.demoProcedimientoTicket()`, `ConfiguracionFacturacionDAO.reservarSiguienteNumero`, `VentaServicio.crearVentaAbierta`, `CallableStatement`.
- **Commit previsto:** 6, condicionado a resolver Q14 antes de implementar el procedimiento.

## HU-84 — Demostrar devoluciones concurrentes con bloqueo

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (varias devoluciones sucesivas sin superar cantidad ni importe; la regla completa con operaciones simultáneas se aborda en Fase 2) y [Fase 1 — El trabajo de diseño](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-trabajo-de-diseño).
- **Objetivo:** demostrar que dos devoluciones concurrentes sobre la misma línea se serializan con bloqueo y no permiten superar la cantidad vendida ni el importe original.
- **Condiciones previas:** base de pruebas con una línea de venta `PAGADA` que tenga cantidad e importe suficientes para provocar el conflicto; servicio de devoluciones implementado.
- **Opción de menú:** 11. Demostraciones JDBC → 11.4 Demostrar devoluciones concurrentes con bloqueo.
- **Criterios de aceptación:**
  - Prepara dos conexiones independientes y lanza dos intentos de devolución simultáneos sobre la misma línea, cada uno válido por separado pero cuya suma supera la cantidad o el importe pendiente.
  - El primer intento obtiene el bloqueo de la línea, registra la devolución y confirma; el segundo espera, vuelve a calcular el acumulado y se rechaza con un mensaje claro sin insertar fila.
  - Al final, la suma de cantidades devueltas no supera la cantidad vendida y la suma de importes reintegrados no supera el importe de la línea; se muestran los totales antes y después.
  - Se cierran las dos conexiones y la base de pruebas queda limpia o reiniciada. Si se produce un error o deadlock, se revierte la transacción afectada y se informa, nunca se deja un acumulado inválido.
- **Situaciones a rechazar:** ambas operaciones confirman superando el límite; la segunda no detecta el acumulado actualizado; error de conexión, bloqueo o SQL que impida garantizar el resultado (se informa como fallo de la demo).
- **Dónde se garantiza:** Java con `DevolucionServicio.registrarDevolucion` en transacción y `SELECT ... FOR UPDATE` sobre la línea (Q5); InnoDB aporta el bloqueo de fila y los `CHECK`/FK de MySQL la integridad básica. No se crea un trigger.
- **Clases y métodos previstos:** `DemoJDBC.demoDevolucionesConcurrentes()`, `DevolucionServicio.registrarDevolucion`, `DevolucionDAO.bloquearLinea`, `DevolucionDAO.sumarCantidadEImportePorLinea`, `ConexionBD`, `UtilidadBDPruebas.reiniciar`. La coordinación entre los dos hilos se hará con el mecanismo que se elija al implementar (por ejemplo, un `CountDownLatch` o barrera).
- **Commit previsto:** 6.

## HU-85 — Demostrar recorrido JDBC y reconstrucción O/R

- **Enunciado y PDF:** [Fase 1 — La preparación del modelo Java](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-preparación-del-modelo-java) y [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (precio aplicado guardado en la línea; no recalcular tickets antiguos); requisito de Fase 2 de `PreparedStatement`, `ResultSet`, cierre de recursos y reconstrucción con mapa de identidad (Q6).
- **Objetivo:** mostrar paso a paso una lectura JDBC completa de un ticket con sus líneas, pagos y devoluciones, reconstruyendo los objetos de dominio sin corromper valores históricos.
- **Condiciones previas:** base preparada con al menos una venta `PAGADA` de ejemplo con líneas y, si es posible, devoluciones.
- **Opción de menú:** 11. Demostraciones JDBC → 11.5 Demostrar recorrido JDBC y reconstrucción.
- **Criterios de aceptación:**
  - Solicita una referencia de ticket (o id) y muestra el recorrido: apertura de `Connection` con `try-with-resources`, `PreparedStatement` con parámetros `?`, ejecución de consulta, iteración de `ResultSet` leyendo columnas y tratando nulos, y cierre automático de recursos.
  - Reconstruye la venta, sus líneas, pagos de tienda y devoluciones con las fábricas de reconstrucción (id, precio aplicado, importes, estado y fechas persistidos), usando un `MapaIdentidad` por transacción.
  - Comprueba y muestra que cada identidad lógica se instancia una sola vez (las referencias repetidas en un join son el mismo objeto) y que el total reconstruido coincide con la suma de importes de líneas persistidos; no usa el precio actual del catálogo ni autoañade pagos/devoluciones.
  - Es de solo lectura: no inserta ni modifica filas.
- **Situaciones a rechazar:** ticket inexistente; datos persistidos incoherentes (modalidad/estado desconocido, importe que no cuadra); error SQL o de lectura; no se concatenan valores en el SQL.
- **Dónde se garantiza:** DAO/mapeador con `PreparedStatement`/`ResultSet`/try-with-resources; fábricas de reconstrucción y `MapaIdentidad` (Q6); MySQL conserva precio aplicado e importes en `linea_venta` y `devolucion`.
- **Clases y métodos previstos:** `DemoJDBC.demoRecorridoJDBC(String referenciaTicket)`, `VentaDAO.cargarAgregadoPorReferencia`, `VentaMapeador`, `MapaIdentidad`, `Venta.reconstruir`, `LineaVenta.reconstruir`, `PagoTienda.reconstruir`, `Devolucion.reconstruir`.
- **Commit previsto:** 6 (fábricas en commit 3 y DAO en commit 4).
