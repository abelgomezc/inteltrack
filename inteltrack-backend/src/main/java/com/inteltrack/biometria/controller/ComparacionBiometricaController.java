package com.inteltrack.biometria.controller;

import com.inteltrack.biometria.dto.ComparacionBiometricaResponse;
import com.inteltrack.biometria.dto.ComparacionRequest;
import com.inteltrack.biometria.entity.TipoBiometria;
import com.inteltrack.biometria.service.ComparacionBiometricaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestión de comparaciones biométricas.
 */
@RestController
@RequestMapping("/api/v1/biometria/comparaciones")
@RequiredArgsConstructor
@Slf4j
public class ComparacionBiometricaController {

    private final ComparacionBiometricaService comparacionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<ComparacionBiometricaResponse> realizarComparacion(
            @Valid @RequestBody ComparacionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("POST /api/v1/biometria/comparaciones - Realizando comparación tipo: {}", request.tipoBiometria());
        String usuario = userDetails != null ? userDetails.getUsername() : "sistema";
        ComparacionBiometricaResponse response = comparacionService.realizarComparacion(request, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<ComparacionBiometricaResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/biometria/comparaciones/{}", id);
        ComparacionBiometricaResponse response = comparacionService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<ComparacionBiometricaResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaComparacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/biometria/comparaciones");
        Page<ComparacionBiometricaResponse> response = comparacionService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tipo/{tipo}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<ComparacionBiometricaResponse>> listarPorTipo(
            @PathVariable TipoBiometria tipo,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/biometria/comparaciones/tipo/{}", tipo);
        Page<ComparacionBiometricaResponse> response = comparacionService.listarPorTipo(tipo, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/coincidencias")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<ComparacionBiometricaResponse>> listarCoincidencias(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/biometria/comparaciones/coincidencias");
        Page<ComparacionBiometricaResponse> response = comparacionService.listarCoincidencias(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pendientes-validacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Page<ComparacionBiometricaResponse>> listarPendientesValidacion(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/biometria/comparaciones/pendientes-validacion");
        Page<ComparacionBiometricaResponse> response = comparacionService.listarPendientesValidacion(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/muestra/{idMuestra}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<ComparacionBiometricaResponse>> obtenerPorMuestra(@PathVariable Long idMuestra) {
        log.info("GET /api/v1/biometria/comparaciones/muestra/{}", idMuestra);
        List<ComparacionBiometricaResponse> response = comparacionService.obtenerPorMuestra(idMuestra);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rango-fechas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<ComparacionBiometricaResponse>> obtenerPorRangoFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/biometria/comparaciones/rango-fechas?desde={}&hasta={}", desde, hasta);
        Page<ComparacionBiometricaResponse> response = comparacionService.obtenerPorRangoFechas(desde, hasta, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/validar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<ComparacionBiometricaResponse> validarComparacion(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("PUT /api/v1/biometria/comparaciones/{}/validar", id);
        String validadoPor = userDetails != null ? userDetails.getUsername() : "sistema";
        ComparacionBiometricaResponse response = comparacionService.validarComparacion(id, validadoPor);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/biometria/comparaciones/{}", id);
        comparacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/biometria/comparaciones/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", comparacionService.contarTotal(),
                "coincidencias", comparacionService.contarCoincidencias(),
                "pendientesValidacion", comparacionService.contarPendientesValidacion(),
                "porTipo", comparacionService.contarPorTipo(),
                "promedioCoincidencia", comparacionService.promedioCoincidencias() != null ?
                        comparacionService.promedioCoincidencias() : 0.0
        );
        return ResponseEntity.ok(stats);
    }
}
