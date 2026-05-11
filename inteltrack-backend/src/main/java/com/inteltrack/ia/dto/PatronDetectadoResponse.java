package com.inteltrack.ia.dto;

import lombok.Builder;

import java.util.List;
import java.util.Map;

/**
 * Patrones detectados por análisis de IA.
 */
@Builder
public record PatronDetectadoResponse(
        List<Patron> patronesTemporales,
        List<Patron> patronesGeograficos,
        List<Patron> patronesComportamiento,
        List<Correlacion> correlaciones,
        List<Anomalia> anomalias,
        List<Prediccion> predicciones,
        ResumenPatrones resumen
) {
    @Builder
    public record Patron(
            String tipo,
            String descripcion,
            String nivelConfianza,
            List<String> eventosRelacionados,
            Map<String, Object> detalles
    ) {}

    @Builder
    public record Correlacion(
            String evento1,
            String evento2,
            String tipoCorrelacion,
            Double fuerzaCorrelacion,
            String explicacion
    ) {}

    @Builder
    public record Anomalia(
            String tipo,
            String descripcion,
            String severidad,
            String eventoRelacionado
    ) {}

    @Builder
    public record Prediccion(
            String descripcion,
            Double probabilidad,
            String ventanaTemporal,
            String basePrediccion
    ) {}

    @Builder
    public record ResumenPatrones(
            Integer totalPatrones,
            Integer totalAnomalias,
            String patronDominante,
            String recomendacionPrincipal
    ) {}
}
