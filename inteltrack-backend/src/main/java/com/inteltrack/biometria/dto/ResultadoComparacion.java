package com.inteltrack.biometria.dto;

import lombok.Builder;

import java.math.BigDecimal;

/**
 * DTO para resultado de comparación biométrica.
 */
@Builder
public record ResultadoComparacion(
        Long idMuestra,
        String codigoMuestra,
        Long idPersona,
        String nombrePersona,
        String cedula,
        Integer lociCoincidentes,
        Integer totalLoci,
        BigDecimal porcentajeCoincidencia,
        String nivelCoincidencia,
        Boolean esCoincidencia,
        String algoritmo,
        Integer tiempoProcesoMs
) {}
