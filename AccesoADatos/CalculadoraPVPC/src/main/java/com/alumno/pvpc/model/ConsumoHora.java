package com.alumno.pvpc.model;

import java.time.OffsetDateTime;

public record ConsumoHora(
        OffsetDateTime fechaHora,
        double consumoKwh
) {
}
