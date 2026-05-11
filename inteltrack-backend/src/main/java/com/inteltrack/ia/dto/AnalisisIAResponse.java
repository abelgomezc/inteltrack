package com.inteltrack.ia.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Respuesta genérica de análisis de IA.
 */
@Builder
public record AnalisisIAResponse(
        String tipoAnalisis,
        String contenido,
        LocalDateTime fechaAnalisis,
        Integer tiempoProcesamiento,
        String modeloUtilizado,
        MetadataAnalisis metadata
) {
    @Builder
    public record MetadataAnalisis(
            Integer tokensUtilizados,
            Double confianza,
            String estadoProcesamiento,
            List<String> advertencias
    ) {}
}
