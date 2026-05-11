package com.inteltrack.biometria.controller;

import com.inteltrack.biometria.dto.ComparacionAdnRequest;
import com.inteltrack.biometria.dto.PerfilAdnRequest;
import com.inteltrack.biometria.dto.PerfilAdnResponse;
import com.inteltrack.biometria.dto.ResultadoComparacion;
import com.inteltrack.biometria.service.PerfilAdnService;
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
 * Controlador REST para gestión de perfiles de ADN.
 */
@RestController
@RequestMapping("/api/v1/biometria/adn")
@RequiredArgsConstructor
@Slf4j
public class PerfilAdnController {

    private final PerfilAdnService adnService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PerfilAdnResponse> crear(@Valid @RequestBody PerfilAdnRequest request) {
        log.info("POST /api/v1/biometria/adn - Creando perfil de ADN");
        PerfilAdnResponse response = adnService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PerfilAdnResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PerfilAdnRequest request) {
        log.info("PUT /api/v1/biometria/adn/{}", id);
        PerfilAdnResponse response = adnService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PerfilAdnResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/biometria/adn/{}", id);
        PerfilAdnResponse response = adnService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/codigo/{codigoAdn}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<PerfilAdnResponse> obtenerPorCodigo(@PathVariable String codigoAdn) {
        log.info("GET /api/v1/biometria/adn/codigo/{}", codigoAdn);
        PerfilAdnResponse response = adnService.obtenerPorCodigoAdn(codigoAdn);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<PerfilAdnResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/biometria/adn");
        Page<PerfilAdnResponse> response = adnService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<PerfilAdnResponse>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/biometria/adn/buscar?q={}", q);
        Page<PerfilAdnResponse> response = adnService.buscar(q, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/persona/{personaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<PerfilAdnResponse>> obtenerPorPersona(@PathVariable Long personaId) {
        log.info("GET /api/v1/biometria/adn/persona/{}", personaId);
        List<PerfilAdnResponse> response = adnService.obtenerPorPersona(personaId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/caso/{casoId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<PerfilAdnResponse>> obtenerPorCaso(@PathVariable Long casoId) {
        log.info("GET /api/v1/biometria/adn/caso/{}", casoId);
        List<PerfilAdnResponse> response = adnService.obtenerPorCaso(casoId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/no-identificadas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<PerfilAdnResponse>> obtenerMuestrasNoIdentificadas() {
        log.info("GET /api/v1/biometria/adn/no-identificadas");
        List<PerfilAdnResponse> response = adnService.obtenerMuestrasNoIdentificadas();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/comparar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<ResultadoComparacion>> compararAdn(
            @RequestBody ComparacionAdnRequest request) {
        log.info("POST /api/v1/biometria/adn/comparar - Comparando loci STR");
        List<ResultadoComparacion> response = adnService.compararAdn(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{perfilId}/asignar/{personaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<PerfilAdnResponse> asignarAPersona(
            @PathVariable Long perfilId,
            @PathVariable Long personaId) {
        log.info("PUT /api/v1/biometria/adn/{}/asignar/{}", perfilId, personaId);
        PerfilAdnResponse response = adnService.asignarAPersona(perfilId, personaId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/biometria/adn/{}", id);
        adnService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/biometria/adn/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", adnService.contarTotal(),
                "noIdentificadas", adnService.contarMuestrasNoIdentificadas()
        );
        return ResponseEntity.ok(stats);
    }
}
