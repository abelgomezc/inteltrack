package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.TipoBiometria;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO para solicitar una comparación biométrica.
 */
public record ComparacionRequest(
        @NotNull(message = "El tipo de biometría es requerido")
        TipoBiometria tipoBiometria,

        @NotNull(message = "El ID de la primera muestra es requerido")
        Long idMuestra1,

        @NotNull(message = "El ID de la segunda muestra es requerido")
        Long idMuestra2,

        BigDecimal umbral,

        String notas
) {}
