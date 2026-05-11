package com.inteltrack.auth.dto;

import com.inteltrack.auth.entity.Rol;
import com.inteltrack.auth.entity.Usuario;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * DTO para respuestas con información del usuario.
 */
@Builder
public record UsuarioResponse(
        Long id,
        String nombreUsuario,
        String nombreCompleto,
        String correo,
        Rol rol,
        Boolean esActivo,
        LocalDateTime ultimoAcceso,
        LocalDateTime fechaCreacion
) {
    /**
     * Crea un UsuarioResponse a partir de una entidad Usuario.
     */
    public static UsuarioResponse fromEntity(Usuario usuario) {
        return UsuarioResponse.builder()
                .id(usuario.getId())
                .nombreUsuario(usuario.getNombreUsuario())
                .nombreCompleto(usuario.getNombreCompleto())
                .correo(usuario.getCorreo())
                .rol(usuario.getRol())
                .esActivo(usuario.getEsActivo())
                .ultimoAcceso(usuario.getUltimoAcceso())
                .fechaCreacion(usuario.getFechaCreacion())
                .build();
    }
}
