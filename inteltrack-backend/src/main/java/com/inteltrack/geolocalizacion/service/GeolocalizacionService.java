package com.inteltrack.geolocalizacion.service;

import com.inteltrack.geolocalizacion.dto.*;
import com.inteltrack.geolocalizacion.entity.UbicacionRegistro;
import com.inteltrack.geolocalizacion.entity.ZonaInteres;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface GeolocalizacionService {

    // === Ubicaciones ===
    UbicacionResponse registrarUbicacion(UbicacionRegistro ubicacion);

    List<UbicacionResponse> obtenerUbicacionesPersona(Long idPersona);

    List<UbicacionResponse> obtenerUbicacionesVehiculo(Long idVehiculo);

    List<UbicacionResponse> obtenerUbicacionesCaso(Long idCaso);

    List<UbicacionResponse> obtenerUbicacionesEnArea(Double latMin, Double latMax, Double lonMin, Double lonMax);

    List<UbicacionResponse> obtenerUbicacionesCercanas(Double latitud, Double longitud, Double radioKm);

    // === Heatmap ===
    List<HeatmapPoint> generarHeatmapGeneral(LocalDateTime desde, LocalDateTime hasta);

    List<HeatmapPoint> generarHeatmapPorPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta);

    List<HeatmapPoint> generarHeatmapPorCaso(Long idCaso);

    List<HeatmapPoint> generarHeatmapZonasCalientes();

    // === Rutas y Movimiento ===
    RutaMovimiento generarRutaPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta);

    RutaMovimiento generarRutaVehiculo(Long idVehiculo, LocalDateTime desde, LocalDateTime hasta);

    List<RutaMovimiento> obtenerRutasFrecuentes(Long idPersona);

    // === Análisis de Proximidad ===
    AnalisisProximidad analizarProximidadPersonas(Long idPersona1, Long idPersona2, LocalDateTime desde, LocalDateTime hasta);

    List<AnalisisProximidad> detectarEncuentrosSospechosos(Long idPersona, LocalDateTime desde, LocalDateTime hasta);

    List<AnalisisProximidad> detectarCoincidenciasEnZona(Long idZona, LocalDateTime desde, LocalDateTime hasta);

    // === Zonas de Interés ===
    ZonaInteres crearZonaInteres(ZonaInteres zona);

    List<ZonaInteres> obtenerZonasCalientes();

    List<ZonaInteres> obtenerZonasPorCaso(Long idCaso);

    Page<ZonaInteres> listarZonasActivas(Pageable pageable);

    void actualizarPuntuacionCalor(Long idZona);

    // === Estadísticas ===
    Map<String, Object> obtenerEstadisticasGeo();

    Map<String, Long> contarUbicacionesPorCiudad(Long idPersona);

    // === Datos de demostración ===
    void generarDatosDemostracion();
}
