package com.inteltrack.auth.service;

import com.inteltrack.auth.dto.AuthResponse;
import com.inteltrack.auth.dto.LoginRequest;
import com.inteltrack.auth.dto.RefreshTokenRequest;
import com.inteltrack.auth.dto.UsuarioResponse;
import com.inteltrack.auth.entity.TokenRefresco;
import com.inteltrack.auth.entity.Usuario;
import com.inteltrack.auth.repository.TokenRefrescoRepository;
import com.inteltrack.auth.repository.UsuarioRepository;
import com.inteltrack.config.exception.AuthException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementación del servicio de autenticación.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final TokenRefrescoRepository tokenRefrescoRepository;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request, String ip, String userAgent) {
        try {
            // Autenticar con Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.nombreUsuario(),
                            request.contrasena()
                    )
            );

            Usuario usuario = (Usuario) authentication.getPrincipal();

            // Verificar si está activo
            if (!usuario.getEsActivo()) {
                auditoriaService.registrarLoginFallido(request.nombreUsuario(), ip, userAgent, "Usuario desactivado");
                throw AuthException.usuarioDesactivado();
            }

            // Generar tokens
            String accessToken = jwtService.generarTokenAcceso(usuario);
            String refreshToken = jwtService.generarTokenRefresco();

            // Guardar refresh token
            guardarRefreshToken(usuario, refreshToken, ip, userAgent);

            // Actualizar último acceso
            usuarioRepository.actualizarUltimoAcceso(usuario.getId(), LocalDateTime.now());

            // Registrar auditoría
            auditoriaService.registrarLoginExitoso(usuario, ip, userAgent);

            log.info("Login exitoso para usuario: {}", usuario.getNombreUsuario());

            return AuthResponse.of(
                    accessToken,
                    refreshToken,
                    jwtService.getExpiracionAccesoSegundos(),
                    UsuarioResponse.fromEntity(usuario)
            );

        } catch (BadCredentialsException e) {
            log.warn("Credenciales invalidas para usuario: {}", request.nombreUsuario());
            auditoriaService.registrarLoginFallido(request.nombreUsuario(), ip, userAgent, "Credenciales invalidas");
            throw AuthException.credencialesInvalidas();
        } catch (DisabledException e) {
            log.warn("Usuario desactivado: {}", request.nombreUsuario());
            auditoriaService.registrarLoginFallido(request.nombreUsuario(), ip, userAgent, "Usuario desactivado");
            throw AuthException.usuarioDesactivado();
        }
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request, String ip, String userAgent) {
        TokenRefresco tokenRefresco = tokenRefrescoRepository.findByToken(request.refreshToken())
                .orElseThrow(AuthException::refreshTokenInvalido);

        // Verificar que el token sea válido
        if (!tokenRefresco.esValido()) {
            log.warn("Intento de uso de refresh token invalido o expirado");
            throw AuthException.refreshTokenInvalido();
        }

        Usuario usuario = tokenRefresco.getUsuario();

        // Verificar que el usuario siga activo
        if (!usuario.getEsActivo()) {
            throw AuthException.usuarioDesactivado();
        }

        // Revocar token anterior
        tokenRefresco.setRevocado(true);
        tokenRefrescoRepository.save(tokenRefresco);

        // Generar nuevos tokens
        String nuevoAccessToken = jwtService.generarTokenAcceso(usuario);
        String nuevoRefreshToken = jwtService.generarTokenRefresco();

        // Guardar nuevo refresh token
        guardarRefreshToken(usuario, nuevoRefreshToken, ip, userAgent);

        // Registrar auditoría
        auditoriaService.registrarRefreshToken(usuario, ip, userAgent);

        log.debug("Token renovado para usuario: {}", usuario.getNombreUsuario());

        return AuthResponse.of(
                nuevoAccessToken,
                nuevoRefreshToken,
                jwtService.getExpiracionAccesoSegundos(),
                UsuarioResponse.fromEntity(usuario)
        );
    }

    @Override
    @Transactional
    public void logout(String refreshToken, String ip, String userAgent) {
        tokenRefrescoRepository.findByToken(refreshToken).ifPresent(token -> {
            token.setRevocado(true);
            tokenRefrescoRepository.save(token);

            Usuario usuario = token.getUsuario();
            auditoriaService.registrarLogout(usuario, ip, userAgent);
            log.info("Logout exitoso para usuario: {}", usuario.getNombreUsuario());
        });

        SecurityContextHolder.clearContext();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerUsuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw AuthException.tokenInvalido();
        }

        String nombreUsuario = authentication.getName();
        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> AuthException.usuarioNoEncontrado(nombreUsuario));

        return UsuarioResponse.fromEntity(usuario);
    }

    // ==================== Métodos Privados ====================

    private void guardarRefreshToken(Usuario usuario, String token, String ip, String userAgent) {
        LocalDateTime expiracion = LocalDateTime.now()
                .plusSeconds(jwtService.getExpiracionRefrescoMs() / 1000);

        TokenRefresco tokenRefresco = TokenRefresco.builder()
                .usuario(usuario)
                .token(token)
                .fechaExpiracion(expiracion)
                .ipOrigen(ip)
                .userAgent(userAgent)
                .build();

        tokenRefrescoRepository.save(tokenRefresco);
    }
}
