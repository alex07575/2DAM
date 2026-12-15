# 🗺️ Mapa de `AccesoADatos` — 2DAM

> Un vistazo rápido para saber **qué hay aquí, para qué sirve y dónde está cada cosa**.

## ⚡ El repositorio en 30 segundos

Es el trabajo del módulo **Acceso a Datos** de 2º de DAM. 

**Idea clave:** las prácticas de gasolinera no son proyectos separados sin relación; son **versiones
sucesivas del mismo dominio** (`Cliente`, `Pago`, `Gasolinera`) ganando
complejidad. Si entiendes `gestionGasolinera`, entiendes la base de todas.
`CalculadoraPVPC` es una práctica independiente y `Ficheros binarios con Java` un curso paralelo.

---

## 🌳 Árbol de carpetas

```
AccesoADatos/
│
├── README.md                          # Solo el título del módulo
├── CONTEXT.md                         # 👈 ESTE MAPA
│
├── CalculadoraPVPC/                   # ⓪ Práctica aparte: factura de la luz (PVPC + IVA)
│   ├── src/main/java/com/alumno/pvpc/ # Main, model, service, ui, util
│   ├── src/test/                      # pruebas
│   ├── AGENTS.md + README.md
│   └── out/                           # .class compilados (artefacto)
│
├── RA1-Ficheros/                      # RA1 — persistencia en ficheros
│   ├── gestionGasolinera/             # ① CSV — el punto de partida
│   │   ├── src/                       # Principal, Gasolinera, Cliente, Pago,
│   │   │                              #  GestorArchivos, AlmacenamientoCSV
│   │   ├── datos/                     # clientes.csv, pagos.csv
│   │   ├── README.md
│   │   └── out/                       # .class compilados (artefacto)
│   │
│   ├── practica2-json/                # ② JSON — misma app, otro formato
│   │   ├── src/                       # + AlmacenamientoJSON, + MigraCSVToJson
│   │   ├── datos/  → datosJ/          # CSV de entrada → JSON de salida
│   │   ├── CAMBIOS.md + README.md
│   │   └── out/                       # .class compilados (artefacto)
│   │
│   └── Ficheros binarios con Java/    # ③ Curso guiado con Gradle: 8 tareas
│       ├── build.gradle.kts           # Java 21 + JUnit 6 + Gradle Wrapper
│       ├── gradlew / gradlew.bat
│       └── ficherosBinarios/
│           ├── 01_Bytes/              # bytes sin signo
│           ├── 02_InterpretarBytes/   # un byte, tres lecturas
│           ├── 03_Escribir/           # escribir binario
│           ├── 04_Leer/               # leer sin modificar
│           ├── 05_TextoYBytes/        # UTF-8
│           ├── 06_EscribirEstructurado/ # escribir registros
│           ├── 07_LeerEstructurado/   # recuperar registros
│           └── 08_ModificarBMP/       # Proyecto final: pintar un píxel
│               (cada tarea: task.md + src/Main.java + test/Tests.java)
│
└── RA2-JDBC/                          # RA2 — JDBC
    ├── practicaBD/gestionGasolinera/  # ④ SQLite — primera conexión JDBC
    │   ├── src/                       # Principal, Gasolinera, Cliente, Pago,
    │   │                              #  ConecSqlite, CreaSqlite
    │   ├── gasolinera.sqlite + sqlite/
    │   ├── *.jar                      # sqlite-jdbc 3.46.1.0 + slf4j 1.7.36
    │   ├── datos/                     # CSV originales (se conservan)
    │   └── README.md
    │
    ├── PracticaGasolineras/           # ⑤ copia congelada de Fase 1 (solo consulta)
    │   ├── GasolineraCSVyJSON/
    │   │   ├── src/                   # ~40 clases: dominio nuevo + CSV/JSON
    │   │   ├── sql/                   # 01_esquema → 02_triggers →
    │   │   │                          # 03_datos → 04_comprobaciones
    │   │   ├── datos/  → datosJ/      # CSV y JSON heredados
    │   │   └── out/                   # .class compilados (artefacto)
    │   ├── CONTEXT.md + README.md     # detalle de Fase 1
    │   ├── STYLE.md + AGENTS.md       # normas de estilo y de trabajo
    │   ├── Caso_practico_..._Fase_1.md
    │   └── CAMBIOS.md + AUDITORIA_IA.odt
    │
    └── GasolineraMySQLFase2/          # ⑥ ENTREGA ACTUAL — Fase 2
        ├── GasolineraCSVyJSON/
        │   ├── src/                   # 36 clases: dominio + CSV/JSON heredado
        │   ├── sql/                   # 01_esquema → 02_triggers →
        │   │                          # 03_datos → 04_comprobaciones
        │   ├── datos/  → datosJ/      # CSV y JSON heredados
        │   └── out/                   # .class compilados (artefacto)
        ├── docs/                      # decisiones de diseño, historias y casos de uso
        ├── CONTEXT.md + README.md     # detalle de esta práctica
        ├── STYLE.md + AGENTS.md       # normas de estilo y de trabajo
        ├── Caso_practico_..._Fase_1.md
        ├── Caso_practico_..._Fase_2.pdf
        ├── CAMBIOS.md + AUDITORIA_IA.odt
        └── out/                       # .class compilados (artefacto)
```

---

## 📊 Qué va en cada carpeta, en una frase

| # | Carpeta | En una frase | Archivos que mandan | Estado |
|:-:|---|---|---|---|
| ⓪ | `CalculadoraPVPC/` | Calculadora de consola que estima la factura mensual de la luz con PVPC e IVA incluido. | `CalculadoraFactura.java`, `ProveedorEsios.java` | ✅ Práctica aparte |
| ① | `RA1-Ficheros/gestionGasolinera/` | Alta de clientes y pagos guardados en CSV con un menú de consola. | `Principal.java`, `Gasolinera.java`, `GestorArchivos.java` | ✅ Funcional |
| ② | `RA1-Ficheros/practica2-json/` | Lo mismo, pero persistiendo en JSON y con migrador CSV→JSON. | `AlmacenamientoJSON.java`, `MigraCSVToJson.java` | ✅ Funcional |
| ③ | `RA1-Ficheros/Ficheros binarios con Java/` | Curso guiado con tests de bytes, texto, registros y un BMP. | `task.md` de cada tarea, `build.gradle.kts` | ✅ 8 tareas |
| ④ | `RA2-JDBC/practicaBD/gestionGasolinera/` | Aprende a abrir SQLite por JDBC y a leer metadatos del driver. | `ConecSqlite.java`, `CreaSqlite.java` | ✅ Funcional |
| ⑤ | `RA2-JDBC/PracticaGasolineras/` | Copia congelada de la entrega de Fase 1: modelo de tienda/estaciones + base MySQL de 23 tablas. | `01_esquema.sql`, `03_datos.sql`, `DemostracionFase1.java` | 🧊 Fase 1 congelada, solo consulta |
| ⑥ | `RA2-JDBC/GasolineraMySQLFase2/` | Entrega actual de Fase 2: añade persistencia JDBC y menú completo sobre la base de Fase 1. | `01_esquema.sql`, `docs/DECISIONES_DISENO_FASE2.md` | 🚧 Fase 2 en curso |
