package com.inteltrack.auth.controller;

import com.inteltrack.auth.dto.AuthResponse;
import com.inteltrack.auth.dto.LoginRequest;
import com.inteltrack.auth.dto.RefreshTokenRequest;
import com.inteltrack.auth.dto.UsuarioResponse;
import com.inteltrack.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para operaciones de autenticación.
 * Solo /login es público, el resto requiere autenticación.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Autentica un usuario y devuelve tokens JWT.
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = obtenerIpCliente(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        // Aplicar trim a los campos para eliminar espacios accidentales
        LoginRequest cleanRequest = new LoginRequest(
                request.nombreUsuario() != null ? request.nombreUsuario().trim() : null,
                request.contrasena() != null ? request.contrasena().trim() : null
        );

        log.info("Intento de login para usuario: {} desde IP: {}", cleanRequest.nombreUsuario(), ip);

        AuthResponse response = authService.login(cleanRequest, ip, userAgent);
        return ResponseEntity.ok(response);
    }

    /**
     * Renueva los tokens usando el refresh token.
     * POST /api/v1/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = obtenerIpCliente(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResponse response = authService.refresh(request, ip, userAgent);
        return ResponseEntity.ok(response);
    }

    /**
     * Cierra la sesión del usuario.
     * POST /api/v1/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = obtenerIpCliente(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        authService.logout(request.refreshToken(), ip, userAgent);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene la información del usuario autenticado.
     * GET /api/v1/auth/yo
     */
    @GetMapping("/yo")
    public ResponseEntity<UsuarioResponse> obtenerUsuarioActual() {
        UsuarioResponse usuario = authService.obtenerUsuarioActual();
        return ResponseEntity.ok(usuario);
    }

    // ==================== Métodos Privados ====================

    /**
     * Obtiene la IP real del cliente, considerando proxies.
     */
    private String obtenerIpCliente(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}
