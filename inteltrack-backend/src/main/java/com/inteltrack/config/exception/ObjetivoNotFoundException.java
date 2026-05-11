package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion lanzada cuando un objetivo (persona, empresa, vehiculo) no existe.
 */
public class ObjetivoNotFoundException extends IntelTrackException {

    public ObjetivoNotFoundException(String mensaje) {
        super("OBJETIVO_NO_ENCONTRADO", mensaje, HttpStatus.NOT_FOUND);
    }

    public ObjetivoNotFoundException(String tipoObjetivo, Long id) {
        super(
                "OBJETIVO_NO_ENCONTRADO",
                String.format("El %s con ID %d no fue encontrado", tipoObjetivo, id),
                HttpStatus.NOT_FOUND
        );
    }

    public ObjetivoNotFoundException(String tipoObjetivo, String identificador) {
        super(
                "OBJETIVO_NO_ENCONTRADO",
                String.format("El %s con identificador '%s' no fue encontrado", tipoObjetivo, identificador),
                HttpStatus.NOT_FOUND
        );
    }
}
