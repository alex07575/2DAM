package com.alumno.pvpc.ui;

import com.alumno.pvpc.model.ConsumoHora;
import com.alumno.pvpc.model.DatosEntrada;
import com.alumno.pvpc.model.Factura;
import com.alumno.pvpc.service.LectorConsumo;
import com.alumno.pvpc.service.ProveedorEsios;
import com.alumno.pvpc.util.Formatos;

import java.io.IOException;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Interfaz de consola: pide los datos y muestra el resultado.
 */
public final class Consola {

    private static final String VARIABLE_TOKEN = "ESIOS_TOKEN";
    private static final String CSV_POR_DEFECTO = "consumo-ejemplo-enero-2026.csv";

    private final Scanner scanner = new Scanner(System.in);
    private final LectorConsumo lectorConsumo = new LectorConsumo();

    public DatosEntrada pedirDatos() {
        imprimirCabecera();

        List<ConsumoHora> consumos = pedirConsumosCsv();
        Map<OffsetDateTime, Double> preciosHora = pedirPreciosHora(consumos);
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
                consumos,
                preciosHora,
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
        double precioMedio = factura.kwhTotal() == 0
                ? 0
                : factura.energia() / factura.kwhTotal();

        System.out.println();
        System.out.println("==============================================");
        System.out.println("            DESGLOSE DE TU FACTURA");
        System.out.println("==============================================");
        System.out.printf(Formatos.ES, "Consumo .................. %8s kWh%n",
                Formatos.kwh(factura.kwhTotal()));
        System.out.printf(Formatos.ES, "Precio PVPC medio ........ %8s EUR/kWh%n",
                Formatos.precioKwh(precioMedio));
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

    private List<ConsumoHora> pedirConsumosCsv() {
        while (true) {
            System.out.print("Nombre o ruta del CSV de consumo [" + CSV_POR_DEFECTO + "]: ");
            String nombre = scanner.nextLine().trim();

            if (nombre.isEmpty()) {
                nombre = CSV_POR_DEFECTO;
            }

            try {
                List<ConsumoHora> consumos = lectorConsumo.leerConsumos(Path.of(nombre));
                double total = consumos.stream()
                        .mapToDouble(ConsumoHora::consumoKwh)
                        .sum();

                System.out.printf(Formatos.ES,
                        "Consumo total cargado: %s kWh (%d horas, del %s al %s)%n",
                        Formatos.kwh(total),
                        consumos.size(),
                        consumos.get(0).fechaHora(),
                        consumos.get(consumos.size() - 1).fechaHora());
                return consumos;
            } catch (IOException e) {
                System.out.println(" No se pudo leer '" + nombre + "': " + e.getMessage());
            }
        }
    }

    private Map<OffsetDateTime, Double> pedirPreciosHora(List<ConsumoHora> consumos) {
        while (true) {
            System.out.print("Precio PVPC medio (EUR/kWh) [0,2000] o 'E' para ESIOS: ");
            String linea = scanner.nextLine().trim();

            if (linea.equalsIgnoreCase("E")) {
                Map<OffsetDateTime, Double> precios = leerPreciosDesdeEsios(consumos);
                if (precios != null) {
                    return precios;
                }
                continue;
            }

            double precio;
            if (linea.isEmpty()) {
                precio = 0.20;
            } else {
                try {
                    precio = Double.parseDouble(linea.replace(',', '.'));
                } catch (NumberFormatException e) {
                    System.out.println(" Introduce un numero valido o 'E'.");
                    continue;
                }
            }

            return preciosConstantes(consumos, precio);
        }
    }

    private Map<OffsetDateTime, Double> preciosConstantes(
            List<ConsumoHora> consumos, double precioKwh) {
        Map<OffsetDateTime, Double> precios = new HashMap<>();

        for (ConsumoHora consumo : consumos) {
            precios.put(consumo.fechaHora().withOffsetSameInstant(ZoneOffset.UTC), precioKwh);
        }

        return precios;
    }

    private Map<OffsetDateTime, Double> leerPreciosDesdeEsios(List<ConsumoHora> consumos) {
        String token = System.getenv(VARIABLE_TOKEN);

        if (token == null || token.isBlank()) {
            System.out.println(" Define la variable de entorno " + VARIABLE_TOKEN + ".");
            return null;
        }

        OffsetDateTime inicio = consumos.get(0).fechaHora();
        OffsetDateTime fin = consumos.get(consumos.size() - 1).fechaHora();

        try {
            Map<OffsetDateTime, Double> precios =
                    new ProveedorEsios(token).preciosPorHora(inicio, fin, 8741);

            System.out.printf(Formatos.ES,
                    "Precios ESIOS cargados para %d horas (del %s al %s).%n",
                    precios.size(), inicio, fin);
            return precios;
        } catch (IOException e) {
            System.out.println(" No se pudo descargar: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(" Descarga interrumpida.");
        }

        return null;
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
