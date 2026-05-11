package com.inteltrack.timeline.dto;

import com.inteltrack.timeline.entity.EventoTimeline;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record TimelineResponse(
        Long id,
        LocalDateTime fechaEvento,
        LocalDateTime fechaFinEvento,
        String tipoEvento,
        String titulo,
        String descripcion,
        Long idCaso,
        Long idPersona,
        String nombrePersona,
        Long idEmpresa,
        String nombreEmpresa,
        Long idVehiculo,
        String placaVehiculo,
        String importancia,
        String ubicacion,
        Double latitud,
        Double longitud,
        String fuenteInformacion,
        String evidenciaUrl,
        Boolean verificado,
        String verificadoPor,
        List<String> etiquetas,
        String icono,
        String color
) {
    public static TimelineResponse fromEntity(EventoTimeline e) {
        return TimelineResponse.builder()
                .id(e.getId())
                .fechaEvento(e.getFechaEvento())
                .fechaFinEvento(e.getFechaFinEvento())
                .tipoEvento(e.getTipoEvento().name())
                .titulo(e.getTitulo())
                .descripcion(e.getDescripcion())
                .idCaso(e.getIdCaso())
                .idPersona(e.getIdPersona())
                .idEmpresa(e.getIdEmpresa())
                .idVehiculo(e.getIdVehiculo())
                .importancia(e.getImportancia().name())
                .ubicacion(e.getUbicacion())
                .latitud(e.getLatitud())
                .longitud(e.getLongitud())
                .fuenteInformacion(e.getFuenteInformacion())
                .evidenciaUrl(e.getEvidenciaUrl())
                .verificado(e.getVerificado())
                .verificadoPor(e.getVerificadoPor())
                .etiquetas(e.getEtiquetas() != null ? List.of(e.getEtiquetas().split(",")) : List.of())
                .icono(e.getIcono())
                .color(e.getColor())
                .build();
    }
}
