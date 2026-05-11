package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.Genero;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO para crear o actualizar una persona.
 */
public record PersonaRequest(
        @NotBlank(message = "Los nombres son requeridos")
        @Size(max = 100, message = "Los nombres no pueden exceder 100 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son requeridos")
        @Size(max = 100, message = "Los apellidos no pueden exceder 100 caracteres")
        String apellidos,

        @Size(max = 200, message = "El alias no puede exceder 200 caracteres")
        String alias,

        @Size(max = 20, message = "La cedula no puede exceder 20 caracteres")
        String cedula,

        @Size(max = 20, message = "El pasaporte no puede exceder 20 caracteres")
        String pasaporte,

        LocalDate fechaNacimiento,

        @Size(max = 50, message = "La nacionalidad no puede exceder 50 caracteres")
        String nacionalidad,

        Genero genero,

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

        @Size(max = 100, message = "La ocupacion no puede exceder 100 caracteres")
        String ocupacion,

        NivelRiesgo nivelRiesgo,

        Boolean tieneAntecedentes,

        Boolean esBuscado,

        String fotoUrl, // Permite base64 o URL

        String notas,

        // Secuencia STR para perfil ADN (ej: "D3S1358:14,16;vWA:18,20;...")
        String secuenciaAdn
) {}
