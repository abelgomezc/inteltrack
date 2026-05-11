package com.inteltrack.auth.service;

import com.inteltrack.auth.dto.AuthResponse;
import com.inteltrack.auth.dto.LoginRequest;
import com.inteltrack.auth.dto.RefreshTokenRequest;
import com.inteltrack.auth.dto.UsuarioResponse;

/**
 * Interfaz para el servicio de autenticación.
 */
public interface AuthService {

    /**
     * Autentica un usuario con sus credenciales.
     */
    AuthResponse login(LoginRequest request, String ip, String userAgent);

    /**
     * Renueva los tokens usando el refresh token.
     */
    AuthResponse refresh(RefreshTokenRequest request, String ip, String userAgent);

    /**
     * Cierra la sesión del usuario, revocando sus tokens.
     */
    void logout(String refreshToken, String ip, String userAgent);

    /**
     * Obtiene la información del usuario autenticado.
     */
    UsuarioResponse obtenerUsuarioActual();
}
