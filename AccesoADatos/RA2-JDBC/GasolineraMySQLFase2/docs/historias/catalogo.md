# Historias de usuario — Catálogo, proveedores y precios

**Área de menú:** 4. Catálogo, proveedores y precios (submenú con `0. Volver`).
**Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) y [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo).

| Opción | Historia |
|---|---|
| 4.1 Listar productos | HU-31 |
| 4.2 Consultar producto | HU-32 |
| 4.3 Alta de producto envasado | HU-33 |
| 4.4 Alta de producto a granel | HU-34 |
| 4.5 Modificar descripción de producto | HU-35 |
| 4.6 Cambiar precio de producto | HU-36 |
| 4.7 Retirar producto | HU-37 |
| 4.8 Listar proveedores | HU-38 |
| 4.9 Consultar proveedor | HU-39 |
| 4.10 Alta de proveedor con primer acuerdo | HU-40 |
| 4.11 Registrar acuerdo de suministro | HU-41 |
| 4.12 Modificar acuerdo de suministro | HU-42 |
| 4.13 Eliminar acuerdo de suministro | HU-43 |

> Reglas transversales: todo producto tiene al menos un acuerdo y todo proveedor al menos un producto acordado; la modalidad es inmutable en Java (subclases y DAO que no actualiza `modalidad`) y la FK compuesta `(id_producto, modalidad)` protege los productos vendidos (R2-7); un producto retirado no puede añadirse a nuevas líneas.

---

## HU-31 — Listar productos

- **Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) (referencia única, descripción, precio y estado).
- **Objetivo:** mostrar el catálogo con su modalidad, precio y estado, opcionalmente filtrado por activos/retirados.
- **Condiciones previas:** base preparada; puede no haber productos.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.1 Listar productos.
- **Criterios de aceptación:**
  - Lista por referencia con id, descripción, precio, estado (`ACTIVO`/`RETIRADO`) y modalidad; los retirados se muestran identificados.
  - Filtro «todos / activos / retirados»; si no hay resultados, mensaje informativo.
- **Situaciones a rechazar:** filtro inválido; error de lectura.
- **Dónde se garantiza:** solo lectura; `UNIQUE(referencia_comercial)` y `CHECK` de estado/modalidad en MySQL.
- **Clases y métodos previstos:** `CatalogoServicio.listarProductos(FiltroProducto)`, `ProductoDAO.listar`, `ProductoMapeador`.
- **Commit previsto:** 5.

## HU-32 — Consultar producto

- **Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) y [Fase 1 — El registro automático de cambios de precio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-registro-automático-de-cambios-de-precio).
- **Objetivo:** mostrar un producto con sus datos de modalidad, acuerdos de suministro e historial de precios.
- **Condiciones previas:** producto existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.2 Consultar producto.
- **Criterios de aceptación:**
  - Muestra referencia, descripción, precio, estado, `formato_envase` (envasado) o `precision_pesada` (granel), y acuerdos con proveedor/precio de compra/plazo.
  - Muestra las entradas de historial de precios del producto (anteriores/nuevos/fecha) sin ofrecer editar ni borrar entradas.
  - Reconstruye el producto con la subclase adecuada según `modalidad`.
- **Situaciones a rechazar:** producto inexistente; modalidad desconocida en BD (dato incoherente) o combinación inválida de columnas de modalidad.
- **Dónde se garantiza:** MySQL `CHECK` de modalidad y FK de acuerdo; Java usa `ProductoEnvasado`/`ProductoGranel` según `modalidad`.
- **Clases y métodos previstos:** `CatalogoServicio.consultarProducto(int idProducto)`, `ProductoDAO.cargarConAcuerdos`, `HistorialPrecioDAO.listarPorProducto`, `ProductoMapeador`.
- **Commit previsto:** 5.

## HU-33 — Alta de producto envasado con acuerdo inicial

- **Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) y [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (alta conjunta sin producto aislado).
- **Objetivo:** crear un producto envasado y su primer acuerdo de suministro en una única transacción.
- **Condiciones previas:** conexión disponible; puede elegirse un proveedor existente o crear uno nuevo en la misma operación.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.3 Alta de producto envasado.
- **Criterios de aceptación:**
  - Solicita referencia comercial única, descripción, precio positivo (máximo 2 decimales), formato de envase obligatorio, y datos del acuerdo inicial (proveedor existente o nuevo, referencia de proveedor, precio de compra positivo, plazo positivo).
  - Inserta producto (`modalidad = ENVASADO`, `precision_pesada = NULL`) y acuerdo en la misma transacción; el producto nunca queda sin proveedor.
  - El precio inicial no genera entrada en `historial_precio` (el trigger solo actúa en `UPDATE` real de precio).
  - La modalidad queda fijada en la subclase `ProductoEnvasado`; no se ofrece cambiarla.
- **Situaciones a rechazar:** referencia duplicada; formato vacío; precio/precio de compra/plazo ≤ 0 o con más de 2 decimales en precio; proveedor inexistente; acuerdo duplicado proveedor-producto; falta de datos; error en cualquier inserción → rollback completo sin producto ni acuerdo.
- **Dónde se garantiza:** MySQL: `UNIQUE(referencia_comercial)`, `CHECK` de precio/modalidad, `UNIQUE(id_proveedor, id_producto)` en acuerdo, FK; Java: transacción de alta conjunta y validación de tipo/modalidad (Q5/Q6).
- **Clases y métodos previstos:** `CatalogoServicio.altaProductoEnvasadoConAcuerdo(...)`, `ProductoEnvasado`, `AcuerdoSuministro`, `ProductoDAO.insertar`, `ProveedorDAO.insertar`, `AcuerdoSuministroDAO.insertar`.
- **Commit previsto:** 5.

## HU-34 — Alta de producto a granel con acuerdo inicial

- **Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) y [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (precisión de pesada y alta conjunta).
- **Objetivo:** crear un producto a granel con su precisión de pesada y su primer acuerdo en una única transacción.
- **Condiciones previas:** conexión disponible; proveedor existente o nuevo.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.4 Alta de producto a granel.
- **Criterios de aceptación:**
  - Solicita referencia única, descripción, precio positivo, precisión de pesada entre 1 y 3 y datos del acuerdo inicial.
  - Inserta producto (`modalidad = GRANEL`, `formato_envase = NULL`, `precision_pesada` indicada) y acuerdo atómicamente.
  - El precio inicial no genera historial; la modalidad no puede cambiarse después.
  - Las cantidades que se venderán después respetarán la precisión guardada (validación de `ProductoGranel`).
- **Situaciones a rechazar:** referencia duplicada; precisión fuera de 1..3 o ausente; precio/precio compra/plazo ≤ 0; proveedor inexistente; acuerdo duplicado; fallo intermedio → rollback.
- **Dónde se garantiza:** MySQL: `CHECK` de modalidad/precio y `UNIQUE(referencia_comercial)`, `UNIQUE(id_proveedor,id_producto)`; Java: transacción y creación de `ProductoGranel`.
- **Clases y métodos previstos:** `CatalogoServicio.altaProductoGranelConAcuerdo(...)`, `ProductoGranel`, `ProductoDAO.insertar`, `AcuerdoSuministroDAO.insertar`.
- **Commit previsto:** 5.

## HU-35 — Modificar descripción de producto

- **Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) y [Fase 1 — El registro automático de cambios de precio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-registro-automático-de-cambios-de-precio) (modificar otro dato no genera historial).
- **Objetivo:** cambiar solo la descripción de un producto sin alterar precio, estado ni modalidad.
- **Condiciones previas:** producto existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.5 Modificar descripción de producto.
- **Criterios de aceptación:**
  - Actualiza la descripción no vacía y conserva referencia, modalidad, precio y estado.
  - No crea ninguna entrada en `historial_precio` porque el precio no cambia (`OLD.precio_venta <=> NEW.precio_venta`).
- **Situaciones a rechazar:** producto inexistente; descripción vacía; modalidad o precio que se intenten cambiar por esta opción (no se ofrecen).
- **Dónde se garantiza:** Java/DAO actualiza solo `descripcion`; MySQL `NOT NULL` y trigger de historial no dispara inserción si el precio es igual; la modalidad queda fuera del `UPDATE` (R2-7).
- **Clases y métodos previstos:** `CatalogoServicio.modificarDescripcion(int idProducto, String descripcion)`, `ProductoDAO.actualizarDescripcion`.
- **Commit previsto:** 5.

## HU-36 — Cambiar precio de producto

- **Enunciado:** [Fase 1 — El registro automático de cambios de precio](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#el-registro-automático-de-cambios-de-precio) y [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos).
- **Objetivo:** actualizar el precio de venta de un producto y dejar que MySQL registre automáticamente el cambio real.
- **Condiciones previas:** producto existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.6 Cambiar precio de producto.
- **Criterios de aceptación:**
  - Solicita nuevo precio positivo con como máximo 2 decimales y actualiza `producto.precio_venta`.
  - Si el precio cambia realmente, el trigger `trg_producto_historial_precio` inserta una fila con id de producto, precio anterior, precio nuevo y fecha/hora; Java no inserta en `historial_precio`.
  - Si se guarda el mismo precio, no se crea entrada histórica.
  - Un rollback de la transacción revierte precio e historial (InnoDB).
  - Los tickets antiguos mantienen su `precio_unitario_aplicado` y no se recalculan.
- **Situaciones a rechazar:** producto inexistente; precio nulo, ≤ 0 o con más de 2 decimales; error de base de datos que revierte la operación.
- **Dónde se garantiza:** MySQL: `CHECK(precio_venta > 0)` y trigger de historial; Java valida formato/posición y ejecuta el `UPDATE` (transacción o autocommit), sin duplicar la inserción histórica.
- **Clases y métodos previstos:** `CatalogoServicio.cambiarPrecio(int idProducto, BigDecimal nuevoPrecio)`, `Producto.cambiarPrecio`, `ProductoDAO.actualizarPrecio`, `HistorialPrecioDAO.listarPorProducto`, `HistorialPrecio`.
- **Commit previsto:** 5 (trigger corregido en commit 3).

## HU-37 — Retirar producto

- **Enunciado:** [Fase 1 — La tienda y sus productos](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#la-tienda-y-sus-productos) (los retirados siguen siendo identificables; no se borran).
- **Objetivo:** marcar un producto como `RETIRADO` conservando su historial, líneas y último acuerdo.
- **Condiciones previas:** producto existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.7 Retirar producto.
- **Criterios de aceptación:**
  - Actualiza `estado` a `RETIRADO`; no borra la fila ni sus acuerdos.
  - Un producto retirado no puede añadirse a nuevas líneas de venta (se comprueba en HU-52 y en `LineaVenta`).
  - Los tickets antiguos siguen mostrando el producto retirado y su precio aplicado.
- **Situaciones a rechazar:** producto inexistente; producto ya retirado (se informa sin cambiar nada); intento de borrado ordinario del histórico.
- **Dónde se garantiza:** MySQL `CHECK(estado IN ('ACTIVO','RETIRADO'))`; Java/dominio `Producto.retirar()` y validación de producto activo al crear líneas; no hay operación ordinaria de edición/borrado de historial.
- **Clases y métodos previstos:** `CatalogoServicio.retirarProducto(int idProducto)`, `Producto.retirar`, `ProductoDAO.actualizarEstado`.
- **Commit previsto:** 5.

## HU-38 — Listar proveedores

- **Enunciado:** [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (código único, identificación fiscal, razón social y contacto).
- **Objetivo:** listar los proveedores registrados con sus datos y número de acuerdos.
- **Condiciones previas:** base preparada; puede no haber proveedores.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.8 Listar proveedores.
- **Criterios de aceptación:**
  - Lista por código con id, código, identificación fiscal, razón social, teléfono/email y número de acuerdos.
  - Todos los proveedores mostrados tienen al menos un acuerdo (no existen proveedores aislados).
  - Si no hay proveedores, mensaje informativo.
- **Situaciones a rechazar:** error de lectura.
- **Dónde se garantiza:** solo lectura; `UNIQUE(codigo_proveedor)` e `UNIQUE(identificacion_fiscal)` en MySQL.
- **Clases y métodos previstos:** `CatalogoServicio.listarProveedores()`, `ProveedorDAO.listarResumen`, `ProveedorMapeador`.
- **Commit previsto:** 5.

## HU-39 — Consultar proveedor

- **Enunciado:** [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (varios productos por proveedor).
- **Objetivo:** mostrar un proveedor con todos sus acuerdos de suministro.
- **Condiciones previas:** proveedor existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.9 Consultar proveedor.
- **Criterios de aceptación:**
  - Muestra datos del proveedor y cada acuerdo con producto (referencia/descripción), referencia del proveedor, precio de compra y plazo.
  - Si el proveedor no tuviera acuerdos, se reporta como incoherencia (no debería ocurrir por la regla del catálogo).
- **Situaciones a rechazar:** proveedor inexistente; error de lectura.
- **Dónde se garantiza:** FK de acuerdo a proveedor y producto; solo lectura.
- **Clases y métodos previstos:** `CatalogoServicio.consultarProveedor(int idProveedor)`, `ProveedorDAO.cargarConAcuerdos`, `AcuerdoSuministroDAO.listarPorProveedor`, `ProveedorMapeador`.
- **Commit previsto:** 5.

## HU-40 — Alta de proveedor con primer acuerdo

- **Enunciado:** [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (proveedor solo si existe acuerdo; alta conjunta).
- **Objetivo:** registrar un proveedor nuevo junto con su primer acuerdo de suministro de un producto existente, de forma atómica.
- **Condiciones previas:** debe existir el producto del acuerdo (si no existe, se crea antes con HU-33/34 o en la operación de alta de producto).
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.10 Alta de proveedor con primer acuerdo.
- **Criterios de aceptación:**
  - Solicita código, identificación fiscal, razón social, teléfono/email (al menos uno) y datos del primer acuerdo: producto existente, referencia de proveedor, precio de compra positivo y plazo positivo.
  - Inserta proveedor y acuerdo en una misma transacción; no queda proveedor sin acuerdo.
  - Si falla el acuerdo, se revierte también el proveedor.
- **Situaciones a rechazar:** código o identificación fiscal duplicados; ambos contactos vacíos; razón social vacía; producto inexistente; precio de compra/precio o plazo ≤ 0; acuerdo duplicado proveedor-producto; rollback si falla cualquier paso.
- **Dónde se garantiza:** MySQL: `UNIQUE(codigo_proveedor)`, `UNIQUE(identificacion_fiscal)`, `chk_proveedor_contacto`, `UNIQUE(id_proveedor,id_producto)`, `CHECK` de precio/plazo y FK; Java: transacción de alta conjunta.
- **Clases y métodos previstos:** `CatalogoServicio.altaProveedorConAcuerdo(...)`, `Proveedor`, `AcuerdoSuministro`, `ProveedorDAO.insertar`, `AcuerdoSuministroDAO.insertar`.
- **Commit previsto:** 5.

## HU-41 — Registrar acuerdo de suministro

- **Enunciado:** [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (varios proveedores por producto y varios productos por proveedor; sin duplicar pareja).
- **Objetivo:** crear un acuerdo nuevo entre un proveedor y un producto ya existentes.
- **Condiciones previas:** proveedor y producto existentes; no existe ya acuerdo entre ambos.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.11 Registrar acuerdo de suministro.
- **Criterios de aceptación:**
  - Solicita proveedor, producto, referencia del proveedor, precio de compra positivo y plazo de entrega en días positivo.
  - Inserta el acuerdo y lo hace visible desde ambos lados (proveedor/producto).
  - Un producto puede tener varios proveedores y un proveedor varios productos.
- **Situaciones a rechazar:** proveedor o producto inexistentes; acuerdo ya existente para la misma pareja; referencia vacía; precio de compra ≤ 0; plazo ≤ 0; intento de borrar el último acuerdo (HU-43). No se añade un rechazo porque el producto esté retirado: el enunciado no lo prohíbe y exige conservar al menos su último acuerdo; la prohibición de añadir un producto retirado a nuevas líneas de venta se aplica en HU-52.
- **Dónde se garantiza:** MySQL: `UNIQUE(id_proveedor,id_producto)`, `CHECK` de precio/plazo, FK; dominio `AcuerdoSuministro` y servicio sin duplicar las condiciones simples.
- **Clases y métodos previstos:** `CatalogoServicio.registrarAcuerdo(...)`, `AcuerdoSuministro`, `AcuerdoSuministroDAO.insertar`, `Proveedor.registrarAcuerdo`, `Producto.registrarAcuerdo`.
- **Commit previsto:** 5.

## HU-42 — Modificar acuerdo de suministro

- **Enunciado:** [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (condiciones del acuerdo: referencia, precio de compra y plazo).
- **Objetivo:** actualizar las condiciones de un acuerdo existente sin cambiar la pareja proveedor-producto.
- **Condiciones previas:** acuerdo existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.12 Modificar acuerdo de suministro.
- **Criterios de aceptación:**
  - Permite cambiar referencia del proveedor, precio de compra y plazo de entrega.
  - Mantiene el mismo proveedor y producto; los valores siguen siendo positivos.
  - No se requiere historial completo de condiciones de suministro (enunciado).
- **Situaciones a rechazar:** acuerdo inexistente; referencia vacía; precio de compra ≤ 0; plazo ≤ 0; intento de cambiar proveedor o producto del acuerdo.
- **Dónde se garantiza:** MySQL `CHECK` de precio/plazo, `NOT NULL` y unicidad de la pareja; dominio/servicio valida y actualiza.
- **Clases y métodos previstos:** `CatalogoServicio.modificarAcuerdo(...)`, `AcuerdoSuministro.actualizarCondiciones` (previsto), `AcuerdoSuministroDAO.actualizar`.
- **Commit previsto:** 5.

## HU-43 — Eliminar acuerdo de suministro (no puede ser el último)

- **Enunciado:** [Fase 1 — Los proveedores del catálogo](../../Caso_practico_Gasolinera_MySQL_Fase_1.md#los-proveedores-del-catálogo) (no eliminar el último acuerdo dejando aislado a proveedor o producto).
- **Objetivo:** eliminar físicamente un acuerdo solo si ni el proveedor ni el producto se quedan sin ningún acuerdo.
- **Condiciones previas:** acuerdo existente.
- **Opción de menú:** 4. Catálogo, proveedores y precios → 4.13 Eliminar acuerdo de suministro.
- **Criterios de aceptación:**
  - Comprueba con bloqueo dentro de una transacción que el proveedor conserva otro acuerdo y el producto conserva otro acuerdo.
  - Solo elimina si ambas cuentas son al menos 2 antes del borrado; si es el último de cualquiera de los dos, rechaza.
  - El borrado no es lógico (R2-3); no elimina proveedor ni producto.
- **Situaciones a rechazar:** acuerdo inexistente; es el único acuerdo del proveedor; es el único acuerdo del producto; carrera concurrente de dos borrados que dejaría aislado a alguno (el bloqueo y la transacción lo impiden).
- **Dónde se garantiza:** Java: servicio transaccional con `SELECT ... FOR UPDATE` sobre acuerdos del proveedor y producto y conteo antes de borrar (Q5); MySQL: FK y `UNIQUE` mantienen integridad. No se duplica la regla con trigger.
- **Clases y métodos previstos:** `CatalogoServicio.eliminarAcuerdo(int idAcuerdo)`, `AcuerdoSuministroDAO.bloquearAcuerdosDeProveedorYProducto`, `AcuerdoSuministroDAO.contarPorProveedorYProducto`, `AcuerdoSuministroDAO.eliminar`.
- **Commit previsto:** 5.
