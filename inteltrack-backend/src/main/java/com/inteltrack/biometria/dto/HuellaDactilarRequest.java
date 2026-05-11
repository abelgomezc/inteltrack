package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.HuellaDactilar.CalidadHuella;
import com.inteltrack.biometria.entity.HuellaDactilar.TipoDedo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTO para crear o actualizar una huella dactilar.
 */
public record HuellaDactilarRequest(
        Long idPersona,

        @Size(max = 20, message = "El código de huella no puede exceder 20 caracteres")
        String codigoHuella,

        @NotNull(message = "El tipo de dedo es requerido")
        TipoDedo dedo,

        @NotBlank(message = "El hash de minutiae es requerido")
        @Size(max = 128, message = "El hash no puede exceder 128 caracteres")
        String hashMinutiae,

        String plantillaBase64,

        CalidadHuella calidad,

        @Size(max = 50, message = "El tipo de sensor no puede exceder 50 caracteres")
        String tipoSensor,

        @Size(max = 100, message = "El origen no puede exceder 100 caracteres")
        String origen,

        Long casoOrigenId,

        LocalDateTime fechaRegistro,

        @Size(max = 100, message = "El registrador no puede exceder 100 caracteres")
        String registradoPor
) {}
