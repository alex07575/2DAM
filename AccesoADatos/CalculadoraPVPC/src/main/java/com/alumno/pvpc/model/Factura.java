package com.alumno.pvpc.model;

/**
 * Resultado del cálculo de la factura.
 */
public record Factura(
        double kwhTotal,
        double energia,
        double potencia,
        double impuestoElectrico,
        double alquilerContador,
        double baseImponible,
        double iva,
        double total
) {
}
