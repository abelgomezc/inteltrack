package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

/**
 * Excepcion relacionada con operaciones de importacion de datos.
 */
public class ImportacionException extends IntelTrackException {

    private final Map<Integer, String> erroresPorFila;

    public ImportacionException(String mensaje) {
        super("ERROR_IMPORTACION", mensaje, HttpStatus.BAD_REQUEST);
        this.erroresPorFila = null;
    }

    public ImportacionException(String mensaje, Map<Integer, String> erroresPorFila) {
        super("ERROR_IMPORTACION", mensaje, HttpStatus.BAD_REQUEST);
        this.erroresPorFila = erroresPorFila;
    }

    public ImportacionException(String codigo, String mensaje, HttpStatus status) {
        super(codigo, mensaje, status);
        this.erroresPorFila = null;
    }

    public Map<Integer, String> getErroresPorFila() {
        return erroresPorFila;
    }

    public static ImportacionException formatoInvalido(String formato) {
        return new ImportacionException(
                "FORMATO_INVALIDO",
                String.format("El formato '%s' no es soportado. Use CSV o JSON", formato),
                HttpStatus.BAD_REQUEST
        );
    }

    public static ImportacionException archivoVacio() {
        return new ImportacionException(
                "ARCHIVO_VACIO",
                "El archivo no contiene datos para importar",
                HttpStatus.BAD_REQUEST
        );
    }

    public static ImportacionException columnasRequeridas(List<String> columnasFaltantes) {
        return new ImportacionException(
                "COLUMNAS_FALTANTES",
                String.format("Faltan las siguientes columnas requeridas: %s", String.join(", ", columnasFaltantes)),
                HttpStatus.BAD_REQUEST
        );
    }

    public static ImportacionException tamanoExcedido(long tamanoActual, long tamanoMaximo) {
        return new ImportacionException(
                "TAMANO_EXCEDIDO",
                String.format("El archivo excede el tamano maximo permitido. Actual: %d bytes, Maximo: %d bytes",
                        tamanoActual, tamanoMaximo),
                HttpStatus.BAD_REQUEST
        );
    }
}
