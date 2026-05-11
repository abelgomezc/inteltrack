package com.inteltrack.objetivo.controller;

import com.inteltrack.objetivo.dto.EmpresaRequest;
import com.inteltrack.objetivo.dto.EmpresaResponse;
import com.inteltrack.objetivo.service.EmpresaService;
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
 * Controlador REST para gestión de empresas.
 */
@RestController
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
@Slf4j
public class EmpresaController {

    private final EmpresaService empresaService;

    /**
     * Crea una nueva empresa.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<EmpresaResponse> crear(@Valid @RequestBody EmpresaRequest request) {
        log.info("POST /api/v1/empresas - Creando empresa: {}", request.razonSocial());
        EmpresaResponse response = empresaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza una empresa existente.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<EmpresaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EmpresaRequest request) {
        log.info("PUT /api/v1/empresas/{} - Actualizando empresa", id);
        EmpresaResponse response = empresaService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene una empresa por su ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<EmpresaResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/empresas/{}", id);
        EmpresaResponse response = empresaService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene una empresa por su RUC.
     */
    @GetMapping("/ruc/{ruc}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<EmpresaResponse> obtenerPorRuc(@PathVariable String ruc) {
        log.info("GET /api/v1/empresas/ruc/{}", ruc);
        EmpresaResponse response = empresaService.obtenerPorRuc(ruc);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todas las empresas con paginación.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<EmpresaResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/empresas - Listando empresas");
        Page<EmpresaResponse> response = empresaService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca empresas por término.
     */
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<EmpresaResponse>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/empresas/buscar?q={}", q);
        Page<EmpresaResponse> response = empresaService.buscar(q, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene empresas fachada.
     */
    @GetMapping("/fachada")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<List<EmpresaResponse>> obtenerEmpresasFachada() {
        log.info("GET /api/v1/empresas/fachada");
        List<EmpresaResponse> response = empresaService.buscarEmpresasFachada();
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina una empresa.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/empresas/{}", id);
        empresaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene estadísticas de empresas.
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/empresas/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", empresaService.contarTotal(),
                "empresasFachada", empresaService.contarEmpresasFachada()
        );
        return ResponseEntity.ok(stats);
    }
}
