package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.IdentidadDigital;
import lombok.Builder;

/**
 * DTO para identidad digital.
 */
@Builder
public record IdentidadDigitalResponse(
        Long id,
        String plataforma,
        String nombreUsuario,
        String urlPerfil,
        String correoAsociado,
        Boolean esVerificado,
        Boolean estaActivo
) {
    public static IdentidadDigitalResponse fromEntity(IdentidadDigital identidad) {
        return IdentidadDigitalResponse.builder()
                .id(identidad.getId())
                .plataforma(identidad.getPlataforma())
                .nombreUsuario(identidad.getNombreUsuario())
                .urlPerfil(identidad.getUrlPerfil())
                .correoAsociado(identidad.getCorreoAsociado())
                .esVerificado(identidad.getEsVerificado())
                .estaActivo(identidad.getEstaActivo())
                .build();
    }
}
