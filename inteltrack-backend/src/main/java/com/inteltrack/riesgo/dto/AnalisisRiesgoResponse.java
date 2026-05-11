package com.inteltrack.riesgo.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Resultado completo del análisis de riesgo con métricas y visualizaciones.
 */
@Builder
public record AnalisisRiesgoResponse(
        PerfilRiesgoResponse perfil,
        List<ComponenteRiesgo> componentesRiesgo,
        GraficoRadar graficoRadar,
        TendenciaHistorica tendenciaHistorica,
        List<AlertaRiesgoResponse> alertasRecientes,
        RecomendacionesAccion recomendaciones,
        MetricasComparativas metricas
) {
    @Builder
    public record ComponenteRiesgo(
            String categoria,
            String nombre,
            Double puntuacion,
            Double pesoEnTotal,
            String descripcion,
            List<String> indicadores
    ) {}

    @Builder
    public record GraficoRadar(
            List<String> etiquetas,
            List<Double> valores,
            List<Double> valoresPromedio
    ) {}

    @Builder
    public record TendenciaHistorica(
            List<LocalDateTime> fechas,
            List<Double> puntuaciones,
            List<String> niveles,
            String tendenciaGeneral,
            Double cambioUltimos30Dias
    ) {}

    @Builder
    public record RecomendacionesAccion(
            String nivelPrioridad,
            List<Recomendacion> acciones,
            String resumenEjecutivo
    ) {}

    @Builder
    public record Recomendacion(
            String tipo,
            String titulo,
            String descripcion,
            String prioridad,
            String responsable
    ) {}

    @Builder
    public record MetricasComparativas(
            Double percentilPoblacion,
            Double promedioGrupoSimilar,
            Integer rankingRiesgo,
            Integer totalEnGrupo,
            String comparacionTexto
    ) {}
}
