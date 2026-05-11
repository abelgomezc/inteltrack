package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.biometria.entity.PerfilAdn.TipoMuestra;
import lombok.Builder;

import java.time.LocalDate;

/**
 * DTO resumido de perfil ADN para incluir en respuestas de persona.
 */
@Builder
public record PerfilAdnResumenResponse(
        Long id,
        String codigoAdn,
        TipoMuestra tipoMuestra,
        String lociStr,
        String laboratorio,
        LocalDate fechaAnalisis
) {
    public static PerfilAdnResumenResponse fromEntity(PerfilAdn perfil) {
        return PerfilAdnResumenResponse.builder()
                .id(perfil.getId())
                .codigoAdn(perfil.getCodigoAdn())
                .tipoMuestra(perfil.getTipoMuestra())
                .lociStr(perfil.getLociStr())
                .laboratorio(perfil.getLaboratorio())
                .fechaAnalisis(perfil.getFechaAnalisis())
                .build();
    }
}
