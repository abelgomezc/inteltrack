package com.inteltrack.riesgo.dto;

import com.inteltrack.riesgo.entity.AlertaRiesgo;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AlertaRiesgoResponse(
        Long id,
        Long idPersona,
        String nombrePersona,
        Long idCaso,
        String nombreCaso,
        String tipoAlerta,
        String severidad,
        String titulo,
        String descripcion,
        String recomendacion,
        Boolean activa,
        LocalDateTime fechaGeneracion,
        LocalDateTime fechaAtendida,
        String atendidaPor,
        String icono,
        String color
) {
    public static AlertaRiesgoResponse fromEntity(AlertaRiesgo a) {
        return AlertaRiesgoResponse.builder()
                .id(a.getId())
                .idPersona(a.getIdPersona())
                .idCaso(a.getIdCaso())
                .tipoAlerta(a.getTipoAlerta().name())
                .severidad(a.getSeveridad().name())
                .titulo(a.getTitulo())
                .descripcion(a.getDescripcion())
                .recomendacion(a.getRecomendacion())
                .activa(a.getActiva())
                .fechaGeneracion(a.getFechaGeneracion())
                .fechaAtendida(a.getFechaAtendida())
                .atendidaPor(a.getAtendidaPor())
                .icono(obtenerIcono(a.getTipoAlerta()))
                .color(obtenerColor(a.getSeveridad()))
                .build();
    }

    private static String obtenerIcono(AlertaRiesgo.TipoAlerta tipo) {
        return switch (tipo) {
            case INCREMENTO_RIESGO -> "trending-up";
            case PATRON_ANOMALO -> "activity";
            case NUEVA_ASOCIACION_CRIMINAL -> "users";
            case REINCIDENCIA_PROBABLE -> "repeat";
            case ACTIVIDAD_SOSPECHOSA -> "alert-triangle";
            case UBICACION_RIESGO -> "map-pin";
            case COMUNICACION_INUSUAL -> "phone-off";
            case CAMBIO_COMPORTAMIENTO -> "shuffle";
            case PROXIMIDAD_OBJETIVO -> "target";
            case CORRELACION_DETECTADA -> "link";
        };
    }

    private static String obtenerColor(AlertaRiesgo.Severidad severidad) {
        return switch (severidad) {
            case INFORMATIVA -> "#3b82f6";
            case BAJA -> "#22c55e";
            case MEDIA -> "#eab308";
            case ALTA -> "#f97316";
            case CRITICA -> "#ef4444";
        };
    }
}
