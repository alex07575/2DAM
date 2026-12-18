# Historias de usuario — Informes y comprobaciones

**Área de menú:** 9. Informes y comprobaciones (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos), [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones), [Fase 1 — El registro automático de cambios de precio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-registro-automático-de-cambios-de-precio) y [Fase 1 — El trabajo de diseño](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-trabajo-de-diseño) (reglas que no quedan resueltas solo con claves y unicidad).

| Opción | Historia |
|---|---|
| 9.1 Ventas por estación y periodo | HU-70 |
| 9.2 Cobros por medio/tipo y periodo | HU-71 |
| 9.3 Devoluciones por estación y periodo | HU-72 |
| 9.4 Historial general de precios | HU-73 |
| 9.5 Comprobar coherencia de ventas y devoluciones | HU-74 |
| 9.6 Comprobar integridad de catálogo, personal y estaciones | HU-75 |

> Reglas comunes: todos los informes y comprobaciones son de **solo lectura**; no corrigen ni borran datos. Los rangos de fechas se interpretan por días naturales inclusivos: desde el inicio del día `desde` hasta el inicio del día siguiente a `hasta` (exclusivo) cuando la columna es `DATETIME`. Un rango con inicio posterior al fin se rechaza. Si no hay datos, se muestra un mensaje informativo, no un error SQL.

---

## HU-70 — Ventas por estación y periodo

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (venta en una estación, fecha/hora, importe total y estado) y [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio).
- **Objetivo:** obtener un resumen de ventas por estación y estado en un periodo para consulta de actividad.
- **Condiciones previas:** base preparada; puede no haber ventas en el periodo.
- **Opción de menú:** 9. Informes y comprobaciones → 9.1 Ventas por estación y periodo.
- **Criterios de aceptación:**
  - Permite filtrar opcionalmente por estación y por rango de fechas sobre `venta.fecha_hora`; sin filtros usa todas las ventas.
  - Muestra por estación y estado (`ABIERTA` / `PAGADA`) el número de ventas y la suma de `importe_total`, con totales por estación diferenciando estados para no presentar como cobradas las abiertas.
  - Ordena por estación y estado; usa `PreparedStatement` con parámetros.
- **Situaciones a rechazar:** rango de fechas con inicio posterior a fin; estación indicada inexistente (mensaje claro si se filtra por una estación que no existe); error de lectura.
- **Dónde se garantiza:** solo lectura agregada; los estados y los importes totales están garantizados por los `CHECK` y por el servicio de ventas.
- **Clases y métodos previstos:** `InformeServicio.ventasPorEstacion(Integer idEstacion, LocalDate desde, LocalDate hasta)`, `InformeDAO.ventasPorEstacion`, `Consola.mostrarInforme(...)`.
- **Commit previsto:** 5.

## HU-71 — Cobros por medio/tipo y periodo

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (cobros de tienda con importe, fecha/hora y medio de pago) y [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) / integración con los pagos de repostaje existentes.
- **Objetivo:** resumir los cobros registrados por tipo de pago, medio de pago y periodo, sin confundir ni transformar pagos de tienda y de repostaje.
- **Condiciones previas:** base preparada; puede no haber pagos en el periodo.
- **Opción de menú:** 9. Informes y comprobaciones → 9.2 Cobros por medio/tipo y periodo.
- **Criterios de aceptación:**
  - Permite filtrar opcionalmente por tipo (`TIENDA`, `REPOSTAJE` o todos) y por rango de fechas; para `TIENDA` filtra por `fecha_hora` y para `REPOSTAJE` por `fecha`, aplicando el rango por días completos.
  - Agrupa por tipo y medio de pago; para `REPOSTAJE` muestra el tipo sin inventar un medio de pago que no existe. Muestra número de pagos y suma de `importe`.
  - No mezcla ni modifica registros; conserva la diferencia entre pagos de tienda y pagos de repostaje.
- **Situaciones a rechazar:** tipo de pago no válido; rango de fechas con inicio posterior a fin; error de lectura.
- **Dónde se garantiza:** solo lectura; `chk_pago_tipo` y `chk_pago_importe` en MySQL mantienen la coherencia de cada pago; el informe no reinterpreta datos antiguos.
- **Clases y métodos previstos:** `InformeServicio.cobrosPorTipoYMedio(Pago.TipoPago tipo, LocalDate desde, LocalDate hasta)` (o filtro equivalente), `InformeDAO.cobrosPorTipoYMedio`, `PagoDAO`.
- **Commit previsto:** 5.

## HU-72 — Devoluciones por estación y periodo

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (devolución con línea, estación de la venta, fecha y hora e importe reintegrado).
- **Objetivo:** resumir las devoluciones por estación y modalidad en un periodo para controlar su impacto.
- **Condiciones previas:** base preparada; puede no haber devoluciones en el periodo.
- **Opción de menú:** 9. Informes y comprobaciones → 9.3 Devoluciones por estación y periodo.
- **Criterios de aceptación:**
  - Permite filtrar opcionalmente por estación y rango de fechas sobre `devolucion.fecha_hora`.
  - Agrupa por estación y modalidad de la línea, mostrando número de devoluciones, suma de `importe_reintegrado` y cuántas son aptas para reventa; no suma cantidades heterogéneas entre envasado y granel.
  - Incluye totales por estación; usa `PreparedStatement` con parámetros.
- **Situaciones a rechazar:** rango de fechas con inicio posterior a fin; estación indicada inexistente; error de lectura.
- **Dónde se garantiza:** solo lectura agregada; los importes persistidos en `devolucion` son la fuente del informe.
- **Clases y métodos previstos:** `InformeServicio.devolucionesPorEstacion(Integer idEstacion, LocalDate desde, LocalDate hasta)`, `InformeDAO.devolucionesPorEstacion`.
- **Commit previsto:** 5.

## HU-73 — Historial general de precios

- **Enunciado:** [Fase 1 — El registro automático de cambios de precio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-registro-automático-de-cambios-de-precio) (consultar cuándo cambiaron los precios; sin editar ni borrar entradas).
- **Objetivo:** consultar las entradas de `historial_precio` de todos los productos o de uno concreto, opcionalmente en un periodo.
- **Condiciones previas:** trigger de historial instalado; puede no haber cambios registrados.
- **Opción de menú:** 9. Informes y comprobaciones → 9.4 Historial general de precios.
- **Criterios de aceptación:**
  - Permite filtrar opcionalmente por producto y por rango de fechas de `fecha_hora`; muestra las entradas de la más reciente a la más antigua.
  - Muestra referencia/descripción del producto, precio anterior, precio nuevo y fecha/hora; diferencia claramente el historial de otras tablas.
  - No ofrece opciones ordinarias para editar o borrar entradas y no inserta entradas desde Java.
- **Situaciones a rechazar:** producto indicado inexistente; rango de fechas con inicio posterior a fin; error de lectura.
- **Dónde se garantiza:** solo lectura; las filas solo las crea el trigger `trg_producto_historial_precio` de MySQL al cambiar realmente el precio.
- **Clases y métodos previstos:** `InformeServicio.historialPrecios(Integer idProducto, LocalDate desde, LocalDate hasta)`, `HistorialPrecioDAO.listar(FiltroHistorialPrecio)`, `InformeDAO.historialPrecios`.
- **Commit previsto:** 5.

## HU-74 — Comprobar coherencia de ventas y devoluciones

- **Enunciado:** [Fase 1 — El trabajo de diseño](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-trabajo-de-diseño) (reglas que afectan a varios registros o al conjunto de una operación: pagos, totales y devoluciones acumuladas) y [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones).
- **Objetivo:** ejecutar una comprobación de solo lectura que detecte incoherencias entre ventas, líneas, pagos de tienda y devoluciones, mostrando qué registros fallan.
- **Condiciones previas:** base preparada; puede haber datos incoherentes si se modificaron fuera de los servicios.
- **Opción de menú:** 9. Informes y comprobaciones → 9.5 Comprobar coherencia de ventas y devoluciones.
- **Criterios de aceptación:**
  - Comprueba, como mínimo:
    - toda venta `PAGADA` tiene al menos una línea;
    - el `importe_total` de cada venta coincide con la suma de `importe_linea` de sus líneas (0 si aún no tiene líneas);
    - en una venta `PAGADA`, la suma de pagos `TIENDA` es igual a su `importe_total`;
    - en una venta `ABIERTA`, la suma de pagos `TIENDA` no supera su `importe_total`;
    - toda devolución pertenece a una línea de una venta `PAGADA`;
    - por línea, la suma de cantidades devueltas no supera la cantidad vendida y la suma de importes reintegrados no supera `importe_linea`;
    - las cantidades devueltas de líneas `ENVASADO` son enteras.
  - Muestra cada comprobación como correcta o fallida y, si falla, las referencias/ids afectados; no corrige ni borra datos.
  - Si todo es coherente, informa de ello sin lanzar excepciones de negocio.
- **Situaciones a rechazar:** error de conexión o de lectura de la comprobación (se informa claramente); cualquier incoherencia detectada se reporta como fallo de comprobación, no se oculta.
- **Dónde se garantiza:** las reglas de servicio (HU-51 a HU-58) previenen las incoherencias; esta HU es una verificación diagnóstica de solo lectura que no duplica la implementación correctiva.
- **Clases y métodos previstos:** `InformeServicio.comprobarVentasYDevoluciones()`, `InformeDAO.comprobarVentasYDevoluciones`, `VentaDAO`, `DevolucionDAO`.
- **Commit previsto:** 5 (se usa como evidencia en las pruebas del commit 6).

## HU-75 — Comprobar integridad de catálogo, personal y estaciones

- **Enunciado:** [Fase 1 — El trabajo de diseño](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-trabajo-de-diseño) (altas conjuntas, bajas del último elemento, ciclos de supervisión, periodos solapados y reglas que afectan a varios registros) y [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo).
- **Objetivo:** ejecutar una comprobación de solo lectura que detecte incoherencias que las restricciones simples de MySQL no pueden garantizar por sí solas.
- **Condiciones previas:** base preparada; puede haber incoherencias si los datos se modificaron fuera de los servicios.
- **Opción de menú:** 9. Informes y comprobaciones → 9.6 Comprobar integridad de catálogo, personal y estaciones.
- **Criterios de aceptación:**
  - Comprueba, como mínimo:
    - cada estación tiene exactamente una fila en `configuracion_facturacion`;
    - cada estación tiene al menos un surtidor;
    - cada producto (activo o retirado) tiene al menos un acuerdo de suministro;
    - cada proveedor tiene al menos un acuerdo de suministro;
    - cada asignación de función tiene exactamente un detalle en la tabla que corresponde a su tipo de función y ninguno en las tablas de otros tipos;
    - no existe autosupervisión directa ni ciclos de supervisión (recorrido de la cadena de supervisores);
    - no existen periodos solapados de la misma función para el mismo empleado, considerando los extremos de fecha.
  - Muestra cada comprobación como correcta o fallida y, si falla, los ids/referencias afectados; no modifica ni repara datos.
  - Informa claramente si todo es coherente.
- **Situaciones a rechazar:** error de lectura o de conexión; incoherencias detectadas se reportan como fallos de comprobación, sin corregirlas silenciosamente.
- **Dónde se garantiza:** las reglas de servicio y el trigger/`CHECK` de MySQL previenen las incoherencias; esta HU es una verificación diagnóstica de solo lectura.
- **Clases y métodos previstos:** `InformeServicio.comprobarIntegridadCatalogoPersonalEstaciones()`, `InformeDAO.comprobarIntegridadCatalogoPersonalEstaciones`, `EstacionDAO`, `ProductoDAO`, `ProveedorDAO`, `EmpleadoDAO`, `AsignacionFuncionDAO`.
- **Commit previsto:** 5 (se usa como evidencia en las pruebas del commit 6).
