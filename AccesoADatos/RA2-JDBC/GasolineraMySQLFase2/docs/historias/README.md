# Catálogo de historias de usuario — Gasolinera MySQL · Fase 2

**Estado:** catálogo registrado antes de implementar la capa JDBC (commit 2).
**Alcance:** todo el enunciado de Fase 1 que debe poder reproducirse desde el menú de Fase 2, más las operaciones propias de JDBC, transacciones, concurrencia y demostraciones.
**Numeración:** `HU-01` a `HU-85`, agrupadas en 11 áreas que se corresponden con el menú principal.

> Cada historia sigue la plantilla común de este documento. Las decisiones de arquitectura están en
> [`../DECISIONES_DISENO_FASE2.md`](../DECISIONES_DISENO_FASE2.md) y los registros de decisión en
> [`../adr/`](../adr/). El único dueño de cada regla se indica en el campo «Dónde se garantiza»: MySQL
> o Java, nunca ambos para la misma comprobación.

## Plantilla de historia

Cada bloque contiene:

- **Enunciado:** enlace al apartado del enunciado de Fase 1 y cita breve del requisito.
- **Objetivo:** resultado observable para el usuario.
- **Condiciones previas:** datos o decisiones que deben existir antes.
- **Opción de menú:** ruta dentro del menú de 11 áreas.
- **Criterios de aceptación:** lo que debe ocurrir en el caso correcto.
- **Situaciones a rechazar:** errores o estados que deben impedir la operación, con mensaje claro.
- **Dónde se garantiza:** restricción/trigger de MySQL o servicio Java con transacción/bloqueo.
- **Clases y métodos previstos:** piezas de dominio, DAO, mapeo y servicio que se implementarán.
- **Commit previsto:** 3 (base SQL/paquetes/dominio), 4 (conexión y DAOs), 5 (servicios, menú y legado) o 6 (pruebas/demos/cierre).

## Índice por áreas

| Área de menú | Archivo | Historias | N.º | Commit principal |
|---|---|---|---:|---|
| 1. Estaciones y surtidores | [`estaciones.md`](estaciones.md) | HU-01..HU-09 | 9 | 5 |
| 2. Personal y funciones | [`personal.md`](personal.md) | HU-10..HU-21 | 12 | 5 |
| 3. Clientes y tarjetas | [`clientes.md`](clientes.md) | HU-22..HU-30 | 9 | 5 |
| 4. Catálogo, proveedores y precios | [`catalogo.md`](catalogo.md) | HU-31..HU-43 | 13 | 5 |
| 5. Campañas | [`campanas.md`](campanas.md) | HU-44..HU-50 | 7 | 5 |
| 6. Ventas y cobros | [`ventas.md`](ventas.md) | HU-51..HU-57 | 7 | 5 |
| 7. Devoluciones | [`devoluciones.md`](devoluciones.md) | HU-58..HU-62 | 5 | 5 |
| 8. Incidencias | [`incidencias.md`](incidencias.md) | HU-63..HU-69 | 7 | 5 |
| 9. Informes y comprobaciones | [`informes.md`](informes.md) | HU-70..HU-75 | 6 | 5 |
| 10. Modo legado CSV/JSON | [`legado.md`](legado.md) | HU-76..HU-80 | 5 | 5 |
| 11. Demostraciones JDBC | [`demos-jdbc.md`](demos-jdbc.md) | HU-81..HU-85 | 5 | 6 |
| **Total** | | **HU-01..HU-85** | **85** | |

## Reglas comunes de lectura

- Todas las opciones de menú se cierran con `0. Volver` para regresar al menú del área o al principal; la entrada se valida con `Consola` para que un texto no rompa el bucle.
- Los listados y consultas son de solo lectura y muestran un mensaje claro si no hay datos; no se convierten en errores de SQL.
- Las altas y cambios validan primero los datos de entrada y después ejecutan la operación en el servicio; los errores de negocio se presentan con un mensaje comprensible y no dejan operaciones a medias.
- La persistencia principal es MySQL (`gasolinera_fase2`); las pruebas usan `gasolinera_fase2_pruebas`. El modo legado CSV/JSON no escribe en MySQL salvo que una historia lo indique expresamente.
- Q14 (procedimiento almacenado) sigue pendiente: la HU-83 depende de esa decisión. Q9/Q21 (alcance definitivo de JUnit/Swing) siguen pendientes; las pruebas de integración previstas en el commit 6 se ajustarán a lo que se decida.
- Los detalles de función (`limite_devolucion`, acreditación/caducidad, presupuesto, nivel) son datos descriptivos validados y visibles; no generan reglas de rechazo (R2-5).
- No existe el estado `ANULADA`: una venta está `ABIERTA` o `PAGADA` (R2-1).
