# Decisiones de diseño — Gasolinera MySQL · Fase 2

**Proyecto:** `AccesoADatos/RA2-JDBC/GasolineraMySQLFase2`
**Módulo:** Acceso a Datos · 2.º DAM · RA2-JDBC
**Estado:** decisiones cerradas; catálogo de historias y análisis previo documentados.
**Fecha:** 18/12/2026

> Este documento recoge **qué** se ha decidido, **por qué** y **para qué sirve**.
> Es la fuente que alimentará los ADR, el glosario y la memoria.
> Las decisiones marcadas como *pendientes* no bloquean el análisis, pero sí la implementación de esa parte.

---

## 1. Resumen

| # | Tema | Decisión |
|---|---|---|
| Q1 | Carpeta de trabajo | `GasolineraMySQLFase2`; `PracticaGasolineras` congelada |
| Q2 | Paquetes | Arquitectura por capas (11 paquetes) |
| Q3 | Persistencia | MySQL principal + CSV/JSON como "modo legado" |
| Q4 | Driver y librerías | Jars en `lib/`, sin Maven ni Gradle |
| Q5 | Reglas de negocio | Simples en MySQL; multipaso en servicios Java con transacción |
| Q6 | Reconstrucción O/R | Fábricas + mapa de identidad + `equals/hashCode` por id |
| Q7 | Historias de usuario | `docs/historias/`, un archivo por área, 85 HU (HU-01..HU-85), antes de implementar |
| Q8 | Documentación | Juego completo menos modelo, diccionario y reglas (van a la memoria) |
| Q9 | Extras (JUnit/Swing) | **Pendiente** |
| Q10 | Funciones y detalles | `enum TipoFuncion` + subclases; añadir `codigo` |
| Q11 | (= Q2) | — |
| Q12 | Granularidad DAOs | Híbrido: agregado para `Estacion` y `Venta`; por tabla el resto |
| Q12b | Forma de los DAOs | Solo clases concretas, sin interfaces |
| Q13 | (= Q6) | — |
| Q14 | Procedimiento almacenado | **Pendiente** (recomendado: reserva de número de ticket) |
| Q15 | Menú | 11 áreas con submenús y "0. Volver" |
| Q16 | BD de pruebas | Scripts sin `USE`, triggers de una sentencia, utilidad Java |
| Q16b | Reinicio de pruebas | `DROP`+`CREATE`+carga antes de cada clase |
| Q17 | Credenciales | `db.properties.example` + entorno; el real ignorado |
| Q18 | `Pago` / `PagoTienda` | Un `PagoDAO` con métodos tipados |
| Q19 | Commits | 6 commits (reparto A); se proponen cuando la parte esté terminada |
| Q20 | Auditoría IA | `AUDITORIA_IA_FASE2.md` nuevo; ODT de Fase 1 intacto |
| Q21 | (= Q9) | — |
| Q22 | Skill de análisis | `grilling` como equivalente de `grill-with-docs` |

---

## 2. Decisiones en detalle

### Q1 — Carpeta de trabajo

**Decisión.** Todo el desarrollo de Fase 2 se hace en `GasolineraMySQLFase2`.
`PracticaGasolineras` queda congelada: solo se consulta como referencia de la entrega anterior.

**Por qué.** El enunciado dice que el trabajo continúa sobre el proyecto actual, pero conservar la entrega de Fase 1 intacta permite comparar, volver atrás y demostrar la evolución. Modificar la copia congelada haría imposible justificar qué cambió.

**A qué ayuda.** A tener una referencia estable para `MEJORAS_FASE1.md`, para la memoria y para el profesor.

**Consecuencia.** `PracticaGasolineras` no se abre para escribir en ningún momento del proyecto.

---

### Q2 — Estructura de paquetes

**Decisión.** Las 36 clases actuales y las nuevas se organizan así:

| Paquete | Contenido |
|---|---|
| `gasolinera.modelo` | Dominio completo + `Validacion` + `enum` |
| `gasolinera.dao` | Contratos de persistencia (si se necesitan) |
| `gasolinera.dao.jdbc` | Implementaciones `...DAOJdbc` con SQL |
| `gasolinera.dao.mapeo` | Mapeadores fila→objeto y `MapaIdentidad` |
| `gasolinera.servicio` | Reglas de negocio y transacciones |
| `gasolinera.vista` | `Principal`, menús y consola |
| `gasolinera.config` | Conexión, configuración y cableado |
| `gasolinera.excepcion` | Excepciones propias |
| `gasolinera.util` | Utilidades sin dominio |
| `gasolinera.legado` | CSV/JSON de Fase 1 |
| `gasolinera.demo` | Demostraciones JDBC y de Fase 1 |

El dominio **no** se parte en subpaquetes.

**Por qué.** `STYLE.md:8` y `:20` decían "paquete por defecto" y "no añadir paquetes", pero:
1. El PDF §4 exige separar interfaz, lógica y persistencia.
2. Java **no permite** importar clases del paquete por defecto desde paquetes con nombre, así que sin mover las clases no hay capas posibles.
3. Partir el dominio obligaría a hacer públicos métodos hoy `package-private` (`asignarVenta`, `registrarDevolucion`, `registrarAcuerdo`, `asignarEstacion`), rompiendo la encapsulación de Fase 1.

**Alternativas descartadas.**
- Cuatro paquetes simples (`modelo`, `jdbc`, `vista`, `legado`): mezcla DAO, configuración y mapeo.
- Mantener el paquete por defecto: incumple el enunciado y hace imposible la separación.

**A qué ayuda.** Es la base de todo lo demás: sin paquetes no hay servicios, ni DAOs, ni pruebas aisladas. También hace evidente ante el evaluador la separación que pide el PDF.

**Consecuencia.** Hay que editar `STYLE.md` y justificarlo en un ADR. Es el primer cambio de código del proyecto (commit de refactor).

---

### Q3 — Persistencia principal y legado

**Decisión.**
- MySQL guarda **todo el negocio nuevo**: estaciones, personal, clientes, catálogo, proveedores, campañas, ventas, pagos de tienda, devoluciones, incidencias, historial de precios.
- CSV/JSON siguen funcionando en un submenú **"Modo legado"** con clientes y pagos de repostaje.
- No se migran automáticamente datos antiguos.
- El menú principal se organiza por áreas.

**Por qué.** El enunciado dice que la nueva persistencia **convive** con las anteriores y que se conservan sus funcionalidades e información. Sustituirlas incumpliría el requisito; mezclarlas al mismo nivel haría el menú incomprensible.

**A qué ayuda.** A demostrar que no se ha roto Fase 1 y a mantener el alcance de MySQL acotado a lo evaluable.

**Consecuencia.** `GestorArchivos`, `AlmacenamientoCSV`, `AlmacenamientoJSON`, `MigraCSVToJson` y `JsonSimple` pasan a `gasolinera.legado` sin cambios funcionales.

---

### Q4 — Driver y librerías

**Decisión.** `lib/mysql-connector-j-8.4.0.jar` y `lib/junit-platform-console-standalone-5.11.x.jar`, añadidos al `.iml`. Sin Maven ni Gradle.

**Por qué.** El proyecto es un módulo IntelliJ puro con `src/` en la raíz. Convertirlo a Maven obligaría a reestructurar a `src/main/java`, cambiar la configuración del IDE y añadir una herramienta que no aporta nada al objetivo (aprender JDBC).

**A qué ayuda.** A que el proyecto se abra y compile con doble clic en IntelliJ, sin depender de conexión a repositorios.

**Consecuencia.** Hay que decidir si los `.jar` se versionan en Git. Recomendación: sí, para que la entrega sea autocontenida, y documentarlo en el README.

---

### Q5 — Dónde se garantiza cada regla

**Decisión.**

| Tipo de regla | Dónde se garantiza |
|---|---|
| PK, FK, UNIQUE, CHECK, `NOT NULL` | MySQL |
| Historial de precio, no autosupervisión | Trigger / `CHECK` en MySQL |
| Multipaso o dependiente de estado persistido | Servicio Java con transacción y `SELECT ... FOR UPDATE` |

Reglas multipaso: estación con una ficha y al menos un surtidor, no borrar el último surtidor, proveedor/producto con al menos un acuerdo, ciclos de supervisión, solapes de funciones, suma de pagos = total, devoluciones acumuladas, empleado adscrito a la estación de la venta, modalidad inmutable, producto retirado no vendible, numeración de ticket atómica.

**Por qué.** El PDF exige "una sola implementación por regla" y documentar qué controla MySQL y qué Java. Duplicar una regla en `CHECK` y en el servicio crea dos fuentes de verdad que se desincronizan.

**A qué ayuda.** A que cada regla tenga un dueño claro y a poder defender en la memoria "esto lo impide la BD" o "esto lo impide el servicio, y por esto".

**Consecuencia.** La memoria llevará una tabla `regla → dónde se garantiza → cómo se comprueba → HU asociada`.

---

### Q6 — Reconstrucción de objetos persistidos

**Decisión.**
1. Fábricas o constructores de reconstrucción que aceptan id, precio aplicado, importe, estado y fechas **persistidas**.
2. `MapaIdentidad` por transacción, con clave `(clase, id)`.
3. `equals`/`hashCode` por id (si `id == null`, identidad de objeto).
4. Las validaciones de operaciones nuevas **no** se relajan.

**Por qué.** Hoy cargar un ticket antiguo corrompe datos:
- `LineaVenta` recalcula con el precio **actual** del producto.
- `Devolucion` recalcula el reintegro en vez de leerlo.
- `Venta` no admite estado ni total persistidos.
- `PagoTienda` se autoañade a la venta en el constructor.
- `Venta.java:25` compara estaciones por referencia.
- Sin `equals`, un join devuelve varias instancias del mismo producto.

**A qué ayuda.** A que los tickets históricos conserven el importe cobrado, que es el requisito funcional más delicado del paso a BD.

**Consecuencia.** Las clases de dominio ganan constructores estáticos (`reconstruir(...)`) o parámetros adicionales. Los constructores actuales se conservan para altas nuevas.

---

### Q7 — Catálogo de historias de usuario

**Decisión.** `docs/historias/` con un archivo por área:

`estaciones.md`, `personal.md`, `clientes.md`, `catalogo.md`, `campanas.md`, `ventas.md`, `devoluciones.md`, `incidencias.md`, `informes.md`, `demos-jdbc.md`, `legado.md`.

Cada historia: `HU-xx`, apartado de Fase 1, objetivo, condiciones, criterios de aceptación, situaciones a rechazar, opción de menú y clases/métodos previstos. Total 85 HU (`HU-01`..`HU-85`), distribuidas en las 11 áreas del menú; `docs/historias/README.md` actúa de índice y plantilla común.

**Por qué.** El PDF exige registrar en Git las historias **antes** de implementar, con alcance comparable al inventario de Copilot (69). Es el entregable con más peso y el que demuestra que el análisis se hizo.

**A qué ayuda.** A implementar por historias, a medir cobertura y a que la memoria sea un índice de lo hecho.

**Consecuencia.** El commit de historias va antes que cualquier DAO o servicio.

---

### Q8 — Documentación

**Decisión.** Se crean o actualizan:

- `GLOSSARY.md`
- `docs/adr/` (4 ADR: paquetes, MySQL vs Java, legado y punto de extensión de funciones)
- `MEJORAS_FASE1.md`
- `MEMORIA.md` (o `.html`)
- `docs/casos-uso/` (5 casos)
- `AUDITORIA_IA_FASE2.md`
- `README.md`, `CONTEXT.md`, `STYLE.md`, `AGENTS.md`

**No** se crean `MODELO_RELACIONAL.md`, `DICCIONARIO_DATOS.md` ni `REGLAS_NEGOCIO.md`.

**Por qué.** Esos tres documentos se propusieron en la ronda anterior, pero su contenido encaja en la memoria y evita mantener cinco fuentes que se contradicen. Además, `AccesoADatos/CONTEXT.md` los cita como existentes y **no existen**: hay que corregir esa afirmación.

**A qué ayuda.** A tener un paquete documental coherente y sin referencias falsas.

**Consecuencia.** `MEMORIA.md` incluye el capítulo de modelo de datos y la tabla de reglas (Q8b).

---

### Q10 — Modelo de funciones

**Decisión.** Mantener `enum TipoFuncion` (CAJERO, EXPENDEDOR, RESPONSABLE_TIENDA, JEFE_ESTACION) con sus subclases de detalle. Añadir `codigo` a `Funcion` y mapear `codigo → enum`. El detalle pasa a ser obligatorio (servicio o restricción).

**Por qué.** El tipo cerrado da validación fuerte por función y evita detalles incoherentes. La tabla `funcion` es abierta (tiene `codigo`), pero abrir el modelo Java a códigos arbitrarios obligaría a detalles genéricos clave-valor y perdería el tipado.

**A qué ayuda.** A reconstruir correctamente asignaciones como la 9 (EMP-006, `CAJERO`): la fila de `detalle_cajero` ya existe en `03_datos.sql`, pero `Funcion` necesita `codigo` para mapear el código de la tabla al enum y no confundir el tipo.

**Consecuencia.** El cuarto ADR documenta el punto de extensión: añadir una función nueva exige tocar código, enum y detalle, no solo insertar una fila.

---

### Q12 — Granularidad de los DAOs

**Decisión.** Modelo híbrido, ~16 DAOs:

- **Por agregado:** `EstacionDAO` (estación + configuración + surtidores), `VentaDAO` (venta + líneas).
- **Por tabla:** empleado, asignación, función, cliente, tarjeta, producto, proveedor, acuerdo, campaña, inscripción, incidencia, pago, devolución, historial de precio.

**Por qué.** Las dos reglas de grafo (estación con ficha y surtidor; venta con líneas) se entienden mejor junto a su agregado. Un DAO por tabla obligaría a reconstruir esos grafos en el servicio; un DAO por agregado para todo haría que `Producto` y `Proveedor` se disputaran `AcuerdoSuministro`.

**A qué ayuda.** A que el SQL de cada regla viva cerca de su entidad y no se duplique.

**Consecuencia.** `AcuerdoSuministroDAO` existe como DAO propio porque pertenece a dos agregados a la vez.

---

### Q12b — Forma de los DAOs

**Decisión.** Solo clases concretas en `gasolinera.dao.jdbc`. Sin interfaces.

**Por qué.** El usuario prioriza claridad y menos archivos. La interfaz no protege de errores SQL (eso lo hacen los tests de integración) y añade 16 archivos de ~10 líneas. El guardado en MySQL es idéntico en ambos casos: `vista → servicio → DAO → MySQL`.

**Alternativas descartadas.** Interfaz + `...DAOJdbc` (mejor para probar sin BD); concretas primero y extraer interfaz después (refactor a mitad de proyecto).

**A qué ayuda.** A que la capa de persistencia sea fácil de seguir.

**Consecuencia asumida.** Los tests de servicio necesitarán MySQL de pruebas levantado; no habrá dobles en memoria.

---

### Q15 — Menú

**Decisión.** Menú principal con 11 áreas y submenú en cada una, con "0. Volver":

1. Estaciones y surtidores
2. Personal y funciones
3. Clientes y tarjetas
4. Catálogo, proveedores y precios
5. Campañas
6. Ventas y cobros
7. Devoluciones
8. Incidencias
9. Informes y comprobaciones
10. Modo legado CSV/JSON
11. Demostraciones JDBC

Cada opción corresponde a una historia `HU-xx`.

**Por qué.** El PDF exige reproducir **cualquier** escenario de Fase 1 desde el menú, sin SQL a mano. Un menú plano de 85 opciones es ilegible; submenús solo en algunas áreas crean dos estilos de navegación.

**A qué ayuda.** A que la demo sea fluida y a que el evaluador localice cada escenario.

**Consecuencia.** `Principal` se sustituye por un menú modular y una clase `Consola` que valide la entrada (hoy `nextInt`/`nextDouble` rompen el bucle con texto).

---

### Q16 — Base de datos de pruebas

**Decisión.**
- Producción: `gasolinera_fase2`. Pruebas: `gasolinera_fase2_pruebas`.
- Los scripts **no** llevan `USE`; la BD se elige al conectar.
- Los triggers se reescriben sin `BEGIN ... END`:
  - autosupervisión → `CHECK (id_supervisor IS NULL OR id_supervisor <> id_empleado)`
  - historial de precio → `INSERT ... SELECT ... WHERE NOT (OLD.precio_venta <=> NEW.precio_venta)`
- `LectorScriptSQL` separa por `;`.
- `UtilidadBDPruebas.reiniciar()`: `DROP`+`CREATE`+carga.

**Por qué.** Los scripts actuales hacen `USE gasolinera_fase1` dentro del archivo: si Java los ejecuta, cambia la BD a mitad de ejecución. Y `DELIMITER` es una directiva del cliente `mysql`, no SQL: JDBC no la entiende y habría que escribir un parser con estados, que es donde aparecen los bugs.

**A qué ayuda.** A que la preparación de pruebas sea simple, repetible y explicable.

**Consecuencia.** Es una modificación de los scripts de Fase 1: se registra en `MEJORAS_FASE1.md`.

---

### Q16b — Reinicio de la BD de pruebas

**Decisión.** `DROP`+`CREATE`+carga antes de cada clase de prueba; dentro de la clase, datos propios con valores únicos.

**Por qué.** Las pruebas mutan la BD y muchas reglas dependen del estado (último surtidor, pagos acumulados, devoluciones). Sin reinicio, el resultado depende del orden de ejecución, que es justo lo que el PDF quiere evitar.

**A qué ayuda.** A poder ejecutar cualquier prueba sola y obtener el mismo resultado.

**Consecuencia.** Unos segundos de espera por clase; a cambio, cero falsos negativos por estado residual.

---

### Q17 — Credenciales

**Decisión.**
- `config/db.properties.example` versionado, con valores `CAMBIAR`.
- `config/db.properties` real, en `.gitignore`.
- Variables `GASOLINERA_DB_URL`, `GASOLINERA_DB_USER`, `GASOLINERA_DB_PASSWORD` y sus equivalentes `_PRUEBAS`, con prioridad sobre el archivo.
- Si falta un valor obligatorio: error claro, nunca credenciales por defecto.

**Por qué.** El README ya prohíbe guardar credenciales en el proyecto. El archivo de ejemplo permite arrancar en cualquier máquina; las variables permiten evaluar sin ficheros personales.

**A qué ayuda.** A que el proyecto sea portable y seguro.

**Consecuencia.** `.gitignore` gana una entrada para `db.properties`.

---

### Q18 — Pagos

**Decisión.** Un único `PagoDAO` con métodos tipados:

```java
int insertar(Pago pago);                    // REPOSTAJE
int insertar(PagoTienda pago);              // TIENDA
List<Pago> listarRepostajesPorCliente(int idCliente);
List<PagoTienda> listarPorVenta(int idVenta);
Optional<Pago> buscarRepostaje(int idPago);
```

El mapeador lee `tipo` y decide la clase.

**Por qué.** La tabla es única; separar en dos DAOs duplicaría conexión y SQL base. Una interfaz común es artificial porque los modelos usan tipos incompatibles (`LocalDate`/`double` frente a `LocalDateTime`/`BigDecimal`).

**A qué ayuda.** A mapear la tabla unificada sin inventar jerarquías.

**Consecuencia.** `Pago` necesita un constructor/fábrica con id nulo (hoy exige `id > 0`) y `PagoTienda` uno que no se autoañada a la venta.

---

### Q19 — Commits

**Decisión.** 6 commits (reparto A, confirmado en la Ronda 2). El usuario ejecuta Git; yo propongo mensaje y contenido **cuando la parte esté terminada**.

1. **Base documental y decisiones.** `docs/DECISIONES_DISENO_FASE2.md` (Q1–Q22 y Ronda 1), `STYLE.md` actualizado y `AccesoADatos/CONTEXT.md` corregido. Hecho.
2. **Historias y análisis previo.** 19 archivos nuevos (12 de `docs/historias/` con HU-01..HU-85, 4 ADR, `GLOSSARY.md`, `MEJORAS_FASE1.md`, `AUDITORIA_IA_FASE2.md`) y actualización de este documento con la Ronda 2. Solo documentación.
3. **Refactor y base de datos.** Paquetes de capas, reconstrucción del dominio (Q6), scripts SQL de Fase 2 corregidos y ampliados, `lib/` y configuración base.
4. **Configuración, conexión y DAOs JDBC.** `ConfiguracionBD`, `ConexionBD`, `LectorScriptSQL`, `UtilidadBDPruebas` y los DAOs concretos en `dao.jdbc` con sus mapeadores.
5. **Servicios, menú y legado.** Servicios transaccionales, menú de 11 áreas con todos los escenarios, modo legado CSV/JSON y correcciones funcionales.
6. **Pruebas, demos, memoria y cierre.** Pruebas de integración JUnit (según decisión Q9/Q21), demos JDBC, `MEMORIA.md`, 5 casos de uso y cierre de documentación/auditoría.

**Por qué.** Commits pequeños y compilables facilitan revisar, volver atrás y explicar la evolución. El usuario quiere controlar el ritmo y no recibir propuestas de commit de trabajo que aún no existe.

**A qué ayuda.** A que el historial de Git sea la prueba del proceso de trabajo, que es parte de la evaluación.

**Consecuencia.** No habrá commits "de golpe" al final; se pausa en cada hito y el alumno revisa y confirma. Q14 y Q9/Q21 siguen pendientes y solo bloquean las partes que dependen de ellas (HU-83 y el alcance de pruebas/demos).

---

### Q20 — Auditoría de IA

**Decisión.** Crear `AUDITORIA_IA_FASE2.md` con 3-5 intervenciones (petición, propuesta, decisión, verificación, clases/commit afectados). El `AUDITORIA_IA.odt` de Fase 1 queda intacto.

**Por qué.** El PDF §6 pide uso de IA revisable y recomienda Markdown/HTML, evitando ODT. Un `.md` se puede diffear en Git y enlazar desde la memoria.

**A qué ayuda.** A demostrar que la IA se usó con criterio y que hubo verificaciones, no solo generación.

**Consecuencia.** Al menos una intervención debe ser de diseño y otra de comprobación.

---

### Q22 — Skill de análisis

**Decisión.** Usar la skill local `grilling` como equivalente de `grill-with-docs` (Matt Pocock), dejando constancia en la auditoría.

**Por qué.** El PDF §2 exige empezar el análisis con esa skill; en este entorno solo existe `grilling`. Es un interrogatorio estructurado con el mismo propósito: detectar dudas, revisar decisiones e identificar escenarios.

**A qué ayuda.** A cumplir el requisito de proceso sin bloquear el arranque.

**Consecuencia.** La auditoría indicará explícitamente qué skill se usó y por qué.

---

## 3. Decisiones pendientes

### Q9 / Q21 — Extras: JUnit y Swing

- JUnit de integración: **1,5 puntos**. Es también la forma natural de demostrar reglas rechazadas sin ensuciar los datos de ejemplo.
- Swing: **1 punto**. Reutilizaría los mismos servicios; se decide cuando el núcleo esté cerrado.
- Recomendación: JUnit desde el principio; Swing al final si hay margen.

### Q14 — Procedimiento almacenado

Opciones y valoración:

| Candidato | Necesidad real | Duplica regla | Demuestra |
|---|---|---|---|
| `sp_reservar_numero_ticket` | Sí (contador hoy en RAM) | No | `OUT`, `FOR UPDATE`, rollback |
| `sp_cerrar_venta` | No | Sí | `SIGNAL`, `IN` |
| `sp_registrar_devolucion` | Sí, pero ya es Java | Sí, si no se mueve | Bloqueo, validación |

Recomendación: `sp_reservar_numero_ticket`.

---

## 4. Consecuencias transversales

### Archivos que hay que tocar al empezar

| Archivo | Cambio |
|---|---|
| `STYLE.md` | Quitar "paquete por defecto" y "no añadir paquetes"; documentar la estructura nueva |
| `AccesoADatos/CONTEXT.md` | Eliminar referencias a `MODELO_RELACIONAL.md`, `REGLAS_NEGOCIO.md`, `JDBC_FUTURO.md`; añadir `GasolineraMySQLFase2` |
| `GasolineraCSVyJSON/.gitignore` | Añadir `config/db.properties`; decidir sobre `lib/*.jar` |
| `README.md` | Requisitos JDBC, `lib/`, configuración, puesta en marcha |
| `CONTEXT.md` | Dejar de decir "todavía no hay JDBC" |
| `03_datos.sql` | Importes de devolución (líneas 120-125), empleado sin funciones, `detalle_cajero` de la asignación 9 |
| `04_comprobaciones.sql` | Reglas pendientes, resultados esperados, idempotencia |
| `01_esquema.sql` | Quitar `CREATE DATABASE`/`USE`; triggers sin `BEGIN/END` |

### Riesgos identificados

1. **Volumen.** 85 historias, 16 DAOs, 10 servicios, menú de 11 áreas. El orden de commits importa más que la velocidad.
2. **Reconstrucción.** Es el punto donde más fácil se corrompen datos; conviene resolverla (Q6) antes de escribir DAOs de venta.
3. **Duplicación de reglas.** Cada vez que se añada un `CHECK`, comprobar que el servicio no repite la misma validación.
4. **Legado.** Mover CSV/JSON a `legado` no debe cambiar su comportamiento; si se toca, se prueba con los ficheros existentes.
5. **Pruebas.** Sin reinicio por clase, los fallos por orden consumen tiempo de depuración.

---

## 5. Trazabilidad con el enunciado de Fase 2

| Requisito del PDF | Dónde se cumple |
|---|---|
| §1 Menú de terminal con todos los escenarios | Q15 |
| §2 Análisis previo con skill + historias en Git | Q7, Q22 |
| §2 CRUD JDBC y controles pendientes | Q5, Q12 |
| §2 Transacciones y devoluciones concurrentes | Q5, Q16b |
| §2 Registro de mejoras de Fase 1 | Q8, `MEJORAS_FASE1.md` |
| §3 Conexión, utilidad DDL, reconstrucción O/R | Q4, Q6, Q16 |
| §3 `PreparedStatement`/`ResultSet`/`try-with-resources` | Q12 |
| §3 `commit`/`rollback` | Q5 |
| §3 Procedimiento + `CallableStatement` | Q14 |
| §3 Triggers desde Java | Q5, Q16 |
| §4 Separación interfaz/lógica/persistencia | Q2, Q3 |
| §4 Una implementación por regla | Q5 |
| §5 Uso de IA revisable | Q20 |
| §6 Memoria + 5 casos de uso | Q8 |
| §7 Entrega por commit | Q19 |
| §8 Swing / JUnit | Q9 (pendiente) |

---

## 6. Ronda 1 de grilling (análisis del alcance)

Sesión de interrogatorio (skill `grilling` como equivalente de `grill-with-docs`)
para fijar el alcance del catálogo de HU.

| # | Pregunta | Decisión |
|---|---|---|
| G1 | Lista canónica de escenarios | **Todo el enunciado de Fase 1** (como manda el PDF de Fase 2). Lo ya validado en el dominio se conecta a MySQL y al menú; todo lo no programado entra como HU nueva. |
| G2 | Granularidad de historias | **Una HU por operación de menú** (~75-85 HU). Cada HU ligada a una opción y a su commit. |
| G3 | Situaciones a rechazar | **Dentro de cada HU** como criterios de aceptación. HU aparte solo para concurrencia, transacción y demos. |
| G4 | Alcance de `MEJORAS_FASE1.md` | **Todo lo que Fase 1 dejó mal o a medias**: datos, scripts, dominio y documentación falsa. JDBC, menú y servicios no entran. |

### Huecos detectados en el enunciado de Fase 1 (hechos)

- **Programado hoy:** validaciones en memoria del dominio (configuración única,
  último surtidor, número visible, autosupervisión y ciclos, solapes de función,
  cantidad según modalidad, importes, acumulado de devoluciones, pagos, tarjeta
  única, duplicados de acuerdo/inscripción). Nada persistido ni en menú salvo
  clientes y pagos (CSV/JSON).
- **Sin operación de terminal ni persistencia:** estaciones/surtidores, personal
  y funciones, tarjetas, productos, proveedores/acuerdos, campañas, ventas y
  cobros, devoluciones, incidencias, historial de precios.
- **Sin implementación ni en memoria:** eliminar acuerdo (último), bajas de
  empleado/cliente/estación/producto/campaña, anulación de venta (el enum existe,
  no hay método), reconstrucción desde BD, numeración atómica de ticket,
  inmutabilidad de modalidad y producto retirado no vendible, y los controles
  transaccionales (ciclos, solapes, último surtidor, suma de pagos, acumulados).
- **Pendientes declarados por el propio enunciado de Fase 1:** altas conjuntas,
  bajas del último elemento, ciclos, solapes y devoluciones acumuladas con
  concurrencia → trabajo de Fase 2.

### Commit 1 acordado (pausa)

Contenido: `docs/DECISIONES_DISENO_FASE2.md` (este documento),
`STYLE.md` actualizado (estructura de capas) y `AccesoADatos/CONTEXT.md`
corregido (quitar referencias a documentos inexistentes y añadir Fase 2).
Solo documentación; sin código. El commit lo ejecuta el usuario.

---

## 7. Ronda 2 de grilling (reglas ambiguas y cierre del catálogo)

Segunda ronda sobre las reglas y datos de Fase 1 que podían dar lugar a interpretaciones distintas. Las decisiones se aplican en las HUs, en `MEJORAS_FASE1.md` y en los commits 3 a 6; no modifican código ni SQL en el commit 2.

| # | Pregunta | Decisión |
|---|---|---|
| R2-1 | Estado `ANULADA` sin regla en el enunciado | **Eliminar** `ANULADA` de `Venta.EstadoVenta` y de `chk_venta_estado`. Los únicos estados son `ABIERTA` y `PAGADA`. |
| R2-2 | Redondeo de devoluciones parciales | Mantener redondeo monetario a **2 decimales `HALF_UP`** y **tope al importe pendiente** de la línea, para que varias devoluciones no reintegren más del importe original. |
| R2-3 | Política de bajas | Solo **`DELETE` físico** y únicamente sin dependencias. Los productos se **retiran** (no se borran) y las funciones se **finalizan** (no se borran). No se añaden columnas de baja lógica. |
| R2-4 | Correcciones y volumen de datos de ejemplo | Corregir importes de devolución: `id_linea 5` de `1.20` a `1.50` y `id_linea 6` de `0.12` a `1.00`. Añadir `EMP-007` sin funciones. Ampliar estaciones, proveedores, campañas y ventas a **al menos 5** registros cada una. |
| R2-5 | Detalles de función | Son **datos descriptivos** validados y visibles (límite, acreditación/caducidad, presupuesto, nivel); el enunciado no define rechazos operativos por sus valores y no se inventan reglas de rechazo. |
| R2-6 | Fecha de inscripción en campaña | No se restringe al periodo de la campaña; solo debe ser una fecha válida **no nula**. |
| R2-7 | Inmutabilidad de la modalidad de producto | Se garantiza en Java con las subclases `ProductoEnvasado`/`ProductoGranel` y un DAO que no actualiza `modalidad`, más la **FK compuesta `(id_producto, modalidad)`** en `linea_venta`. **No** se crea un trigger nuevo. |
| R2-8 | Referencia de ticket | Formato automático `serie-número` (por ejemplo `A-1001`); alinear los tickets de ejemplo y `siguiente_numero`. El mecanismo atómico de reserva queda pendiente de Q14 (recomendación: `sp_reservar_numero_ticket`). |

### Commit 2 acordado (pausa)

Contenido previsto: 19 archivos nuevos (12 de `docs/historias/`, 4 ADR, `GLOSSARY.md`, `MEJORAS_FASE1.md` y `AUDITORIA_IA_FASE2.md`) y la actualización de `docs/DECISIONES_DISENO_FASE2.md` con esta ronda y el plan de 6 commits. Solo documentación; sin cambios en Java, SQL, `README.md`, `CONTEXT.md`, `STYLE.md` ni `AGENTS.md`. El commit lo ejecuta el usuario con el mensaje propuesto:

`docs: historias de usuario, ADRs, glosario y análisis de Fase 1`
