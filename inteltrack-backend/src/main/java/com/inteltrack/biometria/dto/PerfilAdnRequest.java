package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.PerfilAdn.TipoMuestra;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO para crear o actualizar un perfil de ADN.
 */
public record PerfilAdnRequest(
        Long idPersona,

        @Size(max = 20, message = "El código de ADN no puede exceder 20 caracteres")
        String codigoAdn,

        @NotNull(message = "El tipo de muestra es requerido")
        TipoMuestra tipoMuestra,

        // Loci STR individuales
        @Size(max = 10)
        String locusD3s1358,

        @Size(max = 10)
        String locusVwa,

        @Size(max = 10)
        String locusFga,

        @Size(max = 10)
        String locusD8s1179,

        @Size(max = 10)
        String locusD21s11,

        @Size(max = 10)
        String locusD18s51,

        @Size(max = 10)
        String locusD5s818,

        @Size(max = 10)
        String locusD13s317,

        @Size(max = 10)
        String locusD7s820,

        @Size(max = 10)
        String locusD16s539,

        @Size(max = 10)
        String locusTh01,

        @Size(max = 10)
        String locusTpox,

        @Size(max = 10)
        String locusCsf1po,

        @Size(max = 5)
        String locusAmelogenina,

        @Size(max = 100, message = "El origen no puede exceder 100 caracteres")
        String origen,

        @Size(max = 200, message = "El laboratorio no puede exceder 200 caracteres")
        String laboratorio,

        @Size(max = 100, message = "El analista no puede exceder 100 caracteres")
        String analista,

        Long casoOrigenId,

        LocalDate fechaAnalisis
) {}
