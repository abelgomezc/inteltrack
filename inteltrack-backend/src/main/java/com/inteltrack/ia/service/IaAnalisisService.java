package com.inteltrack.ia.service;

import com.inteltrack.ia.dto.AnalisisIAResponse;
import com.inteltrack.ia.dto.EntidadExtraidaResponse;
import com.inteltrack.ia.dto.PatronDetectadoResponse;
import com.inteltrack.ia.dto.ReporteIAResponse;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * Servicio de análisis con IA usando Ollama.
 * Proporciona funcionalidades de análisis de inteligencia con LLM local.
 */
public interface IaAnalisisService {

    // ============ Estado del Servicio ============

    /**
     * Verifica si Ollama está disponible y funcionando.
     */
    boolean verificarConexion();

    /**
     * Obtiene información del modelo actual.
     */
    Map<String, Object> obtenerInfoModelo();

    // ============ Análisis de Casos ============

    /**
     * Analiza un caso criminal y genera insights.
     */
    AnalisisIAResponse analizarCaso(Long idCaso);

    /**
     * Analiza texto libre relacionado con un caso.
     */
    AnalisisIAResponse analizarTexto(String texto, String contexto);

    /**
     * Análisis en streaming para respuestas largas.
     */
    Flux<String> analizarCasoStream(Long idCaso);

    // ============ Extracción de Entidades ============

    /**
     * Extrae entidades relevantes de un texto.
     */
    EntidadExtraidaResponse extraerEntidades(String texto);

    /**
     * Extrae entidades de un documento.
     */
    EntidadExtraidaResponse extraerEntidadesDocumento(Long idDocumento);

    // ============ Generación de Reportes ============

    /**
     * Genera un reporte de inteligencia para un caso.
     */
    ReporteIAResponse generarReporteCaso(Long idCaso);

    /**
     * Genera un reporte de inteligencia para una persona.
     */
    ReporteIAResponse generarReportePersona(Long idPersona);

    /**
     * Genera un reporte personalizado.
     */
    ReporteIAResponse generarReportePersonalizado(String tipoReporte, Map<String, Object> datos);

    // ============ Análisis de Patrones ============

    /**
     * Detecta patrones en eventos de un caso.
     */
    PatronDetectadoResponse detectarPatronesCaso(Long idCaso);

    /**
     * Detecta patrones en eventos de una persona.
     */
    PatronDetectadoResponse detectarPatronesPersona(Long idPersona);

    /**
     * Analiza patrones en una lista de eventos.
     */
    PatronDetectadoResponse analizarPatrones(List<Map<String, Object>> eventos);

    // ============ Análisis de Red ============

    /**
     * Analiza la red de contactos de una persona.
     */
    AnalisisIAResponse analizarRedContactos(Long idPersona);

    /**
     * Analiza una red de conexiones proporcionada.
     */
    AnalisisIAResponse analizarRed(List<Map<String, Object>> nodos, List<Map<String, Object>> conexiones);

    // ============ Asistente de Investigación ============

    /**
     * Responde preguntas sobre un caso específico.
     */
    AnalisisIAResponse preguntarSobreCaso(Long idCaso, String pregunta);

    /**
     * Pregunta general al asistente de investigación.
     */
    AnalisisIAResponse preguntarAsistente(String pregunta);

    /**
     * Chat interactivo en streaming.
     */
    Flux<String> chatStream(String mensaje, String contexto);

    // ============ Herramientas de Investigación ============

    /**
     * Genera preguntas sugeridas para interrogatorio.
     */
    AnalisisIAResponse generarPreguntasInterrogatorio(String contexto, String rolInterrogado);

    /**
     * Resume un documento largo.
     */
    AnalisisIAResponse resumirDocumento(String documento, String tipoDocumento);

    /**
     * Evalúa el nivel de riesgo de una persona.
     */
    AnalisisIAResponse evaluarRiesgoPersona(Long idPersona);

    /**
     * Analiza comunicaciones de una persona.
     */
    AnalisisIAResponse analizarComunicaciones(Long idPersona);

    // ============ Embeddings ============

    /**
     * Genera embeddings para búsqueda semántica.
     */
    float[] generarEmbedding(String texto);

    /**
     * Busca documentos similares usando embeddings.
     */
    List<Map<String, Object>> buscarSimilares(String consulta, int limite);
}
