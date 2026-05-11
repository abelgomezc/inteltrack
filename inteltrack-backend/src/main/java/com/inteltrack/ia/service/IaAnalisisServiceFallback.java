package com.inteltrack.ia.service;

import com.inteltrack.ia.dto.AnalisisIAResponse;
import com.inteltrack.ia.dto.EntidadExtraidaResponse;
import com.inteltrack.ia.dto.PatronDetectadoResponse;
import com.inteltrack.ia.dto.ReporteIAResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementación fallback del servicio de IA cuando Ollama no está disponible.
 * Retorna respuestas simuladas indicando que la IA no está configurada.
 */
@Service
@ConditionalOnProperty(name = "inteltrack.ia.enabled", havingValue = "false", matchIfMissing = true)
@Slf4j
public class IaAnalisisServiceFallback implements IaAnalisisService {

    private static final String IA_NO_DISPONIBLE = """
        ## IA No Disponible

        El servicio de análisis con IA (Ollama) no está configurado o no está ejecutándose.

        Para habilitar el análisis con IA:
        1. Instalar Ollama: curl -fsSL https://ollama.ai/install.sh | sh
        2. Descargar el modelo: ollama pull llama3
        3. Configurar en application.properties: inteltrack.ia.enabled=true
        4. Reiniciar la aplicación

        Por ahora, esta funcionalidad está deshabilitada.
        """;

    @Override
    public boolean verificarConexion() {
        log.warn("IA deshabilitada - Ollama no está configurado");
        return false;
    }

    @Override
    public Map<String, Object> obtenerInfoModelo() {
        return Map.of(
            "modelo", "No configurado",
            "baseUrl", "http://localhost:11434",
            "habilitado", false,
            "conexionActiva", false,
            "mensaje", "Ollama no está instalado o configurado"
        );
    }

    @Override
    public AnalisisIAResponse analizarCaso(Long idCaso) {
        return buildFallbackResponse("ANALISIS_CASO");
    }

    @Override
    public AnalisisIAResponse analizarTexto(String texto, String contexto) {
        return buildFallbackResponse("ANALISIS_TEXTO");
    }

    @Override
    public Flux<String> analizarCasoStream(Long idCaso) {
        return Flux.just(IA_NO_DISPONIBLE);
    }

    @Override
    public EntidadExtraidaResponse extraerEntidades(String texto) {
        return EntidadExtraidaResponse.builder()
                .personas(List.of())
                .organizaciones(List.of())
                .lugares(List.of())
                .fechas(List.of())
                .vehiculos(List.of())
                .comunicaciones(List.of())
                .documentos(List.of())
                .montos(List.of())
                .totalEntidades(0)
                .textoOriginal(texto)
                .build();
    }

    @Override
    public EntidadExtraidaResponse extraerEntidadesDocumento(Long idDocumento) {
        return extraerEntidades("");
    }

    @Override
    public ReporteIAResponse generarReporteCaso(Long idCaso) {
        return buildFallbackReporte("Caso #" + idCaso);
    }

    @Override
    public ReporteIAResponse generarReportePersona(Long idPersona) {
        return buildFallbackReporte("Persona #" + idPersona);
    }

    @Override
    public ReporteIAResponse generarReportePersonalizado(String tipoReporte, Map<String, Object> datos) {
        return buildFallbackReporte(tipoReporte);
    }

    @Override
    public PatronDetectadoResponse detectarPatronesCaso(Long idCaso) {
        return buildFallbackPatrones();
    }

    @Override
    public PatronDetectadoResponse detectarPatronesPersona(Long idPersona) {
        return buildFallbackPatrones();
    }

    @Override
    public PatronDetectadoResponse analizarPatrones(List<Map<String, Object>> eventos) {
        return buildFallbackPatrones();
    }

    @Override
    public AnalisisIAResponse analizarRedContactos(Long idPersona) {
        return buildFallbackResponse("ANALISIS_RED");
    }

    @Override
    public AnalisisIAResponse analizarRed(List<Map<String, Object>> nodos, List<Map<String, Object>> conexiones) {
        return buildFallbackResponse("ANALISIS_RED");
    }

    @Override
    public AnalisisIAResponse preguntarSobreCaso(Long idCaso, String pregunta) {
        return buildFallbackResponse("PREGUNTA_CASO");
    }

    @Override
    public AnalisisIAResponse preguntarAsistente(String pregunta) {
        return buildFallbackResponse("ASISTENTE");
    }

    @Override
    public Flux<String> chatStream(String mensaje, String contexto) {
        return Flux.just(IA_NO_DISPONIBLE);
    }

    @Override
    public AnalisisIAResponse generarPreguntasInterrogatorio(String contexto, String rolInterrogado) {
        return buildFallbackResponse("INTERROGATORIO");
    }

    @Override
    public AnalisisIAResponse resumirDocumento(String documento, String tipoDocumento) {
        return buildFallbackResponse("RESUMEN_DOCUMENTO");
    }

    @Override
    public AnalisisIAResponse evaluarRiesgoPersona(Long idPersona) {
        return buildFallbackResponse("EVALUACION_RIESGO");
    }

    @Override
    public AnalisisIAResponse analizarComunicaciones(Long idPersona) {
        return buildFallbackResponse("ANALISIS_COMUNICACIONES");
    }

    @Override
    public float[] generarEmbedding(String texto) {
        // Retorna embedding vacío cuando IA no está disponible
        return new float[384];
    }

    @Override
    public List<Map<String, Object>> buscarSimilares(String consulta, int limite) {
        return List.of();
    }

    // ============ Métodos auxiliares ============

    private AnalisisIAResponse buildFallbackResponse(String tipo) {
        return AnalisisIAResponse.builder()
                .tipoAnalisis(tipo)
                .contenido(IA_NO_DISPONIBLE)
                .fechaAnalisis(LocalDateTime.now())
                .tiempoProcesamiento(0)
                .modeloUtilizado("No disponible")
                .metadata(AnalisisIAResponse.MetadataAnalisis.builder()
                        .tokensUtilizados(0)
                        .confianza(0.0)
                        .estadoProcesamiento("IA_DESHABILITADA")
                        .advertencias(List.of("Ollama no está configurado"))
                        .build())
                .build();
    }

    private ReporteIAResponse buildFallbackReporte(String titulo) {
        return ReporteIAResponse.builder()
                .titulo("Reporte - " + titulo)
                .clasificacion("N/A")
                .fechaGeneracion(LocalDateTime.now())
                .resumenEjecutivo("IA no disponible - instale Ollama para generar reportes automatizados")
                .secciones(List.of(
                        ReporteIAResponse.SeccionReporte.builder()
                                .titulo("Estado del Servicio")
                                .contenido(IA_NO_DISPONIBLE)
                                .orden(1)
                                .build()
                ))
                .evaluacionAmenaza(null)
                .recomendaciones(List.of(
                        ReporteIAResponse.Recomendacion.builder()
                                .titulo("Instalar Ollama")
                                .descripcion("Instalar y configurar Ollama para habilitar análisis con IA")
                                .prioridad("MEDIA")
                                .responsableSugerido("Administrador del Sistema")
                                .build()
                ))
                .fuentesConsultadas(List.of())
                .analistaResponsable("Sistema")
                .build();
    }

    private PatronDetectadoResponse buildFallbackPatrones() {
        return PatronDetectadoResponse.builder()
                .patronesTemporales(List.of())
                .patronesGeograficos(List.of())
                .patronesComportamiento(List.of())
                .correlaciones(List.of())
                .anomalias(List.of())
                .predicciones(List.of())
                .resumen(PatronDetectadoResponse.ResumenPatrones.builder()
                        .totalPatrones(0)
                        .totalAnomalias(0)
                        .patronDominante("IA no disponible")
                        .recomendacionPrincipal("Instalar Ollama para análisis de patrones")
                        .build())
                .build();
    }
}
