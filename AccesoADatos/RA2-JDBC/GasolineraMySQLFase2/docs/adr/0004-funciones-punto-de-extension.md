# ADR 0004 — Funciones del personal como punto de extensión controlado

- **Estado:** aceptada
- **Fecha:** 2026-12-15
- **Decisión relacionada:** Q10, R2-5

## Contexto

El enunciado describe funciones que una persona puede desempeñar simultáneamente (cajero, expendedor, responsable de tienda, jefe de estación), con periodos y condiciones propias, y prevé añadir otras funciones en el futuro. La tabla `funcion` es abierta (`codigo`, `nombre`), pero Java necesita validar y mostrar detalles tipados.

## Decisión

- Mantener un `enum Funcion.TipoFuncion` cerrado con los cuatro tipos actuales y las subclases de detalle `DetalleCajero`, `DetalleExpendedor`, `DetalleResponsableTienda` y `DetalleJefeEstacion`.
- Añadir `codigo` a `Funcion` y mapear de forma explícita `codigo` de la tabla al enum (por ejemplo, `RESP_TIENDA` → `RESPONSABLE_TIENDA`).
- Exigir un detalle compatible con el tipo de función en toda asignación; el detalle se valida y persiste en su tabla específica.
- Considerar los valores de los detalles datos descriptivos: se guardan y muestran, pero el enunciado no define reglas de rechazo por límite de devolución, caducidad, presupuesto o nivel (R2-5).

## Cómo añadir una función nueva

1. Insertar la fila en `funcion` con su `codigo` y nombre.
2. Añadir el valor al enum `TipoFuncion`.
3. Crear su clase de detalle (implementando `DetalleFuncion`) y la tabla de detalle si tiene condiciones propias.
4. Actualizar el mapeo `codigo → enum` y la compatibilidad tipo-detalle en `AsignacionFuncion`.
5. Añadir las pruebas y la documentación de la nueva función.

No basta con insertar una fila en `funcion`: el modelo Java es cerrado a propósito.

## Alternativas consideradas

- **Detalles genéricos clave-valor:** permitiría añadir funciones sin tocar Java, pero perdería validación tipada y haría más frágil la reconstrucción y la interfaz.
- **Solo enum sin tabla `funcion`:** contradice el esquema existente y la posibilidad de consultar el catálogo.

## Consecuencias

- La asignación 9 de los datos de ejemplo (EMP-006 como CAJERO) necesita `Funcion` con código para reconstruirse correctamente; su fila de `detalle_cajero` ya existe en `03_datos.sql`.
- Un empleado sin funciones es un estado válido y se representa por ausencia de filas en `asignacion_funcion`.
