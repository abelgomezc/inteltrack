package com.inteltrack.investigacion.controller;

import com.inteltrack.investigacion.dto.InvestigacionDTO;
import com.inteltrack.investigacion.dto.InvestigacionRequest;
import com.inteltrack.investigacion.entity.Investigacion.EstadoInvestigacion;
import com.inteltrack.investigacion.entity.Investigacion.PrioridadInvestigacion;
import com.inteltrack.investigacion.service.InvestigacionService;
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
@RequestMapping("/api/v1/investigaciones")
@RequiredArgsConstructor
@Tag(name = "Investigaciones", description = "Gestion de investigaciones")
public class InvestigacionController {

    private final InvestigacionService investigacionService;

    @GetMapping
    @Operation(summary = "Listar todas las investigaciones con paginacion y filtros")
    public ResponseEntity<Page<InvestigacionDTO>> listarInvestigaciones(
            @RequestParam(required = false) EstadoInvestigacion estado,
            @RequestParam(required = false) PrioridadInvestigacion prioridad,
            @RequestParam(required = false) String buscar,
            @PageableDefault(size = 10, sort = "fechaInicio", direction = Sort.Direction.DESC) Pageable pageable) {

        if (buscar != null && !buscar.isEmpty()) {
            return ResponseEntity.ok(investigacionService.buscar(buscar, pageable));
        }

        if (estado != null || prioridad != null) {
            return ResponseEntity.ok(investigacionService.listarConFiltros(estado, prioridad, pageable));
        }

        return ResponseEntity.ok(investigacionService.listarInvestigaciones(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una investigacion por ID")
    public ResponseEntity<InvestigacionDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(investigacionService.obtenerPorId(id));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener una investigacion por codigo")
    public ResponseEntity<InvestigacionDTO> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(investigacionService.obtenerPorCodigo(codigo));
    }

    @PostMapping
    @Operation(summary = "Crear una nueva investigacion")
    public ResponseEntity<InvestigacionDTO> crearInvestigacion(
            @Valid @RequestBody InvestigacionRequest request,
            Authentication authentication) {
        String usuario = authentication != null ? authentication.getName() : "sistema";
        InvestigacionDTO inv = investigacionService.crearInvestigacion(request, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(inv);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una investigacion existente")
    public ResponseEntity<InvestigacionDTO> actualizarInvestigacion(
            @PathVariable Long id,
            @Valid @RequestBody InvestigacionRequest request) {
        return ResponseEntity.ok(investigacionService.actualizarInvestigacion(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una investigacion")
    public ResponseEntity<Void> eliminarInvestigacion(@PathVariable Long id) {
        investigacionService.eliminarInvestigacion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar investigaciones por termino")
    public ResponseEntity<Page<InvestigacionDTO>> buscar(
            @RequestParam String q,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(investigacionService.buscar(q, pageable));
    }

    @GetMapping("/activas")
    @Operation(summary = "Listar investigaciones activas")
    public ResponseEntity<List<InvestigacionDTO>> listarActivas() {
        return ResponseEntity.ok(investigacionService.listarInvestigacionesActivas());
    }

    @GetMapping("/prioritarias")
    @Operation(summary = "Listar investigaciones prioritarias")
    public ResponseEntity<List<InvestigacionDTO>> listarPrioritarias() {
        return ResponseEntity.ok(investigacionService.listarInvestigacionesPrioritarias());
    }

    @GetMapping("/caso/{casoId}")
    @Operation(summary = "Listar investigaciones de un caso")
    public ResponseEntity<List<InvestigacionDTO>> listarPorCaso(@PathVariable Long casoId) {
        return ResponseEntity.ok(investigacionService.listarPorCaso(casoId));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar investigaciones por estado")
    public ResponseEntity<Page<InvestigacionDTO>> listarPorEstado(
            @PathVariable EstadoInvestigacion estado,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(investigacionService.listarPorEstado(estado, pageable));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de una investigacion")
    public ResponseEntity<InvestigacionDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoInvestigacion estado) {
        return ResponseEntity.ok(investigacionService.cambiarEstado(id, estado));
    }

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadisticas de investigaciones")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        return ResponseEntity.ok(investigacionService.obtenerEstadisticas());
    }
}
