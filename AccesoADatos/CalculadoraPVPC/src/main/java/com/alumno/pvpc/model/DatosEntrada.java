package com.alumno.pvpc.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * Datos que introduce el usuario para calcular la factura.
 */
public record DatosEntrada(
        List<ConsumoHora> consumos,
        Map<OffsetDateTime, Double> preciosHora,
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
