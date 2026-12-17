package com.alumno.pvpc;

import com.alumno.pvpc.model.ConsumoHora;
import com.alumno.pvpc.model.DatosEntrada;
import com.alumno.pvpc.model.Factura;
import com.alumno.pvpc.service.CalculadoraFactura;
import com.alumno.pvpc.util.Formatos;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

/**
 * Prueba sencilla sin JUnit: se ejecuta como cualquier clase con main.
 */
public class TestCalculadoraFactura {

    public static void main(String[] args) {
        OffsetDateTime hora = OffsetDateTime.parse("2026-01-01T00:00:00+01:00");
        List<ConsumoHora> consumos = List.of(new ConsumoHora(hora, 250));
        Map<OffsetDateTime, Double> precios = Map.of(
                hora.withOffsetSameInstant(ZoneOffset.UTC), 0.20);

        DatosEntrada datos = new DatosEntrada(
                consumos,
                precios,
                30,
                3.45,
                3.45,
                0.1263,
                0.0336,
                0.02663,
                5.11269632,
                21
        );

        Factura factura = new CalculadoraFactura().calcular(datos);

        igual("Consumo total", factura.kwhTotal(), 250.00);
        igual("Energía", factura.energia(), 50.00);
        igual("Potencia", factura.potencia(), 16.55);
        igual("Impuesto eléctrico", factura.impuestoElectrico(), 3.40);
        igual("Alquiler contador", factura.alquilerContador(), 0.80);
        igual("Base imponible", factura.baseImponible(), 70.75);
        igual("IVA", factura.iva(), 14.86);
        igual("Total", factura.total(), 85.61);

        System.out.println("Todas las pruebas OK");
    }

    private static void igual(String concepto, double actual, double esperado) {
        if (Math.abs(actual - esperado) > 0.01) {
            throw new AssertionError(concepto + ": esperado "
                    + esperado + ", obtenido " + actual);
        }
        System.out.printf(Formatos.ES, "OK %-20s %s%n",
                concepto, Formatos.dinero(actual));
    }
}
