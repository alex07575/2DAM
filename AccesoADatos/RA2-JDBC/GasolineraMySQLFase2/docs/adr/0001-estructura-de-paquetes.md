# ADR 0001 — Paquetes por capas y dominio sin subpaquetes

- **Estado:** aceptada
- **Fecha:** 2026-12-15
- **Decisión relacionada:** Q2

## Contexto

`STYLE.md` de Fase 1 decía «paquete por defecto» y «no añadir paquetes», pero el PDF de Fase 2 exige separar interfaz, lógica y persistencia. En Java no se pueden importar clases del paquete por defecto desde paquetes con nombre; además, el dominio de Fase 1 usa métodos `package-private` (`asignarVenta`, `registrarDevolucion`, `registrarAcuerdo`, `asignarEstacion`) para mantener la encapsulación.

## Decisión

Organizar todo el proyecto en 11 paquetes por capa:

`gasolinera.modelo`, `gasolinera.dao`, `gasolinera.dao.jdbc`, `gasolinera.dao.mapeo`, `gasolinera.servicio`, `gasolinera.vista`, `gasolinera.config`, `gasolinera.excepcion`, `gasolinera.util`, `gasolinera.legado` y `gasolinera.demo`.

El dominio completo, `Validacion` y los enums permanecen juntos en `gasolinera.modelo`, sin subpaquetes. Los DAOs son clases concretas en `gasolinera.dao.jdbc` (Q12b); no se crean interfaces DAO.

## Alternativas consideradas

1. **Cuatro paquetes simples** (`modelo`, `jdbc`, `vista`, `legado`): mezclaba configuración, mapeo, DAO y excepciones en `jdbc`.
2. **Mantener el paquete por defecto**: incumple la separación exigida y bloquea la creación de capas.
3. **Subpaquetes dentro del dominio** (`modelo.personal`, `modelo.catalogo`...): obligaría a hacer públicos métodos que hoy son `package-private`, rompiendo la encapsulación lograda en Fase 1.

## Consecuencias

- Hay que mover las 36 clases actuales antes de escribir DAOs.
- `STYLE.md` se actualizó en el commit 1 para reflejar esta estructura.
- Los errores de contexto se documentan en `docs/DECISIONES_DISENO_FASE2.md` y en `MEJORAS_FASE1.md`.
