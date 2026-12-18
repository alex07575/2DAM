# ADR 0003 — MySQL como persistencia principal y CSV/JSON como modo legado

- **Estado:** aceptada
- **Fecha:** 2026-12-15
- **Decisión relacionada:** Q3

## Contexto

La aplicación anterior conserva clientes y pagos de repostaje en CSV y JSON. El enunciado de Fase 1 pide que la nueva persistencia conviva con las alternativas anteriores manteniendo funcionalidades e información; el PDF de Fase 2 exige un menú de terminal que reproduzca los escenarios y conserve el legado.

## Decisión

- MySQL (`gasolinera_fase2`) guarda todo el negocio nuevo: estaciones, personal, clientes, tarjetas, catálogo, proveedores, campañas, ventas, pagos de tienda, devoluciones, incidencias e historial de precios.
- CSV y JSON se conservan sin cambios funcionales en un submenú **10. Modo legado CSV/JSON** con las operaciones de clientes y pagos de repostaje de Fase 1.
- No se migran automáticamente datos antiguos a MySQL. `MigraCSVToJson` se mantiene como herramienta del modo legado.
- `GestorArchivos`, `AlmacenamientoCSV`, `AlmacenamientoJSON`, `MigraCSVToJson` y `JsonSimple` se trasladan a `gasolinera.legado` sin reinterpretar los archivos históricos.

## Alternativas consideradas

- **Sustituir CSV/JSON por MySQL:** rompe la convivencia exigida y la conservación de información anterior.
- **Mezclar las opciones legadas con las de MySQL en el mismo nivel:** hace el menú confuso y puede inducir a transformar datos antiguos sin control.

## Consecuencias

- La tabla `pago` unifica pagos de repostaje antiguos y pagos de tienda mediante `tipo`, sin transformar silenciosamente los registros antiguos.
- Los formatos CSV/JSON se conservan tal como los usaban los clientes y pagos existentes.
- Las pruebas de no regresión del modo legado se harán en el commit 5 y se documentarán en el commit 6.
