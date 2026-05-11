package com.inteltrack.geolocalizacion.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Resultado de análisis de proximidad entre personas/vehículos.
 * Detecta encuentros y coincidencias espaciotemporales.
 */
@Builder
public record AnalisisProximidad(
        Long idEntidad1,
        String nombreEntidad1,
        String tipoEntidad1,
        Long idEntidad2,
        String nombreEntidad2,
        String tipoEntidad2,
        List<Encuentro> encuentros,
        Integer totalEncuentros,
        Double distanciaPromedioMetros,
        String patronDetectado,
        Double nivelSospecha         // 0.0 a 1.0
) {
    @Builder
    public record Encuentro(
            LocalDateTime fechaHora,
            Double latitud,
            Double longitud,
            String nombreLugar,
            Double distanciaMetros,
            Long duracionMinutos,
            String descripcion
    ) {}
}
