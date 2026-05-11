package com.inteltrack.facial.dto;

import com.inteltrack.facial.entity.BusquedaFacial;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record BusquedaFacialResponse(
        Long id,
        String urlImagenConsulta,
        Integer totalComparaciones,
        Integer coincidenciasEncontradas,
        List<ResultadoBusqueda> resultados,
        Long mejorCoincidenciaId,
        Double mejorSimilitud,
        String mejorCoincidenciaNombre,
        Integer tiempoTotalMs,
        LocalDateTime fechaBusqueda,
        String realizadoPor,
        EstadisticasBusqueda estadisticas
) {
    @Builder
    public record ResultadoBusqueda(
            Long idPerfil,
            Long idPersona,
            String nombrePersona,
            String urlImagen,
            Double porcentajeSimilitud,
            String nivelConfianza,
            Boolean esCoincidencia,
            Integer ranking
    ) {}

    @Builder
    public record EstadisticasBusqueda(
            Double similitudPromedio,
            Double similitudMaxima,
            Double similitudMinima,
            Integer perfilesAnalizados,
            Double tiempoPorPerfil
    ) {}

    public static BusquedaFacialResponse fromEntity(BusquedaFacial b) {
        return BusquedaFacialResponse.builder()
                .id(b.getId())
                .urlImagenConsulta(b.getUrlImagenConsulta())
                .totalComparaciones(b.getTotalComparaciones())
                .coincidenciasEncontradas(b.getCoincidenciasEncontradas())
                .mejorCoincidenciaId(b.getMejorCoincidenciaId())
                .mejorSimilitud(b.getMejorSimilitud())
                .tiempoTotalMs(b.getTiempoTotalMs())
                .fechaBusqueda(b.getFechaBusqueda())
                .realizadoPor(b.getRealizadoPor())
                .build();
    }
}
