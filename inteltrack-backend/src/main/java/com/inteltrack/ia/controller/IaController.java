package com.inteltrack.ia.controller;

import com.inteltrack.ia.dto.AnalisisIAResponse;
import com.inteltrack.ia.dto.EntidadExtraidaResponse;
import com.inteltrack.ia.dto.PatronDetectadoResponse;
import com.inteltrack.ia.dto.ReporteIAResponse;
import com.inteltrack.ia.service.IaAnalisisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ia")
@RequiredArgsConstructor
@Tag(name = "Inteligencia Artificial", description = "Análisis con IA local usando Ollama/LLaMA")
public class IaController {

    private final IaAnalisisService iaService;

    // ============ Estado del Servicio ============

    @GetMapping("/estado")
    @Operation(summary = "Verificar estado del servicio de IA")
    public ResponseEntity<Map<String, Object>> verificarEstado() {
        Map<String, Object> info = iaService.obtenerInfoModelo();
        return ResponseEntity.ok(info);
    }

    @GetMapping("/verificar-conexion")
    @Operation(summary = "Verificar conexión con Ollama")
    public ResponseEntity<Map<String, Object>> verificarConexion() {
        boolean conectado = iaService.verificarConexion();
        return ResponseEntity.ok(Map.of(
                "conectado", conectado,
                "mensaje", conectado ? "Ollama está funcionando correctamente" : "No se pudo conectar con Ollama"
        ));
    }

    // ============ Análisis de Casos ============

    @GetMapping("/analisis/caso/{idCaso}")
    @Operation(summary = "Analizar un caso criminal con IA")
    public ResponseEntity<AnalisisIAResponse> analizarCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(iaService.analizarCaso(idCaso));
    }

    @PostMapping("/analisis/texto")
    @Operation(summary = "Analizar texto libre con IA")
    public ResponseEntity<AnalisisIAResponse> analizarTexto(
            @RequestBody String texto,
            @RequestParam(defaultValue = "Análisis general") String contexto) {
        return ResponseEntity.ok(iaService.analizarTexto(texto, contexto));
    }

    @GetMapping(value = "/analisis/caso/{idCaso}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Analizar caso con respuesta en streaming")
    public Flux<String> analizarCasoStream(@PathVariable Long idCaso) {
        return iaService.analizarCasoStream(idCaso);
    }

    // ============ Extracción de Entidades ============

    @PostMapping("/extraer-entidades")
    @Operation(summary = "Extraer entidades de un texto (personas, lugares, fechas, etc.)")
    public ResponseEntity<EntidadExtraidaResponse> extraerEntidades(@RequestBody String texto) {
        return ResponseEntity.ok(iaService.extraerEntidades(texto));
    }

    @GetMapping("/extraer-entidades/documento/{idDocumento}")
    @Operation(summary = "Extraer entidades de un documento")
    public ResponseEntity<EntidadExtraidaResponse> extraerEntidadesDocumento(@PathVariable Long idDocumento) {
        return ResponseEntity.ok(iaService.extraerEntidadesDocumento(idDocumento));
    }

    // ============ Generación de Reportes ============

    @GetMapping("/reporte/caso/{idCaso}")
    @Operation(summary = "Generar reporte de inteligencia para un caso")
    public ResponseEntity<ReporteIAResponse> generarReporteCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(iaService.generarReporteCaso(idCaso));
    }

    @GetMapping("/reporte/persona/{idPersona}")
    @Operation(summary = "Generar reporte de inteligencia para una persona")
    public ResponseEntity<ReporteIAResponse> generarReportePersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(iaService.generarReportePersona(idPersona));
    }

    @PostMapping("/reporte/personalizado")
    @Operation(summary = "Generar reporte de inteligencia personalizado")
    public ResponseEntity<ReporteIAResponse> generarReportePersonalizado(
            @RequestParam String tipoReporte,
            @RequestBody Map<String, Object> datos) {
        return ResponseEntity.ok(iaService.generarReportePersonalizado(tipoReporte, datos));
    }

    // ============ Análisis de Patrones ============

    @GetMapping("/patrones/caso/{idCaso}")
    @Operation(summary = "Detectar patrones criminales en un caso")
    public ResponseEntity<PatronDetectadoResponse> detectarPatronesCaso(@PathVariable Long idCaso) {
        return ResponseEntity.ok(iaService.detectarPatronesCaso(idCaso));
    }

    @GetMapping("/patrones/persona/{idPersona}")
    @Operation(summary = "Detectar patrones de comportamiento de una persona")
    public ResponseEntity<PatronDetectadoResponse> detectarPatronesPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(iaService.detectarPatronesPersona(idPersona));
    }

    @PostMapping("/patrones/eventos")
    @Operation(summary = "Analizar patrones en una lista de eventos")
    public ResponseEntity<PatronDetectadoResponse> analizarPatrones(@RequestBody List<Map<String, Object>> eventos) {
        return ResponseEntity.ok(iaService.analizarPatrones(eventos));
    }

    // ============ Análisis de Red ============

    @GetMapping("/red/persona/{idPersona}")
    @Operation(summary = "Analizar red de contactos de una persona")
    public ResponseEntity<AnalisisIAResponse> analizarRedContactos(@PathVariable Long idPersona) {
        return ResponseEntity.ok(iaService.analizarRedContactos(idPersona));
    }

    @PostMapping("/red/analizar")
    @Operation(summary = "Analizar una red de conexiones")
    public ResponseEntity<AnalisisIAResponse> analizarRed(@RequestBody Map<String, Object> redData) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> nodos = (List<Map<String, Object>>) redData.get("nodos");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> conexiones = (List<Map<String, Object>>) redData.get("conexiones");

        return ResponseEntity.ok(iaService.analizarRed(nodos, conexiones));
    }

    // ============ Asistente de Investigación ============

    @PostMapping("/asistente/caso/{idCaso}")
    @Operation(summary = "Hacer una pregunta sobre un caso específico")
    public ResponseEntity<AnalisisIAResponse> preguntarSobreCaso(
            @PathVariable Long idCaso,
            @RequestBody String pregunta) {
        return ResponseEntity.ok(iaService.preguntarSobreCaso(idCaso, pregunta));
    }

    @PostMapping("/asistente/preguntar")
    @Operation(summary = "Pregunta general al asistente de investigación")
    public ResponseEntity<AnalisisIAResponse> preguntarAsistente(@RequestBody String pregunta) {
        return ResponseEntity.ok(iaService.preguntarAsistente(pregunta));
    }

    @PostMapping(value = "/asistente/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Chat interactivo en streaming")
    public Flux<String> chatStream(
            @RequestBody String mensaje,
            @RequestParam(required = false) String contexto) {
        return iaService.chatStream(mensaje, contexto);
    }

    // ============ Herramientas de Investigación ============

    @PostMapping("/herramientas/interrogatorio")
    @Operation(summary = "Generar preguntas sugeridas para interrogatorio")
    public ResponseEntity<AnalisisIAResponse> generarPreguntasInterrogatorio(
            @RequestBody String contexto,
            @RequestParam String rolInterrogado) {
        return ResponseEntity.ok(iaService.generarPreguntasInterrogatorio(contexto, rolInterrogado));
    }

    @PostMapping("/herramientas/resumir")
    @Operation(summary = "Resumir un documento largo")
    public ResponseEntity<AnalisisIAResponse> resumirDocumento(
            @RequestBody String documento,
            @RequestParam(defaultValue = "DOCUMENTO_GENERAL") String tipoDocumento) {
        return ResponseEntity.ok(iaService.resumirDocumento(documento, tipoDocumento));
    }

    @GetMapping("/herramientas/evaluar-riesgo/{idPersona}")
    @Operation(summary = "Evaluar nivel de riesgo de una persona con IA")
    public ResponseEntity<AnalisisIAResponse> evaluarRiesgoPersona(@PathVariable Long idPersona) {
        return ResponseEntity.ok(iaService.evaluarRiesgoPersona(idPersona));
    }

    @GetMapping("/herramientas/comunicaciones/{idPersona}")
    @Operation(summary = "Analizar comunicaciones de una persona con IA")
    public ResponseEntity<AnalisisIAResponse> analizarComunicaciones(@PathVariable Long idPersona) {
        return ResponseEntity.ok(iaService.analizarComunicaciones(idPersona));
    }

    // ============ Embeddings y Búsqueda Semántica ============

    @PostMapping("/embeddings/generar")
    @Operation(summary = "Generar embedding vectorial de un texto")
    public ResponseEntity<Map<String, Object>> generarEmbedding(@RequestBody String texto) {
        float[] embedding = iaService.generarEmbedding(texto);
        return ResponseEntity.ok(Map.of(
                "dimension", embedding.length,
                "embedding", embedding
        ));
    }

    @PostMapping("/busqueda-semantica")
    @Operation(summary = "Buscar documentos similares usando embeddings")
    public ResponseEntity<List<Map<String, Object>>> buscarSimilares(
            @RequestBody String consulta,
            @RequestParam(defaultValue = "5") int limite) {
        return ResponseEntity.ok(iaService.buscarSimilares(consulta, limite));
    }
}
