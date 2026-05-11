package com.inteltrack.auth.dto;

import com.inteltrack.auth.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para actualizar un usuario existente.
 */
public record ActualizarUsuarioRequest(
        @NotBlank(message = "El nombre completo es requerido")
        @Size(max = 150, message = "El nombre completo no puede exceder 150 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El correo es requerido")
        @Email(message = "El correo debe tener un formato válido")
        String correo,

        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String contrasena,  // Opcional - si es null o vacío, no se actualiza

        @NotNull(message = "El rol es requerido")
        Rol rol,

        Boolean esActivo
) {}
