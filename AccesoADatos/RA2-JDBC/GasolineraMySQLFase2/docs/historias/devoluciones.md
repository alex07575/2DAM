# Historias de usuario — Devoluciones

**Área de menú:** 7. Devoluciones (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones).

| Opción | Historia |
|---|---|
| 7.1 Registrar devolución | HU-58 |
| 7.2 Listar devoluciones de una venta | HU-59 |
| 7.3 Listar devoluciones de una línea | HU-60 |
| 7.4 Listar devoluciones por filtros | HU-61 |
| 7.5 Consultar pendiente de una línea | HU-62 |

> Reglas comunes: una devolución se registra siempre sobre una línea concreta de una venta `PAGADA`; no crea un documento agrupador ni modifica la línea original. El importe se calcula con el precio unitario aplicado en la línea, redondeado a dos decimales con `HALF_UP` y limitado a lo que queda pendiente de reintegrar en la línea (R2-2). No hay operaciones ordinarias para editar ni borrar devoluciones.

---

## HU-58 — Registrar devolución

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (línea de venta pagada, cantidad, motivo, fecha y hora, empleado, importe y aptitud para reventa; devoluciones parciales sucesivas sin superar cantidad ni importe originales).
- **Objetivo:** registrar una devolución nueva de una cantidad de una línea pagada, calculando y descontando el reintegro sobre lo pendiente de esa línea.
- **Condiciones previas:** la venta de la línea está en estado `PAGADA`; la línea, el empleado que acepta y la fecha/hora son válidos; la línea tiene cantidad pendiente por devolver.
- **Opción de menú:** 7. Devoluciones → 7.1 Registrar devolución.
- **Criterios de aceptación:**
  - Solicita la línea (por id o por ticket y número de orden), la cantidad, el motivo, la fecha/hora (por defecto actual), el empleado que la acepta y si es apta para reventa.
  - Valida la cantidad según la modalidad guardada en la línea: entera positiva para `ENVASADO`; decimal positiva compatible con la precisión de pesada del producto para `GRANEL`.
  - Comprueba, con bloqueo de la línea dentro de una transacción, que la cantidad acumulada de las devoluciones anteriores más la nueva no supera la cantidad vendida en la línea.
  - Calcula el reintegro como `precio_unitario_aplicado × cantidad`, redondeado a 2 decimales con `HALF_UP`, y lo limita al importe pendiente de reintegrar en la línea (importe original menos reintegros anteriores) (R2-2).
  - Inserta la fila en `devolucion` con la cantidad, motivo, fecha/hora, empleado, importe reintegrado y apta para reventa; no modifica ni borra la línea ni la venta.
  - El importe reintegrado queda separado de los pagos recibidos; una devolución a granel no implica reincorporación al dispensador ni mueve existencias.
  - La transacción revierte todo si falla cualquier paso; dos registros concurrentes sobre la misma línea no pueden superar el acumulado.
- **Situaciones a rechazar:** línea o empleado inexistentes; venta no `PAGADA`; cantidad nula o ≤ 0; cantidad decimal en producto envasado; cantidad con más decimales de los admitidos en granel; cantidad que excede lo pendiente por devolver; motivo vacío; fecha/hora nula; el reintegro calculado no resulta positivo por no quedar importe pendiente; error de transmisión o de base de datos que revierte la transacción.
- **Dónde se garantiza:** MySQL: `CHECK` de cantidad e importe positivos, FK de línea y empleado; Java: servicio transaccional con `SELECT ... FOR UPDATE` sobre la línea y comprobación del acumulado de cantidad e importe (regla multipaso Q5); dominio `LineaVenta.calcularReintegro` / `Devolucion` para el alta nueva (las fábricas de reconstrucción de Q6 no recalculan). La regla acumulada no se duplica en un trigger.
- **Clases y métodos previstos:** `DevolucionServicio.registrarDevolucion(int idLinea, BigDecimal cantidad, String motivo, LocalDateTime fechaHora, int idEmpleado, boolean aptaReventa)`, `Devolucion`, `LineaVenta`, `DevolucionDAO.bloquearLinea`, `DevolucionDAO.sumarCantidadEImportePorLinea`, `DevolucionDAO.insertar`, `EmpleadoDAO.buscarPorId`, `VentaMapeador`/`LineaVenta.reconstruir`.
- **Commit previsto:** 5 (la prueba concurrente se demuestra en HU-84, commit 6).

## HU-59 — Listar devoluciones de una venta

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (cada devolución corresponde a una línea concreta; venta y devoluciones permiten reconstruir lo sucedido).
- **Objetivo:** mostrar todas las devoluciones registradas sobre las líneas de una venta para reconstruir qué se devolvió y cuánto se reintegró.
- **Condiciones previas:** venta existente, identificada por id o referencia de ticket; puede no tener devoluciones.
- **Opción de menú:** 7. Devoluciones → 7.2 Listar devoluciones de una venta.
- **Criterios de aceptación:**
  - Lista, por línea y fecha, cada devolución con número de orden, producto, cantidad, motivo, fecha/hora, empleado, importe reintegrado y apta para reventa.
  - Incluye el total reintegrado de la venta; si la venta existe pero no tiene devoluciones, muestra «Sin devoluciones».
  - No modifica ningún dato ni recalcula importes; lee los importes persistidos.
- **Situaciones a rechazar:** venta inexistente; error de lectura o de conexión con mensaje claro y sin listado inventado.
- **Dónde se garantiza:** solo lectura; la FK de devolución a línea y la de línea a venta mantienen la trazabilidad; los importes históricos están en `devolucion`.
- **Clases y métodos previstos:** `DevolucionServicio.listarPorVenta(int idVenta)` y `listarPorVenta(String referenciaTicket)`, `DevolucionDAO.listarPorVenta`, `DevolucionMapeador`, `VentaDAO.buscarIdPorReferencia`.
- **Commit previsto:** 5.

## HU-60 — Listar devoluciones de una línea

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (varias devoluciones sucesivas de una misma línea; seguimiento de lo devuelto).
- **Objetivo:** consultar todas las devoluciones parciales o totales de una línea de venta concreta, en orden cronológico.
- **Condiciones previas:** línea existente; puede no tener devoluciones.
- **Opción de menú:** 7. Devoluciones → 7.3 Listar devoluciones de una línea.
- **Criterios de aceptación:**
  - Muestra los datos de la línea (ticket, número de orden, producto, modalidad, cantidad vendida e importe) y cada devolución con cantidad, motivo, fecha/hora, empleado, importe y apta para reventa.
  - Incluye el acumulado devuelto en cantidad e importe y lo pendiente; si no hay devoluciones, lo indica y muestra lo pendiente igual a lo vendido.
  - No modifica datos ni recalcula importes históricos.
- **Situaciones a rechazar:** línea inexistente; error de lectura.
- **Dónde se garantiza:** solo lectura; las devoluciones se agregan sobre las filas persistidas y la línea conserva sus valores originales.
- **Clases y métodos previstos:** `DevolucionServicio.listarPorLinea(int idLinea)`, `DevolucionDAO.listarPorLinea`, `DevolucionDAO.sumarCantidadEImportePorLinea`, `DevolucionMapeador`, `LineaVenta`.
- **Commit previsto:** 5.

## HU-61 — Listar devoluciones por filtros

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (devolución con estación/venta, empleado, fecha y hora e importe).
- **Objetivo:** obtener las devoluciones de un periodo, estación o empleado para consulta y control.
- **Condiciones previas:** base preparada; puede no haber devoluciones que coincidan.
- **Opción de menú:** 7. Devoluciones → 7.4 Listar devoluciones por filtros.
- **Criterios de aceptación:**
  - Permite filtrar de forma opcional por estación (a través de la venta), empleado que acepta y rango de fechas de la devolución; un filtro vacío no restringe.
  - Muestra referencia de ticket, número de orden, producto, estación, empleado, fecha/hora, cantidad, importe reintegrado y apta para reventa.
  - Usa `PreparedStatement` con parámetros y, si no hay coincidencias, un mensaje informativo.
- **Situaciones a rechazar:** rango de fechas con inicio posterior a fin; filtro con valor inválido; error de lectura.
- **Dónde se garantiza:** solo lectura parametrizada; sin reglas de negocio que duplicar.
- **Clases y métodos previstos:** `DevolucionServicio.listarDevoluciones(FiltroDevolucion)`, `DevolucionDAO.listar(FiltroDevolucion)`, `FiltroDevolucion`, `DevolucionMapeador`.
- **Commit previsto:** 5.

## HU-62 — Consultar pendiente de una línea

- **Enunciado:** [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (no superar cantidad ni importe originales; cálculo del reintegro desde el precio cobrado y tope de lo pendiente).
- **Objetivo:** consultar antes de registrar una devolución cuánta cantidad y cuánto importe quedan pendientes en una línea.
- **Condiciones previas:** línea existente de una venta, con o sin devoluciones previas.
- **Opción de menú:** 7. Devoluciones → 7.5 Consultar pendiente de una línea.
- **Criterios de aceptación:**
  - Muestra cantidad vendida, cantidad ya devuelta, cantidad pendiente, importe de línea, importe ya reintegrado e importe pendiente.
  - Calcula los pendientes a partir de la línea y de la suma de sus devoluciones persistidas; no guarda columnas duplicadas de saldo.
  - Si no hay devoluciones, el pendiente coincide con la cantidad y el importe originales.
  - Es una consulta de solo lectura; no registra ninguna devolución.
- **Situaciones a rechazar:** línea inexistente; datos persistidos incoherentes que produzcan un pendiente negativo (se informa como error de datos); error de lectura.
- **Dónde se garantiza:** solo lectura y agregación de devoluciones; la coherencia de los acumulados se vigila en HU-58/HU-74.
- **Clases y métodos previstos:** `DevolucionServicio.consultarPendienteLinea(int idLinea)`, `DevolucionDAO.sumarCantidadEImportePorLinea`, `DevolucionMapeador`, `LineaVenta`.
- **Commit previsto:** 5.
