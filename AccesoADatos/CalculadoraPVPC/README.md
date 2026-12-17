# Calculadora PVPC sencilla

Calculadora de consola en Java que estima la factura mensual de la luz con PVPC e IVA incluido.

## Estructura del proyecto

```text
CalculadoraPVPC/
├── CalculadoraPVPC.iml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/alumno/pvpc/
    │           ├── Main.java                    // Punto de entrada
    │           ├── model/
    │           │   ├── ConsumoHora.java         // Una hora de consumo del CSV
    │           │   ├── DatosEntrada.java        // Lo que introduce el usuario
    │           │   └── Factura.java             // Resultado calculado
    │           ├── service/
    │           │   ├── CalculadoraFactura.java  // Fórmulas de la factura
    │           │   ├── LectorConsumo.java       // Lee el CSV de consumo
    │           │   └── ProveedorEsios.java      // Precios por hora desde ESIOS 1001
    │           ├── ui/
    │           │   └── Consola.java             // Pedir datos y mostrar resultado
    │           └── util/
    │               └── Formatos.java            // Formato de importes en español
    └── test/
        └── java/
            └── com/alumno/pvpc/
                └── TestCalculadoraFactura.java  // Prueba sin JUnit
```

## Cómo abrirlo en IntelliJ

1. `File > Open` y selecciona la carpeta `CalculadoraPVPC`.
2. IntelliJ detectará `CalculadoraPVPC.iml`.
3. Usa JDK 17 o superior.
4. En el desplegable de ejecución arriba a la derecha verás dos configuraciones ya creadas:
   - `Main` → ejecuta la calculadora.
   - `TestCalculadoraFactura` → comprueba las fórmulas.
5. Si no aparecen, haz `File > Reload All from Disk` y vuelve a mirar el desplegable.

También puedes ejecutar a mano haciendo clic derecho en `Main.java` → `Run 'Main.main()'`.

No necesita Maven ni librerías externas.

## Uso

Te pregunta el CSV de consumo y los datos de la factura, y muestra el desglose:
energía, potencia, impuesto eléctrico, alquiler del contador, base imponible,
IVA y **total a pagar**. Las fechas se toman del propio CSV, no se piden por pantalla.

En el precio PVPC tienes dos opciones:

- Escribir el precio medio directamente.
- Escribir `E` para descargar de ESIOS los precios hora a hora entre la primera y la última fecha del CSV. El token se lee automáticamente de la variable de entorno `ESIOS_TOKEN`.

### Configurar el token sin escribirlo en el código

En PowerShell, para la sesión actual:

```powershell
$env:ESIOS_TOKEN="TU_TOKEN"
```

Para dejarlo fijo en Windows:

```powershell
setx ESIOS_TOKEN "TU_TOKEN"
```

Cierra y vuelve a abrir IntelliJ para que coja la variable.

En IntelliJ también puedes ponerlo solo para este proyecto:

```text
Run > Edit Configurations... > Main > Environment variables > +
```

y añadir:

```text
ESIOS_TOKEN=TU_TOKEN
```

Para ESIOS se usa el indicador **1001** (`PVPC T. 2.0TD`), zona **8741 Península**.
ESIOS publica el precio en **€/MWh** y se convierte a **€/kWh** dividiendo entre 1000.

```text
precio en €/kWh = valor ESIOS / 1000
```

Ejemplo: `223,51 €/MWh` son `0,22351 €/kWh`.

## Cálculo

```text
Energía             = kWh × precio PVPC
Potencia            = P1_kW × días × precioP1 + P2_kW × días × precioP2
Impuesto eléctrico  = (Energía + Potencia) × % impuesto
Alquiler contador   = días × €/día
Base imponible      = Energía + Potencia + Impuesto + Alquiler
IVA                 = Base imponible × % IVA
TOTAL               = Base imponible + IVA
```

> Los valores por defecto son orientativos. Usa los que aparecen en tu factura o los vigentes en tu zona.
