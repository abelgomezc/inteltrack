package com.inteltrack.biometria.controller;

import com.inteltrack.biometria.dto.HuellaDactilarRequest;
import com.inteltrack.biometria.dto.HuellaDactilarResponse;
import com.inteltrack.biometria.dto.ResultadoComparacion;
import com.inteltrack.biometria.service.HuellaDactilarService;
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
 * Controlador REST para gestión de huellas dactilares.
 */
@RestController
@RequestMapping("/api/v1/biometria/huellas")
@RequiredArgsConstructor
@Slf4j
public class HuellaDactilarController {

    private final HuellaDactilarService huellaService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<HuellaDactilarResponse> crear(@Valid @RequestBody HuellaDactilarRequest request) {
        log.info("POST /api/v1/biometria/huellas - Creando huella dactilar");
        HuellaDactilarResponse response = huellaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<HuellaDactilarResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody HuellaDactilarRequest request) {
        log.info("PUT /api/v1/biometria/huellas/{}", id);
        HuellaDactilarResponse response = huellaService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<HuellaDactilarResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/biometria/huellas/{}", id);
        HuellaDactilarResponse response = huellaService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<HuellaDactilarResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/biometria/huellas");
        Page<HuellaDactilarResponse> response = huellaService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<HuellaDactilarResponse>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/biometria/huellas/buscar?q={}", q);
        Page<HuellaDactilarResponse> response = huellaService.buscar(q, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/persona/{personaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HuellaDactilarResponse>> obtenerPorPersona(@PathVariable Long personaId) {
        log.info("GET /api/v1/biometria/huellas/persona/{}", personaId);
        List<HuellaDactilarResponse> response = huellaService.obtenerPorPersona(personaId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/caso/{casoId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HuellaDactilarResponse>> obtenerPorCaso(@PathVariable Long casoId) {
        log.info("GET /api/v1/biometria/huellas/caso/{}", casoId);
        List<HuellaDactilarResponse> response = huellaService.obtenerPorCaso(casoId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/no-identificadas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<HuellaDactilarResponse>> obtenerNoIdentificadas() {
        log.info("GET /api/v1/biometria/huellas/no-identificadas");
        List<HuellaDactilarResponse> response = huellaService.obtenerNoIdentificadas();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/comparar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<ResultadoComparacion>> compararHuella(
            @RequestBody Map<String, Object> body) {
        String hashMinutiae = (String) body.get("hashMinutiae");
        Double umbral = body.get("umbral") != null ? ((Number) body.get("umbral")).doubleValue() : null;

        log.info("POST /api/v1/biometria/huellas/comparar");
        List<ResultadoComparacion> response = huellaService.compararHuella(hashMinutiae, umbral);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{huellaId}/asignar/{personaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<HuellaDactilarResponse> asignarAPersona(
            @PathVariable Long huellaId,
            @PathVariable Long personaId) {
        log.info("PUT /api/v1/biometria/huellas/{}/asignar/{}", huellaId, personaId);
        HuellaDactilarResponse response = huellaService.asignarAPersona(huellaId, personaId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/biometria/huellas/{}", id);
        huellaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/biometria/huellas/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", huellaService.contarTotal(),
                "noIdentificadas", huellaService.contarNoIdentificadas()
        );
        return ResponseEntity.ok(stats);
    }
}
