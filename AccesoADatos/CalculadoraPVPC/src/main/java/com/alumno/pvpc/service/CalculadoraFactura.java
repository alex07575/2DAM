package com.alumno.pvpc.service;

import com.alumno.pvpc.model.ConsumoHora;
import com.alumno.pvpc.model.DatosEntrada;
import com.alumno.pvpc.model.Factura;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Aplica las fórmulas de la factura PVPC.
 */
public final class CalculadoraFactura {

    public Factura calcular(DatosEntrada datos) {
        double kwhTotal = 0.0;
        double energia = 0.0;

        for (ConsumoHora consumo : datos.consumos()) {
            OffsetDateTime clave = consumo.fechaHora().withOffsetSameInstant(ZoneOffset.UTC);
            Double precioKwh = datos.preciosHora().get(clave);

            if (precioKwh == null) {
                throw new IllegalStateException(
                        "No hay precio PVPC para " + consumo.fechaHora());
            }

            kwhTotal += consumo.consumoKwh();
            energia += consumo.consumoKwh() * precioKwh;
        }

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
                kwhTotal,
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
