package com.inteltrack.biometria.dto;

import com.inteltrack.biometria.entity.HuellaDactilar;
import com.inteltrack.biometria.entity.HuellaDactilar.CalidadHuella;
import com.inteltrack.biometria.entity.HuellaDactilar.TipoDedo;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * DTO para respuestas con información de huella dactilar.
 */
@Builder
public record HuellaDactilarResponse(
        Long id,
        String codigoHuella,
        PersonaResumen persona,
        TipoDedo dedo,
        String hashMinutiae,
        String plantillaBase64,
        CalidadHuella calidad,
        String tipoSensor,
        String origen,
        Long casoOrigenId,
        LocalDateTime fechaRegistro,
        String registradoPor,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static HuellaDactilarResponse fromEntity(HuellaDactilar huella) {
        return HuellaDactilarResponse.builder()
                .id(huella.getId())
                .codigoHuella(huella.getCodigoHuella())
                .persona(huella.getPersona() != null ?
                        new PersonaResumen(
                                huella.getPersona().getId(),
                                huella.getPersona().getNombreCompleto(),
                                huella.getPersona().getCedula()
                        ) : null)
                .dedo(huella.getDedo())
                .hashMinutiae(huella.getHashMinutiae())
                .plantillaBase64(huella.getPlantillaBase64())
                .calidad(huella.getCalidad())
                .tipoSensor(huella.getTipoSensor())
                .origen(huella.getOrigen())
                .casoOrigenId(huella.getCasoOrigen() != null ? huella.getCasoOrigen().getId() : null)
                .fechaRegistro(huella.getFechaRegistro())
                .registradoPor(huella.getRegistradoPor())
                .fechaCreacion(huella.getFechaCreacion())
                .fechaActualizacion(huella.getFechaActualizacion())
                .build();
    }

    public record PersonaResumen(Long id, String nombreCompleto, String cedula) {}
}
