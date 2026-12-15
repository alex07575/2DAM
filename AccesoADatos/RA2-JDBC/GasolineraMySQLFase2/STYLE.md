# Guía de estilo observada en el proyecto

Esta guía toma como referencia las clases de `src/`. Distingue las costumbres existentes de las recomendaciones para el código nuevo, para mantener un estilo accesible sin copiar errores técnicos.

## Estilo que ya se usa

- Los nombres y mensajes están principalmente en español: `Cliente`, `Pago`, `listarClientes`.
- En Fase 1 las clases estaban en el paquete por defecto y directamente dentro de `src/`. En Fase 2 el enunciado exige separar interfaz, lógica y persistencia, así que se organizan en paquetes por capas (ver «Estructura de paquetes de Fase 2»).
- Los atributos suelen ser privados y se exponen mediante getters.
- Las clases de dominio validan datos en sus constructores usando `IllegalArgumentException`.
- Se usan tipos y estructuras sencillos: `String`, `int`, `double`, `LocalDate`, `List` y `ArrayList`.
- `GestorArchivos` separa las operaciones de lectura y escritura de sus implementaciones CSV y JSON.
- Se usa `Path`, UTF-8 y `try-with-resources` para trabajar con archivos.
- La aplicación presenta un menú de consola y mensajes en español.

## Decisiones a evitar

- No lanzar `RuntimeException` genérica (`throw new RuntimeException(...)`). Para validaciones de dominio se debe usar `IllegalArgumentException` (u otras excepciones específicas).
- No mezclar lógica de archivos o SQL dentro de las clases del dominio.
- No añadir paquetes nuevos sin una razón de capa o responsabilidad que lo justifique. En Fase 2 el enunciado (§4) exige separar interfaz, lógica y persistencia; la estructura acordada está en «Estructura de paquetes de Fase 2».


## Recomendaciones para las clases nuevas

- Mantener nombres en español y elegir una responsabilidad clara por clase.
- Mantener los atributos privados, preferir campos inmutables y validar los valores al crear el objeto.
- Usar `BigDecimal` para importes/precios y `LocalDate` o `LocalDateTime` para fechas. `double` no representa exactamente muchos decimales y no conviene para dinero.
- Usar `enum` para conjuntos cerrados de estados o tipos y métodos del dominio que expresen acciones válidas.
- Mantener el dominio independiente de archivos, JDBC y SQL. La persistencia se añade en una capa separada.
- Declarar colecciones con la interfaz `List` y crear una implementación concreta como `ArrayList`.
- Usar cuatro espacios de sangría, `camelCase` en métodos/variables y `PascalCase` en clases/enums.
- Propagar errores de entrada/salida de forma explícita; no devolver un valor aparentemente válido cuando ha fallado la lectura.

## Limitaciones del código actual que no se deben repetir

El lector CSV usa `split(",")`, que no interpreta comas dentro de un campo entrecomillado. El escritor añade `;` al último dato, de modo que se contamina el valor leído. El JSON se construye y analiza manualmente y el envoltorio existente no es JSON estándar; también puede fallar con comillas en los datos.

Los formatos antiguos deben seguir siendo utilizables, pero el código nuevo debe evitar concatenar separadores a los datos y debe escribir JSON estándar. Los constructores de `Cliente` y `Pago` existentes se conservan para no romper los archivos históricos.

## Límite de Fase 1

Las clases de dominio validan datos y representan reglas locales. No abren conexiones ni ejecutan consultas: JDBC se incorporará en la fase siguiente. Las reglas que dependen de varias filas (por ejemplo, impedir ciclos de supervisión o validar la suma de pagos) requieren una transacción y lógica de servicio/base de datos.

## Estructura de paquetes de Fase 2

El enunciado de Fase 2 (§4) exige separar interfaz, lógica y persistencia, y Java no permite importar clases del paquete por defecto desde paquetes con nombre. Por eso las clases se organizan así (decisión Q2 en `docs/DECISIONES_DISENO_FASE2.md`):

| Paquete | Contenido |
|---|---|
| `gasolinera.modelo` | Dominio completo + `Validacion` + `enum` (sin subpaquetes, para conservar métodos package-private) |
| `gasolinera.dao` | Contratos de persistencia (si se necesitan) |
| `gasolinera.dao.jdbc` | Clases `...DAOJdbc` con SQL |
| `gasolinera.dao.mapeo` | Mapeadores fila→objeto y `MapaIdentidad` |
| `gasolinera.servicio` | Reglas de negocio y transacciones |
| `gasolinera.vista` | `Principal`, menús y consola |
| `gasolinera.config` | Conexión, configuración y cableado |
| `gasolinera.excepcion` | Excepciones propias |
| `gasolinera.util` | Utilidades sin dominio |
| `gasolinera.legado` | CSV/JSON de Fase 1 |
| `gasolinera.demo` | Demostraciones JDBC y de Fase 1 |
