package com.inteltrack.facial.dto;

import com.inteltrack.facial.entity.PerfilFacial;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PerfilFacialResponse(
        Long id,
        Long idPersona,
        String nombrePersona,
        String urlImagen,
        String calidadImagen,
        String anguloRostro,
        String iluminacion,
        LocalDateTime fechaCaptura,
        String fuenteImagen,
        Boolean activo,
        Boolean tieneEmbedding,
        MetadataImagen metadata
) {
    @Builder
    public record MetadataImagen(
            Integer anchoPixeles,
            Integer altoPixeles,
            String formato,
            Long tamanoBytes,
            Double puntuacionCalidad
    ) {}

    public static PerfilFacialResponse fromEntity(PerfilFacial p) {
        return PerfilFacialResponse.builder()
                .id(p.getId())
                .idPersona(p.getIdPersona())
                .urlImagen(p.getUrlImagen())
                .calidadImagen(p.getCalidadImagen() != null ? p.getCalidadImagen().name() : null)
                .anguloRostro(p.getAnguloRostro() != null ? p.getAnguloRostro().name() : null)
                .iluminacion(p.getIluminacion() != null ? p.getIluminacion().name() : null)
                .fechaCaptura(p.getFechaCaptura())
                .fuenteImagen(p.getFuenteImagen())
                .activo(p.getActivo())
                .tieneEmbedding(p.getEmbeddingFacial() != null && p.getEmbeddingFacial().length > 0)
                .build();
    }
}
