package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion relacionada con operaciones de busqueda OSINT.
 */
public class BusquedaException extends IntelTrackException {

    public BusquedaException(String mensaje) {
        super("ERROR_BUSQUEDA", mensaje, HttpStatus.BAD_REQUEST);
    }

    public BusquedaException(String codigo, String mensaje, HttpStatus status) {
        super(codigo, mensaje, status);
    }

    public static BusquedaException tipoBusquedaInvalido(String tipo) {
        return new BusquedaException(
                "TIPO_BUSQUEDA_INVALIDO",
                String.format("El tipo de busqueda '%s' no es valido", tipo),
                HttpStatus.BAD_REQUEST
        );
    }

    public static BusquedaException terminoVacio() {
        return new BusquedaException(
                "TERMINO_VACIO",
                "Debe proporcionar un termino de busqueda",
                HttpStatus.BAD_REQUEST
        );
    }

    public static BusquedaException fuenteNoDisponible(String fuente) {
        return new BusquedaException(
                "FUENTE_NO_DISPONIBLE",
                String.format("La fuente de busqueda '%s' no esta disponible en este momento", fuente),
                HttpStatus.SERVICE_UNAVAILABLE
        );
    }

    public static BusquedaException timeoutFuente(String fuente) {
        return new BusquedaException(
                "TIMEOUT_FUENTE",
                String.format("La consulta a la fuente '%s' excedio el tiempo limite", fuente),
                HttpStatus.GATEWAY_TIMEOUT
        );
    }
}
