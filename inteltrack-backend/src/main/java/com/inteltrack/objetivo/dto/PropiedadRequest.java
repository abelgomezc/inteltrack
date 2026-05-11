package com.inteltrack.objetivo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO para crear o actualizar una propiedad.
 */
public record PropiedadRequest(
        @NotBlank(message = "El tipo es requerido")
        @Size(max = 50, message = "El tipo no puede exceder 50 caracteres")
        String tipo,

        String descripcion,

        String direccion,

        @Size(max = 100, message = "La ciudad no puede exceder 100 caracteres")
        String ciudad,

        @Size(max = 100, message = "El pais no puede exceder 100 caracteres")
        String pais,

        BigDecimal valorEstimado,

        @Size(max = 50, message = "El numero catastral no puede exceder 50 caracteres")
        String numeroCatastral,

        Long idPropietario,

        Long idEmpresa,

        String notas
) {}
