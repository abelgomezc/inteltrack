package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.Vehiculo;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * DTO para respuestas con información de vehículo.
 */
@Builder
public record VehiculoResponse(
        Long id,
        String placa,
        String marca,
        String modelo,
        Integer anio,
        String color,
        String tipo,
        String numeroChasis,
        String numeroMotor,
        String descripcion,
        PropietarioResumen propietario,
        EmpresaResumen empresa,
        Boolean esRobado,
        String notas,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static VehiculoResponse fromEntity(Vehiculo vehiculo) {
        return VehiculoResponse.builder()
                .id(vehiculo.getId())
                .placa(vehiculo.getPlaca())
                .marca(vehiculo.getMarca())
                .modelo(vehiculo.getModelo())
                .anio(vehiculo.getAnio())
                .color(vehiculo.getColor())
                .tipo(vehiculo.getTipo())
                .numeroChasis(vehiculo.getNumeroChasis())
                .numeroMotor(vehiculo.getNumeroMotor())
                .descripcion(vehiculo.getDescripcion())
                .propietario(vehiculo.getPropietario() != null ?
                        new PropietarioResumen(
                                vehiculo.getPropietario().getId(),
                                vehiculo.getPropietario().getNombreCompleto(),
                                vehiculo.getPropietario().getCedula()
                        ) : null)
                .empresa(vehiculo.getEmpresa() != null ?
                        new EmpresaResumen(
                                vehiculo.getEmpresa().getId(),
                                vehiculo.getEmpresa().getNombreMostrar(),
                                vehiculo.getEmpresa().getRuc()
                        ) : null)
                .esRobado(vehiculo.getEsRobado())
                .notas(vehiculo.getNotas())
                .fechaCreacion(vehiculo.getFechaCreacion())
                .fechaActualizacion(vehiculo.getFechaActualizacion())
                .build();
    }

    public record PropietarioResumen(Long id, String nombreCompleto, String cedula) {}
    public record EmpresaResumen(Long id, String nombre, String ruc) {}
}
