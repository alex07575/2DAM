# Auditoría de uso de IA — Fase 2

**Proyecto:** Gasolinera MySQL · Fase 2
**Registro:** Markdown versionado (se conserva `AUDITORIA_IA.odt` de Fase 1 sin modificar, Q20).
**Estado:** registro inicial del commit 2; se completará con las verificaciones de los commits 3 a 6.

## Criterio del registro

Se anotan las intervenciones de IA con impacto en decisiones o código. Para cada una se indica qué se pidió, qué se propuso, qué se aceptó o cambió, cómo se verificó y en qué archivos/commit quedó. La IA se usa como apoyo de análisis y mentoría; la responsabilidad de aceptar y entender cada propuesta es del alumno.

## Intervención 1 — Análisis de decisiones de diseño (Q1–Q22)

| Campo | Contenido |
|---|---|
| **Petición** | Analizar el repositorio de Fase 2, leer enunciados, `STYLE.md`, `AGENTS.md` y contexto, y plantear las decisiones de diseño y arquitectura antes de escribir código. |
| **Método** | Skill local `grilling` como equivalente de `grill-with-docs` (Q22), porque en el entorno no existía la skill original. Preguntas numeradas en rondas, con opciones y recomendación; decisión final del alumno. |
| **Propuesta de la IA** | Separar capas en 11 paquetes; MySQL principal y CSV/JSON como modo legado; reglas simples en MySQL y multipaso en servicios Java con transacción; reconstrucción O/R con fábricas y `MapaIdentidad`; DAOs concretos híbridos (agregado para estación y venta); menú de 11 áreas; scripts sin `USE` y triggers de una sentencia; credenciales por properties/entorno; auditoría en Markdown. |
| **Decisión del alumno** | Se aceptaron las propuestas con ajustes: crear 4.º ADR para el punto de extensión de funciones (Q10), mantener `enum TipoFuncion` y subclases de detalle, usar solo clases DAO concretas (sin interfaces), y posponer Q9/Q21 (extras) y Q14 (procedimiento). |
| **Verificación** | Contraste con el enunciado de Fase 1, el PDF de Fase 2 y el código real de Fase 1 (esquema de 23 tablas, 36 clases, triggers y scripts). Las conclusiones quedaron escritas en `docs/DECISIONES_DISENO_FASE2.md`. |
| **Archivos / commit** | `docs/DECISIONES_DISENO_FASE2.md`, `STYLE.md`, `AccesoADatos/CONTEXT.md` — commit 1. |

## Intervención 2 — Revisión de reglas ambiguas (Ronda 2)

| Campo | Contenido |
|---|---|
| **Petición** | Revisar las reglas y datos ambiguos de Fase 1 para fijar el alcance de las historias y evitar inventar requisitos. |
| **Detecciones de la IA** | Estado `ANULADA` sin regla en el enunciado; redondeo de devoluciones ya implementado con `HALF_UP` y tope; política de borrados no definida; dos importes de devolución incorrectos y tablas principales con menos de 5 filas; detalles de función sin uso operativo; fecha de inscripción sin restricción; modalidad protegida en Java y por FK compuesta; referencias de ticket incoherentes con la serie y `siguiente_numero`. |
| **Decisión del alumno** | R2-1 eliminar `ANULADA`; R2-2 mantener redondeo a 2 decimales con tope; R2-3 `DELETE` físico solo sin dependencias; R2-4 corregir datos y ampliar a 5; R2-5 detalles informativos; R2-6 no restringir fecha de inscripción; R2-7 Java + FK compuesta sin trigger nuevo; R2-8 referencia automática `serie-número` y datos alineados. |
| **Verificación** | Revisión directa de `Venta.java`, `LineaVenta.java`, `Devolucion.java`, `Producto.java`, `Empleado.java`, `AsignacionFuncion.java`, `Campania.java`, `01_esquema.sql`, `02_triggers.sql`, `03_datos.sql` y `04_comprobaciones.sql`. Las cifras y ubicaciones se contrastaron con el contenido de los archivos. |
| **Archivos / commit** | Se recogió en el catálogo de historias y en `MEJORAS_FASE1.md`; la actualización de `docs/DECISIONES_DISENO_FASE2.md` y la creación de la documentación corresponden al commit 2. |

## Intervención 3 — Catálogo de historias, ADRs y documentación base

| Campo | Contenido |
|---|---|
| **Petición** | Redactar el catálogo de historias de usuario por áreas, los ADRs, el glosario, el registro de mejoras de Fase 1 y esta auditoría, sin modificar todavía Java ni SQL. |
| **Propuesta de la IA** | 85 HU agrupadas en las 11 áreas del menú, cada una con enlace al enunciado, objetivo, condiciones, opción de menú, criterios de aceptación, rechazos, dueño de la regla y clases previstas; 4 ADRs (incluido el punto de extensión de funciones); glosario de dominio; `MEJORAS_FASE1.md` con 21 detecciones clasificadas; este registro inicial. |
| **Decisión del alumno** | Aprobado el contenido del commit 2 (19 archivos nuevos y 1 modificado) antes de pasar a modo ejecución; el alumno ejecuta Git. |
| **Verificación prevista** | Comprobar que las HU cubren todos los escenarios del enunciado de Fase 1 y los requisitos del PDF de Fase 2; que cada regla tiene un único dueño Q5; y que las detecciones de `MEJORAS_FASE1.md` se cierran en commits posteriores con evidencia. |
| **Archivos / commit** | `docs/historias/*`, `docs/adr/*`, `GLOSSARY.md`, `MEJORAS_FASE1.md`, `AUDITORIA_IA_FASE2.md`, `docs/DECISIONES_DISENO_FASE2.md` — commit 2. |

## Intervenciones previstas (commits 3 a 6)

Se añadirán aquí las intervenciones relevantes de implementación y verificación: refactor de paquetes y reconstrucción O/R (commit 3), DAOs y configuración JDBC (commit 4), servicios transaccionales y menú (commit 5), y pruebas de integración, demos y correcciones finales (commit 6). Cada una indicará qué se aceptó, qué se cambió y cómo se comprobó, sin presentar como verificado nada que no se haya ejecutado.
