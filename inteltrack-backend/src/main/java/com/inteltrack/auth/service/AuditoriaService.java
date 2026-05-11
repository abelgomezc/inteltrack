package com.inteltrack.auth.service;

import com.inteltrack.auth.entity.AuditoriaAcceso;
import com.inteltrack.auth.entity.Usuario;
import com.inteltrack.auth.repository.AuditoriaAccesoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Servicio para registro de auditoría de accesos y acciones.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaAccesoRepository auditoriaRepository;

    /**
     * Registra un evento de auditoría de forma asíncrona.
     */
    @Async
    public void registrar(Usuario usuario, String accion, String descripcion,
                          String ip, String userAgent, boolean exitoso) {
        try {
            AuditoriaAcceso auditoria = AuditoriaAcceso.builder()
                    .usuario(usuario)
                    .accion(accion)
                    .descripcion(descripcion)
                    .ipOrigen(ip)
                    .userAgent(userAgent)
                    .exitoso(exitoso)
                    .build();

            auditoriaRepository.save(auditoria);
            log.debug("Auditoria registrada: {} - {} - {}", accion,
                    usuario != null ? usuario.getNombreUsuario() : "anonimo", exitoso);
        } catch (Exception e) {
            log.error("Error registrando auditoria: {}", e.getMessage());
        }
    }

    /**
     * Registra un evento de auditoría con datos adicionales.
     */
    @Async
    public void registrarConDatos(Usuario usuario, String accion, String descripcion,
                                   String ip, String userAgent, boolean exitoso,
                                   Map<String, Object> datosAdicionales) {
        try {
            AuditoriaAcceso auditoria = AuditoriaAcceso.builder()
                    .usuario(usuario)
                    .accion(accion)
                    .descripcion(descripcion)
                    .ipOrigen(ip)
                    .userAgent(userAgent)
                    .exitoso(exitoso)
                    .datosAdicionales(datosAdicionales)
                    .build();

            auditoriaRepository.save(auditoria);
        } catch (Exception e) {
            log.error("Error registrando auditoria con datos: {}", e.getMessage());
        }
    }

    /**
     * Registra un login exitoso.
     */
    public void registrarLoginExitoso(Usuario usuario, String ip, String userAgent) {
        registrar(usuario, "LOGIN_EXITOSO",
                "Usuario " + usuario.getNombreUsuario() + " inicio sesion",
                ip, userAgent, true);
    }

    /**
     * Registra un login fallido.
     */
    public void registrarLoginFallido(String nombreUsuario, String ip, String userAgent, String motivo) {
        registrar(null, "LOGIN_FALLIDO",
                "Intento de login fallido para usuario: " + nombreUsuario + ". Motivo: " + motivo,
                ip, userAgent, false);
    }

    /**
     * Registra un logout.
     */
    public void registrarLogout(Usuario usuario, String ip, String userAgent) {
        registrar(usuario, "LOGOUT",
                "Usuario " + usuario.getNombreUsuario() + " cerro sesion",
                ip, userAgent, true);
    }

    /**
     * Registra renovación de token.
     */
    public void registrarRefreshToken(Usuario usuario, String ip, String userAgent) {
        registrar(usuario, "REFRESH_TOKEN",
                "Token renovado para usuario " + usuario.getNombreUsuario(),
                ip, userAgent, true);
    }

    /**
     * Registra acceso denegado.
     */
    public void registrarAccesoDenegado(Usuario usuario, String recurso, String ip, String userAgent) {
        registrar(usuario, "ACCESO_DENEGADO",
                "Acceso denegado al recurso: " + recurso,
                ip, userAgent, false);
    }
}
