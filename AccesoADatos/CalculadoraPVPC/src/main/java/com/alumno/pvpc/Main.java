package com.alumno.pvpc;

import com.alumno.pvpc.model.DatosEntrada;
import com.alumno.pvpc.model.Factura;
import com.alumno.pvpc.service.CalculadoraFactura;
import com.alumno.pvpc.ui.Consola;

/**
 * Punto de entrada de la calculadora PVPC.
 */
public class Main {

    public static void main(String[] args) {
        Consola consola = new Consola();

        DatosEntrada datos = consola.pedirDatos();
        Factura factura = new CalculadoraFactura().calcular(datos);

        consola.mostrarFactura(factura, datos);
    }
}
