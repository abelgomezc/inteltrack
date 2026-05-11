package com.inteltrack.objetivo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para crear o actualizar una identidad digital.
 */
public record IdentidadDigitalRequest(
        @NotNull(message = "El ID de persona es requerido")
        Long idPersona,

        @NotBlank(message = "La plataforma es requerida")
        @Size(max = 50, message = "La plataforma no puede exceder 50 caracteres")
        String plataforma,

        @NotBlank(message = "El nombre de usuario es requerido")
        @Size(max = 100, message = "El nombre de usuario no puede exceder 100 caracteres")
        String nombreUsuario,

        @Size(max = 500, message = "La URL del perfil no puede exceder 500 caracteres")
        String urlPerfil,

        @Email(message = "El correo debe tener un formato valido")
        @Size(max = 255, message = "El correo no puede exceder 255 caracteres")
        String correoAsociado,

        Boolean esVerificado,

        Boolean estaActivo
) {}
