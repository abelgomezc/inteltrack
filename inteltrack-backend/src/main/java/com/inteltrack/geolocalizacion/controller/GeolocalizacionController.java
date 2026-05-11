package com.inteltrack.geolocalizacion.controller;

import com.inteltrack.geolocalizacion.dto.*;
import com.inteltrack.geolocalizacion.entity.ZonaInteres;
import com.inteltrack.geolocalizacion.service.GeolocalizacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/geolocalizacion")
@RequiredArgsConstructor
@Slf4j
public class GeolocalizacionController {

    private final GeolocalizacionService geoService;

    // === Ubicaciones ===

    @GetMapping("/persona/{idPersona}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<UbicacionResponse>> obtenerUbicacionesPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(geoService.obtenerUbicacionesPersona(idPersona));
    }

    @GetMapping("/vehiculo/{idVehiculo}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<UbicacionResponse>> obtenerUbicacionesVehiculo(@PathVariable Long idVehiculo) {
        return ResponseEntity.ok(geoService.obtenerUbicacionesVehiculo(idVehiculo));
    }

    @GetMapping("/caso/{idCaso}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<UbicacionResponse>> obtenerUbicacionesCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(geoService.obtenerUbicacionesCaso(idCaso));
    }

    @GetMapping("/area")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<UbicacionResponse>> obtenerUbicacionesEnArea(
            @RequestParam Double latMin, @RequestParam Double latMax,
            @RequestParam Double lonMin, @RequestParam Double lonMax) {
        return ResponseEntity.ok(geoService.obtenerUbicacionesEnArea(latMin, latMax, lonMin, lonMax));
    }

    @GetMapping("/cercanas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<UbicacionResponse>> obtenerUbicacionesCercanas(
            @RequestParam Double lat, @RequestParam Double lon,
            @RequestParam(defaultValue = "1.0") Double radioKm) {
        return ResponseEntity.ok(geoService.obtenerUbicacionesCercanas(lat, lon, radioKm));
    }

    // === Heatmaps ===

    @GetMapping("/heatmap")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HeatmapPoint>> generarHeatmap(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(geoService.generarHeatmapGeneral(desde, hasta));
    }

    @GetMapping("/heatmap/persona/{idPersona}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HeatmapPoint>> generarHeatmapPersona(
            @PathVariable Long idPersona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(geoService.generarHeatmapPorPersona(idPersona, desde, hasta));
    }

    @GetMapping("/heatmap/caso/{idCaso}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HeatmapPoint>> generarHeatmapCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(geoService.generarHeatmapPorCaso(idCaso));
    }

    @GetMapping("/heatmap/zonas-calientes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HeatmapPoint>> obtenerHeatmapZonasCalientes() {
        return ResponseEntity.ok(geoService.generarHeatmapZonasCalientes());
    }

    // === Rutas y Movimiento ===

    @GetMapping("/ruta/persona/{idPersona}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<RutaMovimiento> obtenerRutaPersona(
            @PathVariable Long idPersona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(geoService.generarRutaPersona(idPersona, desde, hasta));
    }

    @GetMapping("/ruta/vehiculo/{idVehiculo}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<RutaMovimiento> obtenerRutaVehiculo(
            @PathVariable Long idVehiculo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(geoService.generarRutaVehiculo(idVehiculo, desde, hasta));
    }

    // === Análisis de Proximidad ===

    @GetMapping("/proximidad/personas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<AnalisisProximidad> analizarProximidadPersonas(
            @RequestParam Long persona1, @RequestParam Long persona2,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(geoService.analizarProximidadPersonas(persona1, persona2, desde, hasta));
    }

    @GetMapping("/proximidad/encuentros/{idPersona}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<List<AnalisisProximidad>> detectarEncuentrosSospechosos(
            @PathVariable Long idPersona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(geoService.detectarEncuentrosSospechosos(idPersona, desde, hasta));
    }

    // === Zonas de Interés ===

    @GetMapping("/zonas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<ZonaInteres>> listarZonas(Pageable pageable) {
        return ResponseEntity.ok(geoService.listarZonasActivas(pageable));
    }

    @GetMapping("/zonas/calientes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<ZonaInteres>> obtenerZonasCalientes() {
        return ResponseEntity.ok(geoService.obtenerZonasCalientes());
    }

    @PostMapping("/zonas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<ZonaInteres> crearZonaInteres(@RequestBody ZonaInteres zona) {
        return ResponseEntity.ok(geoService.crearZonaInteres(zona));
    }

    // === Estadísticas ===

    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        return ResponseEntity.ok(geoService.obtenerEstadisticasGeo());
    }

    @GetMapping("/estadisticas/persona/{idPersona}/ciudades")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Map<String, Long>> contarUbicacionesPorCiudad(@PathVariable Long idPersona) {
        return ResponseEntity.ok(geoService.contarUbicacionesPorCiudad(idPersona));
    }

    // === Datos Demo ===

    @PostMapping("/demo/generar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<String> generarDatosDemo() {
        geoService.generarDatosDemostracion();
        return ResponseEntity.ok("Datos de demostración generados exitosamente");
    }
}
