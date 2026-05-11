package com.inteltrack.geolocalizacion.dto;

import com.inteltrack.geolocalizacion.entity.UbicacionRegistro;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UbicacionResponse(
        Long id,
        Double latitud,
        Double longitud,
        Double altitud,
        Double precisionMetros,
        LocalDateTime fechaRegistro,
        String tipoFuente,
        Long idPersona,
        String nombrePersona,
        Long idVehiculo,
        String placaVehiculo,
        Long idCaso,
        String nombreLugar,
        String direccion,
        String ciudad,
        String pais,
        String descripcion,
        Boolean esUbicacionFrecuente,
        Boolean esPuntoInteres,
        String nivelConfianza
) {
    public static UbicacionResponse fromEntity(UbicacionRegistro u) {
        return UbicacionResponse.builder()
                .id(u.getId())
                .latitud(u.getLatitud())
                .longitud(u.getLongitud())
                .altitud(u.getAltitud())
                .precisionMetros(u.getPrecisionMetros())
                .fechaRegistro(u.getFechaRegistro())
                .tipoFuente(u.getTipoFuente().name())
                .idPersona(u.getIdPersona())
                .idVehiculo(u.getIdVehiculo())
                .idCaso(u.getIdCaso())
                .nombreLugar(u.getNombreLugar())
                .direccion(u.getDireccion())
                .ciudad(u.getCiudad())
                .pais(u.getPais())
                .descripcion(u.getDescripcion())
                .esUbicacionFrecuente(u.getEsUbicacionFrecuente())
                .esPuntoInteres(u.getEsPuntoInteres())
                .nivelConfianza(u.getNivelConfianza().name())
                .build();
    }
}
