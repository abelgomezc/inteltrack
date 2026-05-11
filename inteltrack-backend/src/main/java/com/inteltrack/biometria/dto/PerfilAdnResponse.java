package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.biometria.entity.PerfilAdn.TipoMuestra;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para respuestas con información de perfil de ADN.
 */
@Builder
public record PerfilAdnResponse(
        Long id,
        String codigoAdn,
        PersonaResumen persona,
        TipoMuestra tipoMuestra,
        String lociStr,
        // Loci STR individuales
        String locusD3s1358,
        String locusVwa,
        String locusFga,
        String locusD8s1179,
        String locusD21s11,
        String locusD18s51,
        String locusD5s818,
        String locusD13s317,
        String locusD7s820,
        String locusD16s539,
        String locusTh01,
        String locusTpox,
        String locusCsf1po,
        String locusAmelogenina,
        String origen,
        String laboratorio,
        String analista,
        Long casoOrigenId,
        LocalDate fechaAnalisis,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static PerfilAdnResponse fromEntity(PerfilAdn perfil) {
        return PerfilAdnResponse.builder()
                .id(perfil.getId())
                .codigoAdn(perfil.getCodigoAdn())
                .persona(perfil.getPersona() != null ?
                        new PersonaResumen(
                                perfil.getPersona().getId(),
                                perfil.getPersona().getNombreCompleto(),
                                perfil.getPersona().getCedula()
                        ) : null)
                .tipoMuestra(perfil.getTipoMuestra())
                .lociStr(perfil.getLociStr())
                .locusD3s1358(perfil.getLocusD3s1358())
                .locusVwa(perfil.getLocusVwa())
                .locusFga(perfil.getLocusFga())
                .locusD8s1179(perfil.getLocusD8s1179())
                .locusD21s11(perfil.getLocusD21s11())
                .locusD18s51(perfil.getLocusD18s51())
                .locusD5s818(perfil.getLocusD5s818())
                .locusD13s317(perfil.getLocusD13s317())
                .locusD7s820(perfil.getLocusD7s820())
                .locusD16s539(perfil.getLocusD16s539())
                .locusTh01(perfil.getLocusTh01())
                .locusTpox(perfil.getLocusTpox())
                .locusCsf1po(perfil.getLocusCsf1po())
                .locusAmelogenina(perfil.getLocusAmelogenina())
                .origen(perfil.getOrigen())
                .laboratorio(perfil.getLaboratorio())
                .analista(perfil.getAnalista())
                .casoOrigenId(perfil.getCasoOrigen() != null ? perfil.getCasoOrigen().getId() : null)
                .fechaAnalisis(perfil.getFechaAnalisis())
                .fechaCreacion(perfil.getFechaCreacion())
                .fechaActualizacion(perfil.getFechaActualizacion())
                .build();
    }

    public record PersonaResumen(Long id, String nombreCompleto, String cedula) {}
}
