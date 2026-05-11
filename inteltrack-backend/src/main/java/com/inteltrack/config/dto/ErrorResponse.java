package com.inteltrack.config.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO estandar para respuestas de error del API.
 */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String codigo,
        String mensaje,
        LocalDateTime timestamp,
        String ruta,
        Map<String, String> erroresValidacion,
        Map<Integer, String> erroresPorFila
) {

    public static ErrorResponse of(String codigo, String mensaje, String ruta) {
        return ErrorResponse.builder()
                .codigo(codigo)
                .mensaje(mensaje)
                .timestamp(LocalDateTime.now())
                .ruta(ruta)
                .build();
    }

    public static ErrorResponse ofValidacion(String mensaje, String ruta, Map<String, String> errores) {
        return ErrorResponse.builder()
                .codigo("ERROR_VALIDACION")
                .mensaje(mensaje)
                .timestamp(LocalDateTime.now())
                .ruta(ruta)
                .erroresValidacion(errores)
                .build();
    }
}
