package com.inteltrack.objetivo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para crear o actualizar un vehículo.
 */
public record VehiculoRequest(
        @NotBlank(message = "La placa es requerida")
        @Size(max = 20, message = "La placa no puede exceder 20 caracteres")
        String placa,

        @Size(max = 50, message = "La marca no puede exceder 50 caracteres")
        String marca,

        @Size(max = 50, message = "El modelo no puede exceder 50 caracteres")
        String modelo,

        Integer anio,

        @Size(max = 30, message = "El color no puede exceder 30 caracteres")
        String color,

        @Size(max = 30, message = "El tipo no puede exceder 30 caracteres")
        String tipo,

        @Size(max = 50, message = "El numero de chasis no puede exceder 50 caracteres")
        String numeroChasis,

        @Size(max = 50, message = "El numero de motor no puede exceder 50 caracteres")
        String numeroMotor,

        Long idPropietario,

        Long idEmpresa,

        Boolean esRobado,

        String notas
) {}
