package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.entity.Persona;
import lombok.Builder;

/**
 * DTO simplificado para listados de personas.
 */
@Builder
public record PersonaListResponse(
        Long id,
        String nombreCompleto,
        String alias,
        String cedula,
        String ciudad,
        NivelRiesgo nivelRiesgo,
        Integer puntuacionRiesgo,
        Boolean tieneAntecedentes,
        Boolean esBuscado,
        String fotoUrl
) {
    public static PersonaListResponse fromEntity(Persona persona) {
        return PersonaListResponse.builder()
                .id(persona.getId())
                .nombreCompleto(persona.getNombreCompleto())
                .alias(persona.getAlias())
                .cedula(persona.getCedula())
                .ciudad(persona.getCiudad())
                .nivelRiesgo(persona.getNivelRiesgo())
                .puntuacionRiesgo(persona.getPuntuacionRiesgo())
                .tieneAntecedentes(persona.getTieneAntecedentes())
                .esBuscado(persona.getEsBuscado())
                .fotoUrl(persona.getFotoUrl())
                .build();
    }
}
