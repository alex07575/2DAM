# ADR 0002 — Reparto de reglas entre MySQL y Java

- **Estado:** aceptada
- **Fecha:** 2026-12-15
- **Decisiones relacionadas:** Q5, Q6, R2-7

## Contexto

El PDF exige que cada regla de negocio tenga una sola implementación y que se distinga qué garantiza la base de datos y qué la aplicación. Algunas reglas son restricciones simples sobre una fila; otras dependen de varias filas, del estado de una operación o de concurrencia.

## Decisión

| Tipo de regla | Dónde se garantiza |
|---|---|
| PK, FK, `UNIQUE`, `CHECK`, `NOT NULL` | MySQL |
| No autosupervisión directa | `CHECK` de `empleado` |
| Historial automático de cambios de precio | Trigger `trg_producto_historial_precio` de MySQL |
| Reglas multipaso o dependientes de estado persistido | Servicio Java con transacción y `SELECT ... FOR UPDATE` |
| Modalidad inmutable de producto | Java (subclases y DAO que nunca actualiza `modalidad`) + FK compuesta `(id_producto, modalidad)` en MySQL para productos vendidos; sin trigger nuevo (R2-7) |

Los servicios Java cubren, entre otras: alta conjunta de estación/configuración/surtidor o proveedor/producto/acuerdo, conservación del último surtidor/acuerdo, ciclos de supervisión, solapes de funciones, numeración atómica de ticket, suma de pagos igual al total, devoluciones acumuladas y producto retirado no vendible.

Para reconstruir objetos persistidos se usan fábricas de reconstrucción que aceptan id, precio aplicado, importe, estado y fechas guardadas; un `MapaIdentidad` por transacción con clave `(clase, id)`; y `equals`/`hashCode` por id. Las validaciones de operaciones nuevas no se relajan.

## Alternativas consideradas

- **Todo en triggers/procedimientos MySQL:** centralizaría las reglas, pero multiplicaría bloques `BEGIN...END`, `SIGNAL` y `DELIMITER`, difíciles de cargar desde JDBC con el lector simple acordado (Q16).
- **Todo en Java:** dejaría desprotegida la BD frente a SQL directo en restricciones que MySQL ya puede garantizar y duplicaría comprobaciones.

## Consecuencias

- Cada HU indica un único dueño para su regla.
- `MEMORIA.md` llevará la tabla `regla → dónde se garantiza → cómo se comprueba → HU`.
- Los tests de integración son necesarios para verificar transacciones, bloqueos y rollback.
