package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion relacionada con operaciones de autenticacion y autorizacion.
 */
public class AuthException extends IntelTrackException {

    public AuthException(String mensaje) {
        super("ERROR_AUTH", mensaje, HttpStatus.UNAUTHORIZED);
    }

    public AuthException(String codigo, String mensaje, HttpStatus status) {
        super(codigo, mensaje, status);
    }

    public static AuthException credencialesInvalidas() {
        return new AuthException(
                "CREDENCIALES_INVALIDAS",
                "Usuario o contrasena incorrectos",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthException usuarioDesactivado() {
        return new AuthException(
                "USUARIO_DESACTIVADO",
                "La cuenta de usuario esta desactivada. Contacte al administrador",
                HttpStatus.FORBIDDEN
        );
    }

    public static AuthException tokenExpirado() {
        return new AuthException(
                "TOKEN_EXPIRADO",
                "El token de acceso ha expirado. Debe autenticarse nuevamente",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthException tokenInvalido() {
        return new AuthException(
                "TOKEN_INVALIDO",
                "El token proporcionado no es valido",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthException refreshTokenInvalido() {
        return new AuthException(
                "REFRESH_TOKEN_INVALIDO",
                "El token de refresco no es valido o ha sido revocado",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthException sinAutorizacion() {
        return new AuthException(
                "SIN_AUTORIZACION",
                "No tiene permisos para realizar esta accion",
                HttpStatus.FORBIDDEN
        );
    }

    public static AuthException usuarioNoEncontrado(String nombreUsuario) {
        return new AuthException(
                "USUARIO_NO_ENCONTRADO",
                String.format("El usuario '%s' no existe", nombreUsuario),
                HttpStatus.NOT_FOUND
        );
    }
}
