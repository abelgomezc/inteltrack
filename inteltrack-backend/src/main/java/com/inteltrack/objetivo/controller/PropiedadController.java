package com.inteltrack.objetivo.controller;

import com.inteltrack.objetivo.dto.PropiedadRequest;
import com.inteltrack.objetivo.dto.PropiedadResponse;
import com.inteltrack.objetivo.service.PropiedadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestión de propiedades.
 */
@RestController
@RequestMapping("/api/v1/propiedades")
@RequiredArgsConstructor
@Slf4j
public class PropiedadController {

    private final PropiedadService propiedadService;

    /**
     * Crea una nueva propiedad.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PropiedadResponse> crear(@Valid @RequestBody PropiedadRequest request) {
        log.info("POST /api/v1/propiedades - Creando propiedad tipo: {}", request.tipo());
        PropiedadResponse response = propiedadService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza una propiedad existente.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PropiedadResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PropiedadRequest request) {
        log.info("PUT /api/v1/propiedades/{} - Actualizando propiedad", id);
        PropiedadResponse response = propiedadService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene una propiedad por su ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PropiedadResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/propiedades/{}", id);
        PropiedadResponse response = propiedadService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todas las propiedades con paginación.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<PropiedadResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/propiedades - Listando propiedades");
        Page<PropiedadResponse> response = propiedadService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca propiedades por término.
     */
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<PropiedadResponse>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/propiedades/buscar?q={}", q);
        Page<PropiedadResponse> response = propiedadService.buscar(q, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene propiedades de un propietario.
     */
    @GetMapping("/propietario/{propietarioId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<PropiedadResponse>> obtenerPorPropietario(@PathVariable Long propietarioId) {
        log.info("GET /api/v1/propiedades/propietario/{}", propietarioId);
        List<PropiedadResponse> response = propiedadService.obtenerPorPropietario(propietarioId);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene propiedades de una empresa.
     */
    @GetMapping("/empresa/{empresaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<PropiedadResponse>> obtenerPorEmpresa(@PathVariable Long empresaId) {
        log.info("GET /api/v1/propiedades/empresa/{}", empresaId);
        List<PropiedadResponse> response = propiedadService.obtenerPorEmpresa(empresaId);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina una propiedad.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/propiedades/{}", id);
        propiedadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene estadísticas de propiedades.
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/propiedades/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", propiedadService.contarTotal()
        );
        return ResponseEntity.ok(stats);
    }
}
