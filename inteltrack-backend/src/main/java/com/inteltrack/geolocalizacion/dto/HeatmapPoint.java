package com.inteltrack.geolocalizacion.dto;

import lombok.Builder;

/**
 * Punto para visualización de mapa de calor.
 */
@Builder
public record HeatmapPoint(
        Double latitud,
        Double longitud,
        Double intensidad,     // 0.0 a 1.0
        Integer conteo,        // Número de eventos en este punto
        String etiqueta
) {}
