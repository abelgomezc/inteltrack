package com.inteltrack.facial.dto;

import com.inteltrack.facial.entity.ComparacionFacial;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ComparacionFacialResponse(
        Long id,
        Long idPerfilReferencia,
        Long idPerfilComparado,
        String urlImagenReferencia,
        String urlImagenComparada,
        Double porcentajeSimilitud,
        Boolean esCoincidencia,
        String nivelConfianza,
        Double umbralUtilizado,
        Integer tiempoProcesamientoMs,
        String algoritmoUtilizado,
        LocalDateTime fechaComparacion,
        String realizadoPor,
        DetalleCoincidencia detalle
) {
    @Builder
    public record DetalleCoincidencia(
            Double similitudOjos,
            Double similitudNariz,
            Double similitudBoca,
            Double similitudContorno,
            Double similitudGeneral,
            String observaciones
    ) {}

    public static ComparacionFacialResponse fromEntity(ComparacionFacial c) {
        String nivelConfianza = determinarNivelConfianza(c.getPorcentajeSimilitud());

        return ComparacionFacialResponse.builder()
                .id(c.getId())
                .idPerfilReferencia(c.getIdPerfilReferencia())
                .idPerfilComparado(c.getIdPerfilComparado())
                .urlImagenComparada(c.getUrlImagenConsulta())
                .porcentajeSimilitud(c.getPorcentajeSimilitud())
                .esCoincidencia(c.getEsCoincidencia())
                .nivelConfianza(nivelConfianza)
                .umbralUtilizado(c.getUmbralUtilizado())
                .tiempoProcesamientoMs(c.getTiempoProcesamientoMs())
                .algoritmoUtilizado(c.getAlgoritmoUtilizado())
                .fechaComparacion(c.getFechaComparacion())
                .realizadoPor(c.getRealizadoPor())
                .build();
    }

    private static String determinarNivelConfianza(Double similitud) {
        if (similitud >= 95) return "MUY_ALTO";
        if (similitud >= 85) return "ALTO";
        if (similitud >= 70) return "MEDIO";
        if (similitud >= 50) return "BAJO";
        return "MUY_BAJO";
    }
}
