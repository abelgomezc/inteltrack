package com.inteltrack.timeline.controller;

import com.inteltrack.timeline.dto.CorrelacionTemporal;
import com.inteltrack.timeline.dto.TimelineResponse;
import com.inteltrack.timeline.entity.EventoTimeline;
import com.inteltrack.timeline.service.TimelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/timeline")
@RequiredArgsConstructor
@Tag(name = "Timeline", description = "Gestión de línea de tiempo de eventos")
public class TimelineController {

    private final TimelineService timelineService;

    @PostMapping
    @Operation(summary = "Crear evento en timeline")
    public ResponseEntity<TimelineResponse> crear(@RequestBody EventoTimeline evento) {
        return ResponseEntity.ok(timelineService.crear(evento));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener evento por ID")
    public ResponseEntity<TimelineResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(timelineService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar evento")
    public ResponseEntity<TimelineResponse> actualizar(
            @PathVariable Long id,
            @RequestBody EventoTimeline evento) {
        return ResponseEntity.ok(timelineService.actualizar(id, evento));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar evento")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        timelineService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Consultas por entidad ============

    @GetMapping("/caso/{idCaso}")
    @Operation(summary = "Obtener timeline de un caso")
    public ResponseEntity<List<TimelineResponse>> obtenerPorCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(timelineService.obtenerPorCaso(idCaso));
    }

    @GetMapping("/persona/{idPersona}")
    @Operation(summary = "Obtener timeline de una persona")
    public ResponseEntity<List<TimelineResponse>> obtenerPorPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(timelineService.obtenerPorPersona(idPersona));
    }

    @GetMapping("/empresa/{idEmpresa}")
    @Operation(summary = "Obtener timeline de una empresa")
    public ResponseEntity<List<TimelineResponse>> obtenerPorEmpresa(@PathVariable Long idEmpresa) {
        return ResponseEntity.ok(timelineService.obtenerPorEmpresa(idEmpresa));
    }

    @GetMapping("/vehiculo/{idVehiculo}")
    @Operation(summary = "Obtener timeline de un vehículo")
    public ResponseEntity<List<TimelineResponse>> obtenerPorVehiculo(@PathVariable Long idVehiculo) {
        return ResponseEntity.ok(timelineService.obtenerPorVehiculo(idVehiculo));
    }

    // ============ Consultas por fecha ============

    @GetMapping("/rango")
    @Operation(summary = "Obtener eventos por rango de fechas")
    public ResponseEntity<List<TimelineResponse>> obtenerPorRangoFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(timelineService.obtenerPorRangoFechas(desde, hasta));
    }

    @GetMapping("/persona/{idPersona}/rango")
    @Operation(summary = "Obtener timeline de persona por rango de fechas")
    public ResponseEntity<List<TimelineResponse>> obtenerPorPersonaYFechas(
            @PathVariable Long idPersona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(timelineService.obtenerPorPersonaYFechas(idPersona, desde, hasta));
    }

    @GetMapping("/caso/{idCaso}/rango")
    @Operation(summary = "Obtener timeline de caso por rango de fechas")
    public ResponseEntity<List<TimelineResponse>> obtenerPorCasoYFechas(
            @PathVariable Long idCaso,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(timelineService.obtenerPorCasoYFechas(idCaso, desde, hasta));
    }

    // ============ Búsqueda ============

    @GetMapping("/buscar")
    @Operation(summary = "Buscar eventos por término")
    public ResponseEntity<Page<TimelineResponse>> buscar(
            @RequestParam String termino,
            Pageable pageable) {
        return ResponseEntity.ok(timelineService.buscar(termino, pageable));
    }

    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Obtener eventos por tipo")
    public ResponseEntity<Page<TimelineResponse>> obtenerPorTipo(
            @PathVariable EventoTimeline.TipoEvento tipo,
            Pageable pageable) {
        return ResponseEntity.ok(timelineService.obtenerPorTipoEvento(tipo, pageable));
    }

    // ============ Eventos geográficos ============

    @GetMapping("/con-ubicacion")
    @Operation(summary = "Obtener eventos con ubicación geográfica")
    public ResponseEntity<List<TimelineResponse>> obtenerEventosConUbicacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(timelineService.obtenerEventosConUbicacion(desde, hasta));
    }

    @GetMapping("/cercanos")
    @Operation(summary = "Obtener eventos cercanos a una ubicación")
    public ResponseEntity<List<TimelineResponse>> obtenerEventosCercanos(
            @RequestParam Double latitud,
            @RequestParam Double longitud,
            @RequestParam(defaultValue = "5.0") Double radioKm) {
        return ResponseEntity.ok(timelineService.obtenerEventosCercanos(latitud, longitud, radioKm));
    }

    // ============ Análisis de correlación ============

    @PostMapping("/correlacion")
    @Operation(summary = "Analizar correlación temporal entre personas")
    public ResponseEntity<CorrelacionTemporal> analizarCorrelacion(
            @RequestBody List<Long> idsPersonas,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(timelineService.analizarCorrelacion(idsPersonas, desde, hasta));
    }

    @GetMapping("/correlacion/caso/{idCaso}")
    @Operation(summary = "Analizar correlación temporal de eventos de un caso")
    public ResponseEntity<CorrelacionTemporal> analizarCorrelacionCaso(
            @PathVariable Long idCaso,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(timelineService.analizarCorrelacionCaso(idCaso, desde, hasta));
    }

    // ============ Estadísticas ============

    @GetMapping("/estadisticas/tipo")
    @Operation(summary = "Obtener estadísticas por tipo de evento")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticasPorTipo() {
        return ResponseEntity.ok(timelineService.obtenerEstadisticasPorTipo());
    }

    @GetMapping("/estadisticas/persona/{idPersona}")
    @Operation(summary = "Contar eventos de una persona")
    public ResponseEntity<Long> contarEventosPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(timelineService.contarEventosPersona(idPersona));
    }

    @GetMapping("/estadisticas/caso/{idCaso}")
    @Operation(summary = "Contar eventos de un caso")
    public ResponseEntity<Long> contarEventosCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(timelineService.contarEventosCaso(idCaso));
    }

    // ============ Verificación ============

    @PostMapping("/{id}/verificar")
    @Operation(summary = "Verificar un evento")
    public ResponseEntity<TimelineResponse> verificarEvento(
            @PathVariable Long id,
            @RequestParam String verificadoPor) {
        return ResponseEntity.ok(timelineService.verificarEvento(id, verificadoPor));
    }

    // ============ Demo ============

    @PostMapping("/demo/generar")
    @Operation(summary = "Generar datos demo de timeline")
    public ResponseEntity<Map<String, String>> generarDatosDemo(
            @RequestParam(defaultValue = "200") int cantidad) {
        timelineService.generarDatosDemo(cantidad);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Se generaron " + cantidad + " eventos de timeline",
                "estado", "completado"
        ));
    }
}
