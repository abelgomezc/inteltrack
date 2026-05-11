package com.inteltrack.grafo.controller;

import com.inteltrack.grafo.dto.GrafoResponse;
import com.inteltrack.grafo.dto.RelacionRequest;
import com.inteltrack.grafo.entity.RelacionPersona;
import com.inteltrack.grafo.service.GrafoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador REST para visualización y gestión de grafos de relaciones.
 */
@RestController
@RequestMapping("/api/v1/grafo")
@RequiredArgsConstructor
@Slf4j
public class GrafoController {

    private final GrafoService grafoService;

    /**
     * Obtiene el grafo de relaciones de una persona.
     */
    @GetMapping("/persona/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<GrafoResponse> obtenerGrafoPersona(
            @PathVariable Long id,
            @RequestParam(defaultValue = "2") int profundidad) {
        log.info("GET /api/v1/grafo/persona/{} - profundidad: {}", id, profundidad);

        // Limitar profundidad para evitar grafos muy grandes
        profundidad = Math.min(profundidad, 4);

        GrafoResponse grafo = grafoService.obtenerGrafoPersona(id, profundidad);
        return ResponseEntity.ok(grafo);
    }

    /**
     * Obtiene el grafo completo de relaciones (limitado).
     */
    @GetMapping("/completo")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<GrafoResponse> obtenerGrafoCompleto(
            @RequestParam(defaultValue = "100") int limite) {
        log.info("GET /api/v1/grafo/completo - limite: {}", limite);

        // Limitar para evitar respuestas muy grandes
        limite = Math.min(limite, 500);

        GrafoResponse grafo = grafoService.obtenerGrafoCompleto(limite);
        return ResponseEntity.ok(grafo);
    }

    /**
     * Crea una nueva relación entre personas.
     */
    @PostMapping("/relacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<RelacionPersona> crearRelacion(@Valid @RequestBody RelacionRequest request) {
        log.info("POST /api/v1/grafo/relacion - {} <-> {}",
                request.getIdPersonaA(), request.getIdPersonaB());
        RelacionPersona relacion = grafoService.crearRelacion(request);
        return ResponseEntity.ok(relacion);
    }

    /**
     * Elimina una relación.
     */
    @DeleteMapping("/relacion/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminarRelacion(@PathVariable Long id) {
        log.info("DELETE /api/v1/grafo/relacion/{}", id);
        grafoService.eliminarRelacion(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene estadísticas del grafo.
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/grafo/estadisticas");
        Map<String, Object> stats = grafoService.obtenerEstadisticas();
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene los tipos de relación disponibles.
     */
    @GetMapping("/tipos-relacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<RelacionPersona.TipoRelacion[]> obtenerTiposRelacion() {
        log.info("GET /api/v1/grafo/tipos-relacion");
        return ResponseEntity.ok(RelacionPersona.TipoRelacion.values());
    }
}
