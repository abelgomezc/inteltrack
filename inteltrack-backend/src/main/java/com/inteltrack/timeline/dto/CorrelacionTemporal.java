package com.inteltrack.timeline.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Análisis de correlación temporal entre eventos de diferentes entidades.
 */
@Builder
public record CorrelacionTemporal(
        List<ParEventos> eventosCorrelacionados,
        Integer totalCorrelaciones,
        Double promedioDistanciaHoras,
        String patronDetectado,
        Double nivelCorrelacion  // 0.0 a 1.0
) {
    @Builder
    public record ParEventos(
            TimelineResponse evento1,
            TimelineResponse evento2,
            Long diferenciaMinutos,
            Double distanciaKm,
            String tipoCorrelacion  // SIMULTANEO, SECUENCIAL, CAUSAL
    ) {}
}
