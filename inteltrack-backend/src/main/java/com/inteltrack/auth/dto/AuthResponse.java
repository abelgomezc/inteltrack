package com.inteltrack.auth.dto;

import lombok.Builder;

/**
 * DTO para respuestas de autenticación.
 */
@Builder
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        UsuarioResponse usuario
) {
    public static AuthResponse of(String accessToken, String refreshToken, Long expiresIn, UsuarioResponse usuario) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .usuario(usuario)
                .build();
    }
}
