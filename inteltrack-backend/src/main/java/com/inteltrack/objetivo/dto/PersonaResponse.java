package com.inteltrack.objetivo.dto;

import com.inteltrack.biometria.dto.PerfilAdnResumenResponse;
import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.objetivo.entity.Genero;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.entity.Persona;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * DTO para respuestas con información de persona.
 */
@Builder
public record PersonaResponse(
        Long id,
        String nombres,
        String apellidos,
        String nombreCompleto,
        String alias,
        String cedula,
        String pasaporte,
        LocalDate fechaNacimiento,
        String nacionalidad,
        Genero genero,
        String direccion,
        String ciudad,
        String pais,
        String telefono,
        String correo,
        String ocupacion,
        NivelRiesgo nivelRiesgo,
        Integer puntuacionRiesgo,
        Boolean tieneAntecedentes,
        Boolean esBuscado,
        String fotoUrl,
        String notas,
        List<AliasResponse> aliasAdicionales,
        List<IdentidadDigitalResponse> identidadesDigitales,
        List<PerfilAdnResumenResponse> perfilesAdn,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static PersonaResponse fromEntity(Persona persona) {
        return fromEntity(persona, Collections.emptyList());
    }

    public static PersonaResponse fromEntity(Persona persona, List<PerfilAdn> perfilesAdn) {
        return PersonaResponse.builder()
                .id(persona.getId())
                .nombres(persona.getNombres())
                .apellidos(persona.getApellidos())
                .nombreCompleto(persona.getNombreCompleto())
                .alias(persona.getAlias())
                .cedula(persona.getCedula())
                .pasaporte(persona.getPasaporte())
                .fechaNacimiento(persona.getFechaNacimiento())
                .nacionalidad(persona.getNacionalidad())
                .genero(persona.getGenero())
                .direccion(persona.getDireccion())
                .ciudad(persona.getCiudad())
                .pais(persona.getPais())
                .telefono(persona.getTelefono())
                .correo(persona.getCorreo())
                .ocupacion(persona.getOcupacion())
                .nivelRiesgo(persona.getNivelRiesgo())
                .puntuacionRiesgo(persona.getPuntuacionRiesgo())
                .tieneAntecedentes(persona.getTieneAntecedentes())
                .esBuscado(persona.getEsBuscado())
                .fotoUrl(persona.getFotoUrl())
                .notas(persona.getNotas())
                .perfilesAdn(perfilesAdn.stream()
                        .map(PerfilAdnResumenResponse::fromEntity)
                        .toList())
                .fechaCreacion(persona.getFechaCreacion())
                .fechaActualizacion(persona.getFechaActualizacion())
                .build();
    }

    public static PersonaResponse fromEntityConRelaciones(Persona persona) {
        return fromEntityConRelaciones(persona, Collections.emptyList());
    }

    public static PersonaResponse fromEntityConRelaciones(Persona persona, List<PerfilAdn> perfilesAdn) {
        return PersonaResponse.builder()
                .id(persona.getId())
                .nombres(persona.getNombres())
                .apellidos(persona.getApellidos())
                .nombreCompleto(persona.getNombreCompleto())
                .alias(persona.getAlias())
                .cedula(persona.getCedula())
                .pasaporte(persona.getPasaporte())
                .fechaNacimiento(persona.getFechaNacimiento())
                .nacionalidad(persona.getNacionalidad())
                .genero(persona.getGenero())
                .direccion(persona.getDireccion())
                .ciudad(persona.getCiudad())
                .pais(persona.getPais())
                .telefono(persona.getTelefono())
                .correo(persona.getCorreo())
                .ocupacion(persona.getOcupacion())
                .nivelRiesgo(persona.getNivelRiesgo())
                .puntuacionRiesgo(persona.getPuntuacionRiesgo())
                .tieneAntecedentes(persona.getTieneAntecedentes())
                .esBuscado(persona.getEsBuscado())
                .fotoUrl(persona.getFotoUrl())
                .notas(persona.getNotas())
                .aliasAdicionales(persona.getAliasAdicionales().stream()
                        .map(AliasResponse::fromEntity)
                        .toList())
                .identidadesDigitales(persona.getIdentidadesDigitales().stream()
                        .map(IdentidadDigitalResponse::fromEntity)
                        .toList())
                .perfilesAdn(perfilesAdn.stream()
                        .map(PerfilAdnResumenResponse::fromEntity)
                        .toList())
                .fechaCreacion(persona.getFechaCreacion())
                .fechaActualizacion(persona.getFechaActualizacion())
                .build();
    }
}
