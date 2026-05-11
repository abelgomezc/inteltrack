package com.inteltrack.riesgo.controller;

import com.inteltrack.riesgo.dto.AlertaRiesgoResponse;
import com.inteltrack.riesgo.dto.AnalisisRiesgoResponse;
import com.inteltrack.riesgo.dto.PerfilRiesgoResponse;
import com.inteltrack.riesgo.entity.PerfilRiesgo;
import com.inteltrack.riesgo.service.RiesgoService;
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
@RequestMapping("/api/v1/riesgo")
@RequiredArgsConstructor
@Tag(name = "Predicción de Riesgo", description = "Análisis predictivo de riesgo mediante ML")
public class RiesgoController {

    private final RiesgoService riesgoService;

    // ============ Perfiles de Riesgo ============

    @GetMapping("/perfil/persona/{idPersona}")
    @Operation(summary = "Obtener perfil de riesgo de una persona")
    public ResponseEntity<PerfilRiesgoResponse> obtenerPerfilPorPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(riesgoService.obtenerPerfilPorPersona(idPersona));
    }

    @PostMapping("/calcular/{idPersona}")
    @Operation(summary = "Calcular perfil de riesgo para una persona")
    public ResponseEntity<PerfilRiesgoResponse> calcularRiesgo(@PathVariable Long idPersona) {
        return ResponseEntity.ok(riesgoService.calcularRiesgo(idPersona));
    }

    @PostMapping("/recalcular/{idPersona}")
    @Operation(summary = "Recalcular perfil de riesgo existente")
    public ResponseEntity<PerfilRiesgoResponse> recalcularRiesgo(@PathVariable Long idPersona) {
        return ResponseEntity.ok(riesgoService.recalcularRiesgo(idPersona));
    }

    @GetMapping("/analisis/{idPersona}")
    @Operation(summary = "Obtener análisis completo de riesgo con gráficos y recomendaciones")
    public ResponseEntity<AnalisisRiesgoResponse> obtenerAnalisisCompleto(@PathVariable Long idPersona) {
        return ResponseEntity.ok(riesgoService.obtenerAnalisisCompleto(idPersona));
    }

    // ============ Listados ============

    @GetMapping("/perfiles")
    @Operation(summary = "Obtener todos los perfiles de riesgo ordenados por puntuación")
    public ResponseEntity<Page<PerfilRiesgoResponse>> obtenerTodos(Pageable pageable) {
        return ResponseEntity.ok(riesgoService.obtenerTodos(pageable));
    }

    @GetMapping("/perfiles/alto-riesgo")
    @Operation(summary = "Obtener perfiles de alto riesgo")
    public ResponseEntity<Page<PerfilRiesgoResponse>> obtenerPerfilesAltoRiesgo(Pageable pageable) {
        return ResponseEntity.ok(riesgoService.obtenerPerfilesAltoRiesgo(pageable));
    }

    @GetMapping("/perfiles/nivel/{nivel}")
    @Operation(summary = "Obtener perfiles por nivel de riesgo")
    public ResponseEntity<List<PerfilRiesgoResponse>> obtenerPorNivelRiesgo(
            @PathVariable PerfilRiesgo.NivelRiesgo nivel) {
        return ResponseEntity.ok(riesgoService.obtenerPorNivelRiesgo(nivel));
    }

    @GetMapping("/perfiles/empeorando")
    @Operation(summary = "Obtener perfiles con tendencia de empeoramiento")
    public ResponseEntity<List<PerfilRiesgoResponse>> obtenerEmpeorando() {
        return ResponseEntity.ok(riesgoService.obtenerEmpeorando());
    }

    // ============ Alertas ============

    @GetMapping("/alertas/persona/{idPersona}")
    @Operation(summary = "Obtener alertas de riesgo de una persona")
    public ResponseEntity<List<AlertaRiesgoResponse>> obtenerAlertasPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(riesgoService.obtenerAlertasPersona(idPersona));
    }

    @GetMapping("/alertas/activas")
    @Operation(summary = "Obtener todas las alertas activas")
    public ResponseEntity<List<AlertaRiesgoResponse>> obtenerAlertasActivas() {
        return ResponseEntity.ok(riesgoService.obtenerAlertasActivas());
    }

    @GetMapping("/alertas/activas/paginado")
    @Operation(summary = "Obtener alertas activas paginadas")
    public ResponseEntity<Page<AlertaRiesgoResponse>> obtenerAlertasActivasPaginado(Pageable pageable) {
        return ResponseEntity.ok(riesgoService.obtenerAlertasActivas(pageable));
    }

    @GetMapping("/alertas/criticas")
    @Operation(summary = "Obtener alertas críticas y de alta severidad")
    public ResponseEntity<List<AlertaRiesgoResponse>> obtenerAlertasCriticas() {
        return ResponseEntity.ok(riesgoService.obtenerAlertasCriticas());
    }

    @PostMapping("/alertas/{idAlerta}/atender")
    @Operation(summary = "Marcar alerta como atendida")
    public ResponseEntity<AlertaRiesgoResponse> atenderAlerta(
            @PathVariable Long idAlerta,
            @RequestParam String atendidaPor) {
        return ResponseEntity.ok(riesgoService.atenderAlerta(idAlerta, atendidaPor));
    }

    // ============ Estadísticas ============

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas generales de riesgo")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticasGenerales() {
        return ResponseEntity.ok(riesgoService.obtenerEstadisticasGenerales());
    }

    @GetMapping("/estadisticas/niveles")
    @Operation(summary = "Contar perfiles por nivel de riesgo")
    public ResponseEntity<Map<String, Long>> contarPorNivelRiesgo() {
        return ResponseEntity.ok(riesgoService.contarPorNivelRiesgo());
    }

    // ============ Demo ============

    @PostMapping("/demo/generar")
    @Operation(summary = "Generar datos demo de perfiles de riesgo")
    public ResponseEntity<Map<String, String>> generarDatosDemo(
            @RequestParam(defaultValue = "50") int cantidad) {
        riesgoService.generarDatosDemo(cantidad);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Se generaron perfiles de riesgo para " + cantidad + " personas",
                "estado", "completado"
        ));
    }
}
