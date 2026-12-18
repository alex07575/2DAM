# Historias de usuario — Ventas y cobros

**Área de menú:** 6. Ventas y cobros (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos).

| Opción | Historia |
|---|---|
| 6.1 Crear venta abierta | HU-51 |
| 6.2 Añadir línea | HU-52 |
| 6.3 Registrar pago parcial | HU-53 |
| 6.4 Confirmar venta pagada | HU-54 |
| 6.5 Consultar ticket | HU-55 |
| 6.6 Listar ventas | HU-56 |
| 6.7 Listar ventas abiertas | HU-57 |

> Estados posibles (R2-1): `ABIERTA` y `PAGADA`. No existe `ANULADA`. La referencia de ticket se genera automáticamente como `serie-número` (R2-8); el mecanismo atómico de reserva depende de Q14 (procedimiento recomendado o alternativa Java con bloqueo).

---

## HU-51 — Crear venta abierta con referencia de ticket automática

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) y [Fase 1 — Las estaciones y su puesta en servicio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-estaciones-y-su-puesta-en-servicio) (referencia única y configuración de facturación).
- **Objetivo:** iniciar una venta `ABIERTA` en una estación con un empleado adscrito y una referencia generada por la serie y el siguiente número.
- **Condiciones previas:** estación con configuración; empleado existente adscrito a esa estación; Q14 resuelto para el mecanismo de reserva del número.
- **Opción de menú:** 6. Ventas y cobros → 6.1 Crear venta abierta.
- **Criterios de aceptación:**
  - Solicita estación, empleado, cliente opcional y fecha/hora (por defecto actual); el usuario no teclea la referencia del ticket.
  - Obtiene de forma atómica el siguiente número de la configuración de la estación y construye `serie + "-" + numero` (por ejemplo `A-1001`), incrementando el contador persistido.
  - Inserta la venta con estado `ABIERTA`, total 0 mientras no tenga líneas y referencia única; no nace con líneas ni pagos.
  - Si el empleado no está adscrito a la estación, se rechaza. Un cambio posterior de estación del empleado no altera esta venta.
  - Dos creaciones concurrentes en la misma estación no obtienen el mismo número ni la misma referencia.
- **Situaciones a rechazar:** estación o empleado inexistentes; empleado no adscrito a la estación; cliente inexistente si se informa; configuración ausente; referencia duplicada; error a mitad de transacción → rollback sin consumir número ni dejar venta parcial.
- **Dónde se garantiza:** MySQL: `UNIQUE(referencia_ticket)`, FK de estación/empleado/cliente, `CHECK` de estado; Java: transacción y reserva atómica del número (Q5 y Q14); formato de referencia en el servicio/dominio. El estado inicial y la ausencia de `ANULADA` las garantiza el `CHECK` de MySQL.
- **Clases y métodos previstos:** `VentaServicio.crearVentaAbierta(...)`, `Venta`, `ConfiguracionFacturacion` (formateo/reserva), `VentaDAO.insertar`, `ConfiguracionFacturacionDAO.reservarSiguienteNumero` o `CallableStatement` al procedimiento según Q14.
- **Commit previsto:** 5 (bloqueado en la reserva atómica hasta cerrar Q14; el resto puede quedar preparado).

## HU-52 — Añadir línea a una venta abierta

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) y [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) (cantidad según modalidad, precio aplicado, importe y orden).
- **Objetivo:** añadir una línea a una venta `ABIERTA` con validación de cantidad por modalidad y cálculo de importe, conservando el precio aplicado.
- **Condiciones previas:** venta `ABIERTA` existente; producto `ACTIVO` existente; número de orden no repetido en la venta.
- **Opción de menú:** 6. Ventas y cobros → 6.2 Añadir línea.
- **Criterios de aceptación:**
  - Solicita venta, producto, número de orden y cantidad; toma el precio de venta vigente del catálogo en ese momento.
  - Valida cantidad según la modalidad: entera positiva para envasado; decimal positiva compatible con `precision_pesada` para granel.
  - Calcula el importe como `precio × cantidad` redondeado a 2 decimales `HALF_UP`, guarda `precio_unitario_aplicado`, `importe_linea` y copia de `modalidad`.
  - Actualiza el total de la venta como suma de importes de líneas; una venta registrada debe acabar con al menos una línea.
  - Cambios posteriores en el catálogo no modifican esta línea; una venta `PAGADA` no acepta líneas.
- **Situaciones a rechazar:** venta o producto inexistentes; venta no `ABIERTA`; producto `RETIRADO`; número de orden ≤ 0 o repetido en la venta; cantidad nula, ≤ 0, decimal en envasado o con más decimales que la precisión del granel; fallo de transacción.
- **Dónde se garantiza:** MySQL: `UNIQUE(id_venta, numero_orden)`, `CHECK` de cantidad/precio/importe, `chk_linea_unidad_entera` y FK compuesta `(id_producto, modalidad)`; Java/dominio: `Producto.validarCantidad`, `ProductoEnvasado`, `ProductoGranel`, `Producto.calcularImporte`, `LineaVenta`, `Venta.agregarLinea`, y transacción de servicio que bloquea la venta.
- **Clases y métodos previstos:** `VentaServicio.anadirLinea(int idVenta, int idProducto, int numeroOrden, BigDecimal cantidad)`, `LineaVenta`, `Venta.agregarLinea`, `Venta.calcularTotal`, `VentaDAO.insertarLinea`, `VentaDAO.actualizarTotal`, `ProductoDAO.buscarPorId`.
- **Commit previsto:** 5.

## HU-53 — Registrar pago parcial de tienda

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (varios pagos por venta; suma no supera el total).
- **Objetivo:** registrar un pago de tienda asociado a una venta abierta sin superar su importe total.
- **Condiciones previas:** venta `ABIERTA` existente; importe positivo con máximo 2 decimales; medio de pago válido.
- **Opción de menú:** 6. Ventas y cobros → 6.3 Registrar pago parcial.
- **Criterios de aceptación:**
  - Solicita venta, importe, fecha/hora y medio (`EFECTIVO`, `TARJETA`, `TRANSFERENCIA`, `OTRO`).
  - Inserta en `pago` con `tipo = 'TIENDA'`, `id_venta`, `fecha_hora` y `medio_pago`, con los campos de repostaje nulos.
  - La suma de pagos existentes más el nuevo no puede superar `importe_total` de la venta (comprobado con bloqueo de la venta).
  - Se permite cobrar en varios pagos parciales y dejar la venta `ABIERTA` mientras falte cobro; no se cambia de estado aquí.
- **Situaciones a rechazar:** venta inexistente o no `ABIERTA`; importe nulo, ≤ 0, con más de 2 decimales o que haga la suma superar el total; fecha nula; medio inválido; error de transacción.
- **Dónde se garantiza:** MySQL: `chk_pago_importe`, `chk_pago_tipo` (tipo TIENDA con campos coherentes), FK; Java: servicio transaccional con bloqueo de la venta y suma de pagos comparada con total. `PagoTienda` no debe autoañadirse al reconstruir (Q6).
- **Clases y métodos previstos:** `VentaServicio.registrarPago(int idVenta, BigDecimal importe, LocalDateTime fechaHora, Pago.MedioPago medio)`, `PagoTienda`, `PagoDAO.insertar(PagoTienda)`, `PagoDAO.sumarPagosTienda(idVenta)`, `VentaDAO.bloquearPorId`.
- **Commit previsto:** 5.

## HU-54 — Confirmar venta como pagada

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (línea obligatoria y suma de pagos exactamente igual al importe).
- **Objetivo:** pasar una venta de `ABIERTA` a `PAGADA` solo cuando tiene líneas y está cobrada por el total exacto.
- **Condiciones previas:** venta `ABIERTA` con al menos una línea y pagos registrados.
- **Opción de menú:** 6. Ventas y cobros → 6.4 Confirmar venta pagada.
- **Criterios de aceptación:**
  - Comprueba con bloqueo/transacción que la venta está `ABIERTA`, tiene al menos una línea y la suma de pagos es exactamente igual al total.
  - Cambia `estado` a `PAGADA` y conserva total, líneas y pagos.
  - Una vez pagada, no admite nuevas líneas ni pagos.
- **Situaciones a rechazar:** venta inexistente; ya `PAGADA`; sin líneas; suma de pagos inferior o superior al total (no se permite confirmar con diferencia); error de carrera con otro pago/confirmación concurrente.
- **Dónde se garantiza:** MySQL `CHECK(estado IN ('ABIERTA','PAGADA'))`; Java: servicio transaccional con `SELECT ... FOR UPDATE` sobre la venta y cálculo de total/pagos; dominio `Venta.confirmarPagada` conserva la misma regla al operar en memoria.
- **Clases y métodos previstos:** `VentaServicio.confirmarPagada(int idVenta)`, `Venta.confirmarPagada`, `VentaDAO.bloquearPorId`, `VentaDAO.actualizarEstado`, `PagoDAO.sumarPagosTienda`.
- **Commit previsto:** 5.

## HU-55 — Consultar ticket por referencia o id

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) y [Fase 1 — Las devoluciones](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-devoluciones) (venta y devoluciones permiten reconstruir lo sucedido).
- **Objetivo:** mostrar un ticket completo con sus líneas, precios aplicados, pagos y devoluciones, sin recalcular importes históricos.
- **Condiciones previas:** venta existente.
- **Opción de menú:** 6. Ventas y cobros → 6.5 Consultar ticket.
- **Criterios de aceptación:**
  - Busca por referencia de ticket o por id y muestra estación, empleado, cliente (o «Anónima»), fecha/hora, estado y total.
  - Muestra las líneas con número de orden, producto, modalidad, cantidad, precio unitario aplicado, importe y devoluciones asociadas.
  - Muestra los pagos con importe, fecha/hora y medio, y el saldo pendiente si la venta está abierta.
  - Reconstruye las líneas con el precio aplicado guardado, no con el precio actual del catálogo; cada identidad se instancia una vez por transacción (`MapaIdentidad`).
  - Reconstruye ventas `PAGADA` y devoluciones sin recalcular ni autoañadir a colecciones.
- **Situaciones a rechazar:** referencia/id inexistente; error de lectura; datos históricos incoherentes (por ejemplo modalidad desconocida) se notifican como error de datos.
- **Dónde se garantiza:** solo lectura; los importes históricos viven en `linea_venta` y `devolucion`; las fábricas de reconstrucción Q6 garantizan que no se sustituyan por precios actuales.
- **Clases y métodos previstos:** `VentaServicio.consultarTicket(String referencia)` y `consultarTicket(int idVenta)`, `VentaDAO.cargarAgregadoPorReferencia`, `LineaVenta.reconstruir(...)`, `Devolucion.reconstruir(...)`, `PagoTienda.reconstruir(...)`, `Venta.reconstruir(...)`, `VentaMapeador`, `MapaIdentidad`.
- **Commit previsto:** 5 (fábricas en commit 3; DAO en commit 4).

## HU-56 — Listar ventas con filtros

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (referencia, estación, empleado, cliente, fecha y estado).
- **Objetivo:** obtener un listado resumido de ventas filtrado por estación, estado, cliente y/o rango de fechas.
- **Condiciones previas:** base preparada; puede no haber ventas.
- **Opción de menú:** 6. Ventas y cobros → 6.6 Listar ventas.
- **Criterios de aceptación:**
  - Permite filtrar por estación, estado (`ABIERTA`/`PAGADA`), cliente opcional y rango de fechas; los filtros vacíos no restringen.
  - Muestra referencia, estación, empleado, cliente, fecha, total, estado y cobrado/pendiente.
  - Si no hay coincidencias, mensaje informativo; usa `PreparedStatement`.
- **Situaciones a rechazar:** filtro de estado inválido; rango de fechas con inicio posterior a fin; error de lectura.
- **Dónde se garantiza:** solo lectura; sin reglas de negocio que duplicar.
- **Clases y métodos previstos:** `VentaServicio.listarVentas(FiltroVenta)`, `VentaDAO.listar(FiltroVenta)`, `VentaMapeador`.
- **Commit previsto:** 5.

## HU-57 — Listar ventas abiertas pendientes de cobro

- **Enunciado:** [Fase 1 — Las ventas y sus pagos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#las-ventas-y-sus-pagos) (mientras se completa el cobro puede no haber pagos suficientes).
- **Objetivo:** mostrar las ventas `ABIERTA` con su total, pagos acumulados e importe pendiente para poder continuar.
- **Condiciones previas:** base preparada; puede no haber ventas abiertas.
- **Opción de menú:** 6. Ventas y cobros → 6.7 Listar ventas abiertas.
- **Criterios de aceptación:**
  - Lista solo ventas `ABIERTA` con referencia, estación, fecha, total, suma de pagos y pendiente.
  - Ordena por fecha más reciente primero; si no hay, mensaje informativo.
- **Situaciones a rechazar:** error de lectura.
- **Dónde se garantiza:** solo lectura; estados garantizados por `CHECK`.
- **Clases y métodos previstos:** `VentaServicio.listarVentasAbiertas()`, `VentaDAO.listarAbiertasConPagos`, `VentaMapeador`.
- **Commit previsto:** 5.
