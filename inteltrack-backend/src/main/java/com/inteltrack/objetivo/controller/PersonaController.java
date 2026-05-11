package com.inteltrack.objetivo.controller;

import com.inteltrack.objetivo.dto.*;
import com.inteltrack.objetivo.service.PersonaService;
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
 * Controlador REST para gestión de personas objetivo.
 */
@RestController
@RequestMapping("/api/v1/personas")
@RequiredArgsConstructor
@Slf4j
public class PersonaController {

    private final PersonaService personaService;

    /**
     * Crea una nueva persona.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PersonaResponse> crear(@Valid @RequestBody PersonaRequest request) {
        log.info("POST /api/v1/personas - Creando persona");
        PersonaResponse response = personaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza una persona existente.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PersonaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PersonaRequest request) {
        log.info("PUT /api/v1/personas/{} - Actualizando persona", id);
        PersonaResponse response = personaService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene una persona por su ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PersonaResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/personas/{}", id);
        PersonaResponse response = personaService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene una persona por su cédula.
     */
    @GetMapping("/cedula/{cedula}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PersonaResponse> obtenerPorCedula(@PathVariable String cedula) {
        log.info("GET /api/v1/personas/cedula/{}", cedula);
        PersonaResponse response = personaService.obtenerPorCedula(cedula);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todas las personas con paginación.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<PersonaListResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/personas - Listando personas");
        Page<PersonaListResponse> response = personaService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca personas por término.
     */
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<PersonaListResponse>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/personas/buscar?q={}", q);
        Page<PersonaListResponse> response = personaService.buscar(q, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Búsqueda avanzada usando función de BD.
     */
    @GetMapping("/buscar-avanzado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<PersonaListResponse>> buscarAvanzado(
            @RequestParam String q,
            @RequestParam(defaultValue = "20") Integer limite) {
        log.info("GET /api/v1/personas/buscar-avanzado?q={}&limite={}", q, limite);
        List<PersonaListResponse> response = personaService.buscarAvanzado(q, limite);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina una persona.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/personas/{}", id);
        personaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // === Alias ===

    /**
     * Agrega un alias a una persona.
     */
    @PostMapping("/{personaId}/alias")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<AliasResponse> agregarAlias(
            @PathVariable Long personaId,
            @RequestBody Map<String, String> body) {
        log.info("POST /api/v1/personas/{}/alias", personaId);
        String alias = body.get("alias");
        String contexto = body.get("contexto");
        AliasResponse response = personaService.agregarAlias(personaId, alias, contexto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Obtiene los alias de una persona.
     */
    @GetMapping("/{personaId}/alias")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<AliasResponse>> obtenerAlias(@PathVariable Long personaId) {
        log.info("GET /api/v1/personas/{}/alias", personaId);
        List<AliasResponse> response = personaService.obtenerAlias(personaId);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina un alias.
     */
    @DeleteMapping("/alias/{aliasId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Void> eliminarAlias(@PathVariable Long aliasId) {
        log.info("DELETE /api/v1/personas/alias/{}", aliasId);
        personaService.eliminarAlias(aliasId);
        return ResponseEntity.noContent().build();
    }

    // === Identidades Digitales ===

    /**
     * Agrega una identidad digital.
     */
    @PostMapping("/identidades-digitales")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<IdentidadDigitalResponse> agregarIdentidadDigital(
            @Valid @RequestBody IdentidadDigitalRequest request) {
        log.info("POST /api/v1/personas/identidades-digitales");
        IdentidadDigitalResponse response = personaService.agregarIdentidadDigital(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Obtiene las identidades digitales de una persona.
     */
    @GetMapping("/{personaId}/identidades-digitales")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<IdentidadDigitalResponse>> obtenerIdentidadesDigitales(
            @PathVariable Long personaId) {
        log.info("GET /api/v1/personas/{}/identidades-digitales", personaId);
        List<IdentidadDigitalResponse> response = personaService.obtenerIdentidadesDigitales(personaId);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina una identidad digital.
     */
    @DeleteMapping("/identidades-digitales/{identidadId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Void> eliminarIdentidadDigital(@PathVariable Long identidadId) {
        log.info("DELETE /api/v1/personas/identidades-digitales/{}", identidadId);
        personaService.eliminarIdentidadDigital(identidadId);
        return ResponseEntity.noContent().build();
    }

    // === Estadísticas ===

    /**
     * Obtiene estadísticas de personas.
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/personas/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", personaService.contarTotal(),
                "riesgoBajo", personaService.contarPorNivelRiesgo("BAJO"),
                "riesgoMedio", personaService.contarPorNivelRiesgo("MEDIO"),
                "riesgoAlto", personaService.contarPorNivelRiesgo("ALTO"),
                "riesgoCritico", personaService.contarPorNivelRiesgo("CRITICO")
        );
        return ResponseEntity.ok(stats);
    }
}
