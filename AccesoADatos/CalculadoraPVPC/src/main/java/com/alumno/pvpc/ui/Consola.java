package com.alumno.pvpc.ui;

import com.alumno.pvpc.model.DatosEntrada;
import com.alumno.pvpc.model.Factura;
import com.alumno.pvpc.service.ProveedorEsios;
import com.alumno.pvpc.util.Formatos;

import java.io.IOException;
import java.time.YearMonth;
import java.util.Scanner;

/**
 * Interfaz de consola: pide los datos y muestra el resultado.
 */
public final class Consola {

    private static final String VARIABLE_TOKEN = "ESIOS_TOKEN";

    private final Scanner scanner = new Scanner(System.in);

    public DatosEntrada pedirDatos() {
        imprimirCabecera();

        double kwh = leerDouble("KWh consumidos en el mes", 250);
        double precioKwh = leerPrecio();
        int dias = leerEntero("Dias del mes", 30);

        System.out.println();
        System.out.println("--- Termino de potencia (2.0TD) ---");
        double potenciaP1 = leerDouble("Potencia P1 contratada (kW)", 3.45);
        double potenciaP2 = leerDouble("Potencia P2 contratada (kW)", 3.45);
        double precioP1 = leerDouble("Precio P1 (EUR/kW/dia)", 0.1263);
        double precioP2 = leerDouble("Precio P2 (EUR/kW/dia)", 0.0336);

        System.out.println();
        System.out.println("--- Otros conceptos ---");
        double alquilerDia = leerDouble("Alquiler contador (EUR/dia)", 0.02663);
        double impuestoPct = leerDouble("Impuesto electrico (%)", 5.11269632);
        double ivaPct = leerDouble("IVA (%)", 21);

        return new DatosEntrada(
                kwh,
                precioKwh,
                dias,
                potenciaP1,
                potenciaP2,
                precioP1,
                precioP2,
                alquilerDia,
                impuestoPct,
                ivaPct
        );
    }

    public void mostrarFactura(Factura factura, DatosEntrada datos) {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("            DESGLOSE DE TU FACTURA");
        System.out.println("==============================================");
        System.out.printf(Formatos.ES, "Consumo .................. %8s kWh%n",
                Formatos.kwh(datos.kwh()));
        System.out.printf(Formatos.ES, "Precio PVPC usado ........ %8s EUR/kWh%n",
                Formatos.precioKwh(datos.precioKwh()));
        System.out.println("----------------------------------------------");
        System.out.printf(Formatos.ES, "Energia .................. %8s EUR%n",
                Formatos.dinero(factura.energia()));
        System.out.printf(Formatos.ES, "Potencia ................. %8s EUR%n",
                Formatos.dinero(factura.potencia()));
        System.out.printf(Formatos.ES, "Impuesto electrico (%5s%%) ... %8s EUR%n",
                Formatos.porcentaje(datos.impuestoElectricoPct()),
                Formatos.dinero(factura.impuestoElectrico()));
        System.out.printf(Formatos.ES, "Alquiler contador ........ %8s EUR%n",
                Formatos.dinero(factura.alquilerContador()));
        System.out.println("----------------------------------------------");
        System.out.printf(Formatos.ES, "BASE IMPONIBLE ........... %8s EUR%n",
                Formatos.dinero(factura.baseImponible()));
        System.out.printf(Formatos.ES, "IVA (%5s%%) ................ %8s EUR%n",
                Formatos.porcentaje(datos.ivaPct()),
                Formatos.dinero(factura.iva()));
        System.out.println("==============================================");
        System.out.printf(Formatos.ES, "TOTAL A PAGAR ............ %8s EUR%n",
                Formatos.dinero(factura.total()));
        System.out.println("==============================================");
        System.out.println();
        System.out.println("Importes orientativos. Revisa los tipos vigentes en tu factura.");
        System.out.println("Fuente del precio PVPC: ESIOS / Red Electrica, indicador 1001.");
    }

    private double leerPrecio() {
        System.out.print("Precio PVPC medio (EUR/kWh) [0,2000] o 'E' para ESIOS: ");
        String linea = scanner.nextLine().trim();

        if (linea.equalsIgnoreCase("E")) {
            return leerPrecioDesdeEsios();
        }
        if (linea.isEmpty()) {
            return 0.20;
        }

        try {
            return Double.parseDouble(linea.replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println(" Introduce un numero valido o 'E'.");
            return leerPrecio();
        }
    }

    private double leerPrecioDesdeEsios() {
        String guardado = System.getenv(VARIABLE_TOKEN);
        String etiqueta = (guardado == null || guardado.isBlank())
                ? "Token de ESIOS"
                : "Token de ESIOS (ENTER para usar " + VARIABLE_TOKEN + ")";
        String token = leerTexto(etiqueta, guardado);

        if (token == null || token.isBlank()) {
            System.out.println(" Introduce el token o define la variable " + VARIABLE_TOKEN + ".");
            return leerPrecio();
        }

        YearMonth mes = leerMes();

        try {
            double precio = new ProveedorEsios(token).precioMedioKwh(mes, 8741);
            System.out.printf(Formatos.ES, "Precio medio ESIOS para %s: %s EUR/kWh%n",
                    mes, Formatos.precioKwh(precio));
            return precio;
        } catch (IOException e) {
            System.out.println(" No se pudo descargar: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(" Descarga interrumpida.");
        }

        return leerPrecio();
    }

    private YearMonth leerMes() {
        int anio = leerEntero("Año", YearMonth.now().getYear());
        int mes = leerEntero("Mes", YearMonth.now().getMonthValue());
        try {
            return YearMonth.of(anio, mes);
        } catch (RuntimeException e) {
            System.out.println(" Mes no valido.");
            return leerMes();
        }
    }

    private String leerTexto(String mensaje, String valorDefecto) {
        System.out.print(mensaje + ": ");
        String linea = scanner.nextLine().trim();
        return linea.isEmpty() ? valorDefecto : linea;
    }

    private void imprimirCabecera() {
        System.out.println("==============================================");
        System.out.println("   CALCULADORA PVPC - FACTURA DE LA LUZ");
        System.out.println("==============================================");
        System.out.println("Pulsa ENTER para aceptar el valor entre [ ].");
        System.out.println();
    }

    private double leerDouble(String mensaje, double valorDefecto) {
        while (true) {
            System.out.print(mensaje + " ["
                    + Formatos.valorDefecto(valorDefecto) + "]: ");
            String linea = scanner.nextLine().trim();

            if (linea.isEmpty()) {
                return valorDefecto;
            }

            try {
                return Double.parseDouble(linea.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println(" Introduce un numero valido.");
            }
        }
    }

    private int leerEntero(String mensaje, int valorDefecto) {
        while (true) {
            System.out.print(mensaje + " [" + valorDefecto + "]: ");
            String linea = scanner.nextLine().trim();

            if (linea.isEmpty()) {
                return valorDefecto;
            }

            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println(" Introduce un numero entero valido.");
            }
        }
    }
}
