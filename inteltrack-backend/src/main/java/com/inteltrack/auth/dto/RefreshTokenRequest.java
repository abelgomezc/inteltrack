package com.inteltrack.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para solicitudes de renovación de token.
 */
public record RefreshTokenRequest(
        @NotBlank(message = "El token de refresco es requerido")
        String refreshToken
) {}
