package com.inteltrack.geolocalizacion.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Representa una ruta de movimiento de una persona o vehículo.
 */
@Builder
public record RutaMovimiento(
        Long idEntidad,
        String tipoEntidad,         // "persona" o "vehiculo"
        String nombreEntidad,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        List<PuntoRuta> puntos,
        Double distanciaTotalKm,
        Long duracionMinutos,
        Double velocidadPromedioKmh,
        Integer totalParadas,
        List<String> ciudadesVisitadas
) {
    @Builder
    public record PuntoRuta(
            Double latitud,
            Double longitud,
            LocalDateTime timestamp,
            String nombreLugar,
            Integer ordenSecuencia,
            Long tiempoDetenidoMinutos
    ) {}
}
