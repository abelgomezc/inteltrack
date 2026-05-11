package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.Propiedad;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuestas con información de propiedad.
 */
@Builder
public record PropiedadResponse(
        Long id,
        String tipo,
        String descripcion,
        String direccion,
        String ciudad,
        String pais,
        BigDecimal valorEstimado,
        String numeroCatastral,
        PropietarioResumen propietario,
        EmpresaResumen empresa,
        String notas,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static PropiedadResponse fromEntity(Propiedad propiedad) {
        return PropiedadResponse.builder()
                .id(propiedad.getId())
                .tipo(propiedad.getTipo())
                .descripcion(propiedad.getDescripcion())
                .direccion(propiedad.getDireccion())
                .ciudad(propiedad.getCiudad())
                .pais(propiedad.getPais())
                .valorEstimado(propiedad.getValorEstimado())
                .numeroCatastral(propiedad.getNumeroCatastral())
                .propietario(propiedad.getPropietario() != null ?
                        new PropietarioResumen(
                                propiedad.getPropietario().getId(),
                                propiedad.getPropietario().getNombreCompleto(),
                                propiedad.getPropietario().getCedula()
                        ) : null)
                .empresa(propiedad.getEmpresa() != null ?
                        new EmpresaResumen(
                                propiedad.getEmpresa().getId(),
                                propiedad.getEmpresa().getNombreMostrar(),
                                propiedad.getEmpresa().getRuc()
                        ) : null)
                .notas(propiedad.getNotas())
                .fechaCreacion(propiedad.getFechaCreacion())
                .fechaActualizacion(propiedad.getFechaActualizacion())
                .build();
    }

    public record PropietarioResumen(Long id, String nombreCompleto, String cedula) {}
    public record EmpresaResumen(Long id, String nombre, String ruc) {}
}
