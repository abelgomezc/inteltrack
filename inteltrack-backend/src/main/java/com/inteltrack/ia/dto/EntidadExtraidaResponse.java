package com.inteltrack.ia.dto;

import lombok.Builder;

import java.util.List;

/**
 * Respuesta de extracción de entidades de texto.
 */
@Builder
public record EntidadExtraidaResponse(
        List<Entidad> personas,
        List<Entidad> organizaciones,
        List<Entidad> lugares,
        List<Entidad> fechas,
        List<Entidad> vehiculos,
        List<Entidad> comunicaciones,
        List<Entidad> documentos,
        List<Entidad> montos,
        Integer totalEntidades,
        String textoOriginal
) {
    @Builder
    public record Entidad(
            String tipo,
            String valor,
            String contexto,
            String nivelConfianza,
            Integer posicionInicio,
            Integer posicionFin
    ) {}
}
