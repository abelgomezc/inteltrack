package com.inteltrack.config.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Excepcion base para todas las excepciones del sistema IntelTrack.
 * Todas las excepciones personalizadas deben heredar de esta clase.
 */
@Getter
public class IntelTrackException extends RuntimeException {

    private final String codigo;
    private final HttpStatus httpStatus;

    public IntelTrackException(String codigo, String mensaje, HttpStatus httpStatus) {
        super(mensaje);
        this.codigo = codigo;
        this.httpStatus = httpStatus;
    }

    public IntelTrackException(String codigo, String mensaje, HttpStatus httpStatus, Throwable causa) {
        super(mensaje, causa);
        this.codigo = codigo;
        this.httpStatus = httpStatus;
    }
}
