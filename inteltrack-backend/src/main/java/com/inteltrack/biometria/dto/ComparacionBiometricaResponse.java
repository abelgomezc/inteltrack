package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.ComparacionBiometrica;
import com.inteltrack.biometria.entity.TipoBiometria;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuestas con información de comparación biométrica.
 */
@Builder
public record ComparacionBiometricaResponse(
        Long id,
        TipoBiometria tipoBiometria,
        Long idMuestra1,
        Long idMuestra2,
        BigDecimal porcentajeCoincidencia,
        Boolean esCoincidencia,
        BigDecimal umbralUtilizado,
        String algoritmo,
        LocalDateTime fechaComparacion,
        String realizadoPor,
        Integer tiempoProcesoMs,
        String notas,
        Boolean validado,
        String validadoPor,
        LocalDateTime fechaValidacion,
        LocalDateTime fechaCreacion
) {
    public static ComparacionBiometricaResponse fromEntity(ComparacionBiometrica comparacion) {
        return ComparacionBiometricaResponse.builder()
                .id(comparacion.getId())
                .tipoBiometria(comparacion.getTipoBiometria())
                .idMuestra1(comparacion.getIdMuestra1())
                .idMuestra2(comparacion.getIdMuestra2())
                .porcentajeCoincidencia(comparacion.getPorcentajeCoincidencia())
                .esCoincidencia(comparacion.getEsCoincidencia())
                .umbralUtilizado(comparacion.getUmbralUtilizado())
                .algoritmo(comparacion.getAlgoritmo())
                .fechaComparacion(comparacion.getFechaComparacion())
                .realizadoPor(comparacion.getRealizadoPor())
                .tiempoProcesoMs(comparacion.getTiempoProcesoMs())
                .notas(comparacion.getNotas())
                .validado(comparacion.getValidado())
                .validadoPor(comparacion.getValidadoPor())
                .fechaValidacion(comparacion.getFechaValidacion())
                .fechaCreacion(comparacion.getFechaCreacion())
                .build();
    }
}
