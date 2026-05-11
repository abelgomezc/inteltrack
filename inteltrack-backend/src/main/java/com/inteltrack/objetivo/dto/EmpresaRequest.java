package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.NivelRiesgo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para crear o actualizar una empresa.
 */
public record EmpresaRequest(
        @NotBlank(message = "La razon social es requerida")
        @Size(max = 200, message = "La razon social no puede exceder 200 caracteres")
        String razonSocial,

        @Size(max = 200, message = "El nombre comercial no puede exceder 200 caracteres")
        String nombreComercial,

        @Size(max = 20, message = "El RUC no puede exceder 20 caracteres")
        String ruc,

        @Size(max = 50, message = "El tipo no puede exceder 50 caracteres")
        String tipo,

        @Size(max = 200, message = "La actividad no puede exceder 200 caracteres")
        String actividad,

        String direccion,

        @Size(max = 100, message = "La ciudad no puede exceder 100 caracteres")
        String ciudad,

        @Size(max = 100, message = "El pais no puede exceder 100 caracteres")
        String pais,

        @Size(max = 20, message = "El telefono no puede exceder 20 caracteres")
        String telefono,

        @Email(message = "El correo debe tener un formato valido")
        @Size(max = 255, message = "El correo no puede exceder 255 caracteres")
        String correo,

        @Size(max = 255, message = "El sitio web no puede exceder 255 caracteres")
        String sitioWeb,

        NivelRiesgo nivelRiesgo,

        Boolean esEmpresaFachada,

        String notas
) {}
