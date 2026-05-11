package com.inteltrack.objetivo.controller;

import com.inteltrack.objetivo.dto.VehiculoRequest;
import com.inteltrack.objetivo.dto.VehiculoResponse;
import com.inteltrack.objetivo.service.VehiculoService;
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
 * Controlador REST para gestión de vehículos.
 */
@RestController
@RequestMapping("/api/v1/vehiculos")
@RequiredArgsConstructor
@Slf4j
public class VehiculoController {

    private final VehiculoService vehiculoService;

    /**
     * Crea un nuevo vehículo.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<VehiculoResponse> crear(@Valid @RequestBody VehiculoRequest request) {
        log.info("POST /api/v1/vehiculos - Creando vehículo con placa: {}", request.placa());
        VehiculoResponse response = vehiculoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza un vehículo existente.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<VehiculoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody VehiculoRequest request) {
        log.info("PUT /api/v1/vehiculos/{} - Actualizando vehículo", id);
        VehiculoResponse response = vehiculoService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene un vehículo por su ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<VehiculoResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/vehiculos/{}", id);
        VehiculoResponse response = vehiculoService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene un vehículo por su placa.
     */
    @GetMapping("/placa/{placa}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<VehiculoResponse> obtenerPorPlaca(@PathVariable String placa) {
        log.info("GET /api/v1/vehiculos/placa/{}", placa);
        VehiculoResponse response = vehiculoService.obtenerPorPlaca(placa);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todos los vehículos con paginación.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<VehiculoResponse>> listar(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/v1/vehiculos - Listando vehículos");
        Page<VehiculoResponse> response = vehiculoService.listar(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca vehículos por término.
     */
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<VehiculoResponse>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/vehiculos/buscar?q={}", q);
        Page<VehiculoResponse> response = vehiculoService.buscar(q, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene vehículos robados.
     */
    @GetMapping("/robados")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<VehiculoResponse>> obtenerVehiculosRobados() {
        log.info("GET /api/v1/vehiculos/robados");
        List<VehiculoResponse> response = vehiculoService.buscarVehiculosRobados();
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene vehículos de un propietario.
     */
    @GetMapping("/propietario/{propietarioId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<VehiculoResponse>> obtenerPorPropietario(@PathVariable Long propietarioId) {
        log.info("GET /api/v1/vehiculos/propietario/{}", propietarioId);
        List<VehiculoResponse> response = vehiculoService.obtenerPorPropietario(propietarioId);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene vehículos de una empresa.
     */
    @GetMapping("/empresa/{empresaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<VehiculoResponse>> obtenerPorEmpresa(@PathVariable Long empresaId) {
        log.info("GET /api/v1/vehiculos/empresa/{}", empresaId);
        List<VehiculoResponse> response = vehiculoService.obtenerPorEmpresa(empresaId);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina un vehículo.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/vehiculos/{}", id);
        vehiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene estadísticas de vehículos.
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/vehiculos/estadisticas");
        Map<String, Object> stats = Map.of(
                "total", vehiculoService.contarTotal(),
                "vehiculosRobados", vehiculoService.contarVehiculosRobados()
        );
        return ResponseEntity.ok(stats);
    }
}
