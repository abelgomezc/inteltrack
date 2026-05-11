package com.inteltrack.config.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion relacionada con operaciones de biometria (huellas, ADN).
 */
public class BiometriaException extends IntelTrackException {

    public BiometriaException(String mensaje) {
        super("ERROR_BIOMETRIA", mensaje, HttpStatus.BAD_REQUEST);
    }

    public BiometriaException(String codigo, String mensaje, HttpStatus status) {
        super(codigo, mensaje, status);
    }

    public static BiometriaException huellaNoEncontrada(Long id) {
        return new BiometriaException(
                "HUELLA_NO_ENCONTRADA",
                String.format("La huella dactilar con ID %d no existe", id),
                HttpStatus.NOT_FOUND
        );
    }

    public static BiometriaException huellaNoEncontradaPorCodigo(String codigo) {
        return new BiometriaException(
                "HUELLA_NO_ENCONTRADA",
                String.format("La huella dactilar con codigo '%s' no existe", codigo),
                HttpStatus.NOT_FOUND
        );
    }

    public static BiometriaException adnNoEncontrado(Long id) {
        return new BiometriaException(
                "ADN_NO_ENCONTRADO",
                String.format("El perfil de ADN con ID %d no existe", id),
                HttpStatus.NOT_FOUND
        );
    }

    public static BiometriaException adnNoEncontradoPorCodigo(String codigo) {
        return new BiometriaException(
                "ADN_NO_ENCONTRADO",
                String.format("El perfil de ADN con codigo '%s' no existe", codigo),
                HttpStatus.NOT_FOUND
        );
    }

    public static BiometriaException hashInvalido() {
        return new BiometriaException(
                "HASH_INVALIDO",
                "El hash de minutiae proporcionado no tiene un formato valido",
                HttpStatus.BAD_REQUEST
        );
    }

    public static BiometriaException perfilAdnIncompleto() {
        return new BiometriaException(
                "PERFIL_ADN_INCOMPLETO",
                "El perfil de ADN debe contener al menos los loci principales",
                HttpStatus.BAD_REQUEST
        );
    }
}
