package com.alumno.pvpc.model;

/**
 * Datos que introduce el usuario para calcular la factura.
 */
public record DatosEntrada(
        double kwh,
        double precioKwh,
        int dias,
        double potenciaP1Kw,
        double potenciaP2Kw,
        double precioP1KwDia,
        double precioP2KwDia,
        double alquilerContadorDia,
        double impuestoElectricoPct,
        double ivaPct
) {
}
