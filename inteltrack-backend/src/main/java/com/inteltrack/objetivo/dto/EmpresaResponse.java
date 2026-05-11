package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * DTO para respuestas con información de empresa.
 */
@Builder
public record EmpresaResponse(
        Long id,
        String razonSocial,
        String nombreComercial,
        String nombreMostrar,
        String ruc,
        String tipo,
        String actividad,
        String direccion,
        String ciudad,
        String pais,
        String telefono,
        String correo,
        String sitioWeb,
        NivelRiesgo nivelRiesgo,
        Boolean esEmpresaFachada,
        String notas,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static EmpresaResponse fromEntity(Empresa empresa) {
        return EmpresaResponse.builder()
                .id(empresa.getId())
                .razonSocial(empresa.getRazonSocial())
                .nombreComercial(empresa.getNombreComercial())
                .nombreMostrar(empresa.getNombreMostrar())
                .ruc(empresa.getRuc())
                .tipo(empresa.getTipo())
                .actividad(empresa.getActividad())
                .direccion(empresa.getDireccion())
                .ciudad(empresa.getCiudad())
                .pais(empresa.getPais())
                .telefono(empresa.getTelefono())
                .correo(empresa.getCorreo())
                .sitioWeb(empresa.getSitioWeb())
                .nivelRiesgo(empresa.getNivelRiesgo())
                .esEmpresaFachada(empresa.getEsEmpresaFachada())
                .notas(empresa.getNotas())
                .fechaCreacion(empresa.getFechaCreacion())
                .fechaActualizacion(empresa.getFechaActualizacion())
                .build();
    }
}
