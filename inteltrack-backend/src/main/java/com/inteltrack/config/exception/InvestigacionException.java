package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion relacionada con operaciones de investigaciones.
 */
public class InvestigacionException extends IntelTrackException {

    public InvestigacionException(String mensaje) {
        super("ERROR_INVESTIGACION", mensaje, HttpStatus.BAD_REQUEST);
    }

    public InvestigacionException(String codigo, String mensaje, HttpStatus status) {
        super(codigo, mensaje, status);
    }

    public static InvestigacionException noEncontrada(Long id) {
        return new InvestigacionException(
                "INVESTIGACION_NO_ENCONTRADA",
                String.format("La investigacion con ID %d no existe", id),
                HttpStatus.NOT_FOUND
        );
    }

    public static InvestigacionException noAutorizado() {
        return new InvestigacionException(
                "INVESTIGACION_NO_AUTORIZADA",
                "No tiene permisos para acceder a esta investigacion",
                HttpStatus.FORBIDDEN
        );
    }

    public static InvestigacionException estadoInvalido(String estadoActual, String estadoRequerido) {
        return new InvestigacionException(
                "ESTADO_INVESTIGACION_INVALIDO",
                String.format("La investigacion esta en estado %s, se requiere estado %s", estadoActual, estadoRequerido),
                HttpStatus.CONFLICT
        );
    }
}
