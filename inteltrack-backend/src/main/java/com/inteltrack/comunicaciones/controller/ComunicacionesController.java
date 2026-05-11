package com.inteltrack.comunicaciones.controller;

import com.inteltrack.comunicaciones.dto.AnalisisCDR;
import com.inteltrack.comunicaciones.dto.GrafoContactos;
import com.inteltrack.comunicaciones.entity.RegistroLlamada;
import com.inteltrack.comunicaciones.service.ComunicacionesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/comunicaciones")
@RequiredArgsConstructor
@Tag(name = "Comunicaciones", description = "Análisis de registros de llamadas (CDR)")
public class ComunicacionesController {

    private final ComunicacionesService comunicacionesService;

    // ============ CRUD básico ============

    @PostMapping
    @Operation(summary = "Crear registro de llamada")
    public ResponseEntity<RegistroLlamada> crear(@RequestBody RegistroLlamada registro) {
        return ResponseEntity.ok(comunicacionesService.crear(registro));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener registro por ID")
    public ResponseEntity<RegistroLlamada> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(comunicacionesService.obtenerPorId(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar registro")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        comunicacionesService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Consultas ============

    @GetMapping("/numero/{numero}")
    @Operation(summary = "Obtener registros por número telefónico")
    public ResponseEntity<Page<RegistroLlamada>> obtenerPorNumero(
            @PathVariable String numero,
            Pageable pageable) {
        return ResponseEntity.ok(comunicacionesService.obtenerPorNumero(numero, pageable));
    }

    @GetMapping("/persona/{idPersona}")
    @Operation(summary = "Obtener registros por persona")
    public ResponseEntity<List<RegistroLlamada>> obtenerPorPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(comunicacionesService.obtenerPorPersona(idPersona));
    }

    @GetMapping("/numero/{numero}/rango")
    @Operation(summary = "Obtener registros por número y rango de fechas")
    public ResponseEntity<List<RegistroLlamada>> obtenerPorNumeroYFechas(
            @PathVariable String numero,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(comunicacionesService.obtenerPorNumeroYFechas(numero, desde, hasta));
    }

    @GetMapping("/imei/{imei}")
    @Operation(summary = "Obtener registros por IMEI del dispositivo")
    public ResponseEntity<List<RegistroLlamada>> obtenerPorImei(@PathVariable String imei) {
        return ResponseEntity.ok(comunicacionesService.obtenerPorImei(imei));
    }

    @GetMapping("/antena/{antena}")
    @Operation(summary = "Obtener registros por antena celular")
    public ResponseEntity<List<RegistroLlamada>> obtenerPorAntena(@PathVariable String antena) {
        return ResponseEntity.ok(comunicacionesService.obtenerPorAntena(antena));
    }

    // ============ Llamadas especiales ============

    @GetMapping("/sospechosas")
    @Operation(summary = "Obtener llamadas marcadas como sospechosas")
    public ResponseEntity<List<RegistroLlamada>> obtenerLlamadasSospechosas() {
        return ResponseEntity.ok(comunicacionesService.obtenerLlamadasSospechosas());
    }

    @GetMapping("/internacionales")
    @Operation(summary = "Obtener llamadas internacionales")
    public ResponseEntity<List<RegistroLlamada>> obtenerLlamadasInternacionales() {
        return ResponseEntity.ok(comunicacionesService.obtenerLlamadasInternacionales());
    }

    @GetMapping("/horario-inusual/{numero}")
    @Operation(summary = "Obtener llamadas en horario inusual (madrugada)")
    public ResponseEntity<List<RegistroLlamada>> obtenerLlamadasHorarioInusual(@PathVariable String numero) {
        return ResponseEntity.ok(comunicacionesService.obtenerLlamadasHorarioInusual(numero));
    }

    // ============ Análisis CDR ============

    @GetMapping("/analisis/{numero}")
    @Operation(summary = "Análisis completo de CDR para un número")
    public ResponseEntity<AnalisisCDR> analizarCDR(
            @PathVariable String numero,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(comunicacionesService.analizarCDR(numero, desde, hasta));
    }

    @GetMapping("/analisis/persona/{idPersona}")
    @Operation(summary = "Análisis CDR para una persona")
    public ResponseEntity<AnalisisCDR> analizarCDRPersona(
            @PathVariable Long idPersona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(comunicacionesService.analizarCDRPersona(idPersona, desde, hasta));
    }

    // ============ Grafo de contactos ============

    @GetMapping("/grafo/{numero}")
    @Operation(summary = "Generar grafo de contactos (compatible con Cytoscape.js)")
    public ResponseEntity<GrafoContactos> generarGrafoContactos(
            @PathVariable String numero,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(defaultValue = "2") int profundidad) {
        return ResponseEntity.ok(comunicacionesService.generarGrafoContactos(numero, desde, hasta, profundidad));
    }

    @GetMapping("/grafo/persona/{idPersona}")
    @Operation(summary = "Generar grafo de contactos de una persona")
    public ResponseEntity<GrafoContactos> generarGrafoPersona(
            @PathVariable Long idPersona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(comunicacionesService.generarGrafoPersona(idPersona, desde, hasta));
    }

    // ============ Detección de anomalías ============

    @GetMapping("/anomalias/{numero}")
    @Operation(summary = "Detectar anomalías en patrón de comunicaciones")
    public ResponseEntity<List<AnalisisCDR.AnomaliaDetectada>> detectarAnomalias(
            @PathVariable String numero,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(comunicacionesService.detectarAnomalias(numero, desde, hasta));
    }

    // ============ Demo ============

    @PostMapping("/demo/generar")
    @Operation(summary = "Generar datos demo de registros de llamadas")
    public ResponseEntity<Map<String, String>> generarDatosDemo(
            @RequestParam(defaultValue = "1000") int cantidad) {
        comunicacionesService.generarDatosDemo(cantidad);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Se generaron " + cantidad + " registros de llamadas CDR",
                "estado", "completado"
        ));
    }
}
