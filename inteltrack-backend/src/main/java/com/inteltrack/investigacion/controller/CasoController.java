package com.inteltrack.investigacion.controller;

import com.inteltrack.investigacion.dto.CasoDTO;
import com.inteltrack.investigacion.dto.CasoRequest;
import com.inteltrack.investigacion.entity.Caso.EstadoCaso;
import com.inteltrack.investigacion.service.CasoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/casos")
@RequiredArgsConstructor
@Tag(name = "Casos", description = "Gestión de casos de investigación")
public class CasoController {

    private final CasoService casoService;

    @GetMapping
    @Operation(summary = "Listar todos los casos con paginación")
    public ResponseEntity<Page<CasoDTO>> listarCasos(
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(casoService.listarCasos(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un caso por ID")
    public ResponseEntity<CasoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(casoService.obtenerPorId(id));
    }

    @GetMapping("/numero/{numeroCaso}")
    @Operation(summary = "Obtener un caso por número de caso")
    public ResponseEntity<CasoDTO> obtenerPorNumero(@PathVariable String numeroCaso) {
        return ResponseEntity.ok(casoService.obtenerPorNumero(numeroCaso));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo caso")
    public ResponseEntity<CasoDTO> crearCaso(
            @Valid @RequestBody CasoRequest request,
            Authentication authentication) {
        String usuario = authentication != null ? authentication.getName() : "sistema";
        CasoDTO caso = casoService.crearCaso(request, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(caso);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un caso existente")
    public ResponseEntity<CasoDTO> actualizarCaso(
            @PathVariable Long id,
            @Valid @RequestBody CasoRequest request) {
        return ResponseEntity.ok(casoService.actualizarCaso(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un caso")
    public ResponseEntity<Void> eliminarCaso(@PathVariable Long id) {
        casoService.eliminarCaso(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar casos por término")
    public ResponseEntity<Page<CasoDTO>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(casoService.buscar(q, pageable));
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar casos activos (no cerrados ni archivados)")
    public ResponseEntity<List<CasoDTO>> listarCasosActivos() {
        return ResponseEntity.ok(casoService.listarCasosActivos());
    }

    @GetMapping("/prioritarios")
    @Operation(summary = "Listar casos prioritarios")
    public ResponseEntity<List<CasoDTO>> listarCasosPrioritarios() {
        return ResponseEntity.ok(casoService.listarCasosPrioritarios());
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar casos por estado")
    public ResponseEntity<Page<CasoDTO>> listarPorEstado(
            @PathVariable EstadoCaso estado,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(casoService.listarPorEstado(estado, pageable));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de un caso")
    public ResponseEntity<CasoDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoCaso estado) {
        return ResponseEntity.ok(casoService.cambiarEstado(id, estado));
    }

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de casos")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        return ResponseEntity.ok(casoService.obtenerEstadisticas());
    }
}
