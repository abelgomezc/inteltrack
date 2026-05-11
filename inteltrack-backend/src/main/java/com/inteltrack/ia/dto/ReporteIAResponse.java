package com.inteltrack.ia.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reporte de inteligencia generado por IA.
 */
@Builder
public record ReporteIAResponse(
        String titulo,
        String clasificacion,
        LocalDateTime fechaGeneracion,
        String resumenEjecutivo,
        List<SeccionReporte> secciones,
        EvaluacionAmenaza evaluacionAmenaza,
        List<Recomendacion> recomendaciones,
        List<String> fuentesConsultadas,
        String analistaResponsable
) {
    @Builder
    public record SeccionReporte(
            String titulo,
            String contenido,
            Integer orden
    ) {}

    @Builder
    public record EvaluacionAmenaza(
            String nivelRiesgo,
            String justificacion,
            List<String> factoresRiesgo,
            Double probabilidadOcurrencia
    ) {}

    @Builder
    public record Recomendacion(
            String titulo,
            String descripcion,
            String prioridad,
            String responsableSugerido
    ) {}
}
