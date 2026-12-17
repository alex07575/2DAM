package com.alumno.pvpc.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * Obtiene los precios PVPC por hora del indicador 1001 de ESIOS.
 *
 * No usa librerías externas: hace una petición con HttpClient y extrae
 * los valores del JSON con expresiones regulares sencillas.
 *
 * ESIOS publica el precio en EUR/MWh; aquí se convierte a EUR/kWh.
 */
public final class ProveedorEsios {

    private static final URI INDICADOR_1001 =
            URI.create("https://api.esios.ree.es/indicators/1001");

    private static final Pattern OBJETO = Pattern.compile("\\{[^{}]*\\}");
    private static final Pattern VALOR =
            Pattern.compile("\"value\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
    private static final Pattern GEO =
            Pattern.compile("\"geo_id\"\\s*:\\s*(\\d+)");
    private static final Pattern FECHA =
            Pattern.compile("\"datetime\"\\s*:\\s*\"([^\"]+)\"");

    private final String token;

    public ProveedorEsios(String token) {
        this.token = token;
    }

    /**
     * Devuelve los precios en EUR/kWh entre dos fechas para una zona
     * (8741 = Península).
     */
    public Map<OffsetDateTime, Double> preciosPorHora(
            OffsetDateTime inicio, OffsetDateTime fin, int geoId)
            throws IOException, InterruptedException {

        String url = INDICADOR_1001
                + "?start_date=" + URLEncoder.encode(inicio.toString(), UTF_8)
                + "&end_date=" + URLEncoder.encode(fin.toString(), UTF_8)
                + "&geo_ids=" + geoId;

        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .header("Accept", "application/json; application/vnd.esios-api-v1+json")
                .header("Content-Type", "application/json")
                .header("x-api-key", token)
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> respuesta = cliente.send(
                peticion, HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() / 100 != 2) {
            throw new IOException("ESIOS devolvió " + respuesta.statusCode()
                    + ". Revisa el token y la fecha.");
        }

        return porHora(respuesta.body(), geoId);
    }

    private Map<OffsetDateTime, Double> porHora(String json, int geoId) throws IOException {
        Map<OffsetDateTime, Double> precios = new HashMap<>();

        Matcher objetos = OBJETO.matcher(json);
        while (objetos.find()) {
            String objeto = objetos.group();

            Matcher geo = GEO.matcher(objeto);
            Matcher valor = VALOR.matcher(objeto);
            Matcher fecha = FECHA.matcher(objeto);

            if (geo.find() && valor.find() && fecha.find()
                    && Integer.parseInt(geo.group(1)) == geoId) {

                OffsetDateTime hora = OffsetDateTime.parse(fecha.group(1))
                        .withOffsetSameInstant(ZoneOffset.UTC);
                double precioKwh = Double.parseDouble(valor.group(1)) / 1000.0;
                precios.put(hora, precioKwh);
            }
        }

        if (precios.isEmpty()) {
            throw new IOException("No hay precios ESIOS para geo_id " + geoId);
        }

        return precios;
    }
}
