package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción lanzada cuando un recurso no es encontrado.
 */
public class RecursoNoEncontradoException extends IntelTrackException {

    public RecursoNoEncontradoException(String mensaje) {
        super("RECURSO_NO_ENCONTRADO", mensaje, HttpStatus.NOT_FOUND);
    }

    public RecursoNoEncontradoException(String mensaje, Throwable causa) {
        super("RECURSO_NO_ENCONTRADO", mensaje, HttpStatus.NOT_FOUND, causa);
    }
}
