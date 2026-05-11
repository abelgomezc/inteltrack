package com.inteltrack.facial.controller;

import com.inteltrack.facial.dto.BusquedaFacialResponse;
import com.inteltrack.facial.dto.ComparacionFacialResponse;
import com.inteltrack.facial.dto.PerfilFacialResponse;
import com.inteltrack.facial.service.FacialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/facial")
@RequiredArgsConstructor
@Tag(name = "Reconocimiento Facial", description = "Comparación y búsqueda de rostros")
public class FacialController {

    private final FacialService facialService;

    // ============ Perfiles Faciales ============

    @PostMapping("/perfiles")
    @Operation(summary = "Crear perfil facial para una persona")
    public ResponseEntity<PerfilFacialResponse> crearPerfil(
            @RequestParam Long idPersona,
            @RequestParam String urlImagen,
            @RequestParam(defaultValue = "Manual") String fuenteImagen) {
        return ResponseEntity.ok(facialService.crearPerfil(idPersona, urlImagen, fuenteImagen));
    }

    @GetMapping("/perfiles/{id}")
    @Operation(summary = "Obtener perfil facial por ID")
    public ResponseEntity<PerfilFacialResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(facialService.obtenerPorId(id));
    }

    @GetMapping("/perfiles/persona/{idPersona}")
    @Operation(summary = "Obtener perfiles faciales de una persona")
    public ResponseEntity<List<PerfilFacialResponse>> obtenerPorPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(facialService.obtenerPorPersona(idPersona));
    }

    @GetMapping("/perfiles")
    @Operation(summary = "Obtener todos los perfiles faciales activos")
    public ResponseEntity<Page<PerfilFacialResponse>> obtenerTodos(Pageable pageable) {
        return ResponseEntity.ok(facialService.obtenerTodos(pageable));
    }

    @DeleteMapping("/perfiles/{id}")
    @Operation(summary = "Desactivar perfil facial")
    public ResponseEntity<Void> desactivarPerfil(@PathVariable Long id) {
        facialService.desactivarPerfil(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/perfiles/{id}/embedding")
    @Operation(summary = "Generar/regenerar embedding facial")
    public ResponseEntity<PerfilFacialResponse> generarEmbedding(@PathVariable Long id) {
        return ResponseEntity.ok(facialService.generarEmbedding(id));
    }

    // ============ Comparación 1:1 ============

    @PostMapping("/comparar")
    @Operation(summary = "Comparar dos perfiles faciales (1:1)")
    public ResponseEntity<ComparacionFacialResponse> compararPerfiles(
            @RequestParam Long idPerfil1,
            @RequestParam Long idPerfil2,
            @RequestParam(defaultValue = "Analista") String realizadoPor) {
        return ResponseEntity.ok(facialService.compararPerfiles(idPerfil1, idPerfil2, realizadoPor));
    }

    @PostMapping("/comparar-imagen")
    @Operation(summary = "Comparar perfil con imagen externa")
    public ResponseEntity<ComparacionFacialResponse> compararConImagen(
            @RequestParam Long idPerfil,
            @RequestParam String urlImagenConsulta,
            @RequestParam(defaultValue = "Analista") String realizadoPor) {
        return ResponseEntity.ok(facialService.compararConImagen(idPerfil, urlImagenConsulta, realizadoPor));
    }

    // ============ Búsqueda 1:N ============

    @PostMapping("/buscar")
    @Operation(summary = "Buscar rostro en base de datos (1:N)")
    public ResponseEntity<BusquedaFacialResponse> buscarEnBaseDatos(
            @RequestParam String urlImagenConsulta,
            @RequestParam(required = false) Double umbralSimilitud,
            @RequestParam(defaultValue = "Analista") String realizadoPor) {
        return ResponseEntity.ok(facialService.buscarEnBaseDatos(urlImagenConsulta, umbralSimilitud, realizadoPor));
    }

    @GetMapping("/buscar-similares/{idPerfil}")
    @Operation(summary = "Buscar perfiles similares a uno existente")
    public ResponseEntity<BusquedaFacialResponse> buscarSimilares(
            @PathVariable Long idPerfil,
            @RequestParam(required = false) Double umbralSimilitud,
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.ok(facialService.buscarSimilares(idPerfil, umbralSimilitud, limite));
    }

    // ============ Historial ============

    @GetMapping("/historial/comparaciones/{idPerfil}")
    @Operation(summary = "Obtener historial de comparaciones de un perfil")
    public ResponseEntity<List<ComparacionFacialResponse>> obtenerHistorialComparaciones(@PathVariable Long idPerfil) {
        return ResponseEntity.ok(facialService.obtenerHistorialComparaciones(idPerfil));
    }

    @GetMapping("/historial/busquedas")
    @Operation(summary = "Obtener historial de búsquedas faciales")
    public ResponseEntity<Page<BusquedaFacialResponse>> obtenerHistorialBusquedas(Pageable pageable) {
        return ResponseEntity.ok(facialService.obtenerHistorialBusquedas(pageable));
    }

    @GetMapping("/coincidencias/recientes")
    @Operation(summary = "Obtener coincidencias faciales recientes")
    public ResponseEntity<List<ComparacionFacialResponse>> obtenerCoincidenciasRecientes() {
        return ResponseEntity.ok(facialService.obtenerCoincidenciasRecientes());
    }

    // ============ Estadísticas ============

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas del módulo de reconocimiento facial")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        return ResponseEntity.ok(facialService.obtenerEstadisticas());
    }

    // ============ Demo ============

    @PostMapping("/demo/generar")
    @Operation(summary = "Generar datos demo de perfiles faciales")
    public ResponseEntity<Map<String, String>> generarDatosDemo(
            @RequestParam(defaultValue = "100") int cantidad) {
        facialService.generarDatosDemo(cantidad);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Se generaron " + cantidad + " perfiles faciales demo",
                "estado", "completado"
        ));
    }
}
