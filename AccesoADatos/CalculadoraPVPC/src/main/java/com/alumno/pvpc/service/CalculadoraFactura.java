package com.alumno.pvpc.service;

import com.alumno.pvpc.model.DatosEntrada;
import com.alumno.pvpc.model.Factura;

/**
 * Aplica las fórmulas de la factura PVPC.
 */
public final class CalculadoraFactura {

    public Factura calcular(DatosEntrada datos) {
        double energia = datos.kwh() * datos.precioKwh();

        double potencia =
                (datos.potenciaP1Kw() * datos.dias() * datos.precioP1KwDia())
                + (datos.potenciaP2Kw() * datos.dias() * datos.precioP2KwDia());

        double impuestoElectrico =
                (energia + potencia) * datos.impuestoElectricoPct() / 100.0;

        double alquilerContador =
                datos.alquilerContadorDia() * datos.dias();

        double baseImponible =
                energia + potencia + impuestoElectrico + alquilerContador;

        double iva = baseImponible * datos.ivaPct() / 100.0;
        double total = baseImponible + iva;

        return new Factura(
                energia,
                potencia,
                impuestoElectrico,
                alquilerContador,
                baseImponible,
                iva,
                total
        );
    }
}
