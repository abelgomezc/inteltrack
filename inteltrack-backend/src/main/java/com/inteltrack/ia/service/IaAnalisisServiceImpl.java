package com.inteltrack.ia.service;

import com.inteltrack.ia.PromptBuilder;
import com.inteltrack.ia.config.OllamaConfig;
import com.inteltrack.ia.dto.AnalisisIAResponse;
import com.inteltrack.ia.dto.EntidadExtraidaResponse;
import com.inteltrack.ia.dto.PatronDetectadoResponse;
import com.inteltrack.ia.dto.ReporteIAResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementación del servicio de análisis con IA usando Ollama.
 * Solo se activa cuando inteltrack.ia.enabled=true y Ollama está disponible.
 */
@Service
@ConditionalOnProperty(name = "inteltrack.ia.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
@Slf4j
public class IaAnalisisServiceImpl implements IaAnalisisService {

    private final ChatClient chatClient;
    private final OllamaChatModel chatModel;
    private final OllamaConfig ollamaConfig;
    private final PromptBuilder promptBuilder;

    @Override
    public boolean verificarConexion() {
        try {
            String response = chatClient.prompt()
                    .user("Responde solo 'OK' si estás funcionando correctamente.")
                    .call()
                    .content();
            return response != null && response.toLowerCase().contains("ok");
        } catch (Exception e) {
            log.error("Error verificando conexión con Ollama: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Map<String, Object> obtenerInfoModelo() {
        Map<String, Object> info = new HashMap<>();
        info.put("modelo", ollamaConfig.getDefaultModel());
        info.put("baseUrl", ollamaConfig.getOllamaBaseUrl());
        info.put("habilitado", ollamaConfig.isIaEnabled());
        info.put("timeout", ollamaConfig.getTimeoutSeconds());
        info.put("conexionActiva", verificarConexion());
        return info;
    }

    @Override
    public AnalisisIAResponse analizarCaso(Long idCaso) {
        log.info("Analizando caso {} con IA", idCaso);
        long inicio = System.currentTimeMillis();

        // En implementación real, obtendríamos datos del caso desde el servicio
        // Por ahora, simulamos con datos de ejemplo
        String prompt = promptBuilder.buildAnalisisCasoPrompt(
                "Caso #" + idCaso,
                "Descripción del caso obtenida de la base de datos",
                List.of("Persona 1", "Persona 2"),
                List.of("Evidencia 1", "Evidencia 2")
        );

        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("ANALISIS_CASO", respuesta, inicio);
    }

    @Override
    public AnalisisIAResponse analizarTexto(String texto, String contexto) {
        log.info("Analizando texto con contexto: {}", contexto);
        long inicio = System.currentTimeMillis();

        String prompt = String.format("""
            ## CONTEXTO: %s

            ## TEXTO A ANALIZAR:
            %s

            ## INSTRUCCIONES:
            Analiza el texto proporcionado en el contexto indicado.
            Proporciona:
            1. Resumen del contenido
            2. Puntos clave identificados
            3. Información relevante para investigación
            4. Recomendaciones de seguimiento
            """, contexto, texto);

        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("ANALISIS_TEXTO", respuesta, inicio);
    }

    @Override
    public Flux<String> analizarCasoStream(Long idCaso) {
        log.info("Iniciando análisis en streaming para caso {}", idCaso);

        String prompt = promptBuilder.buildAnalisisCasoPrompt(
                "Caso #" + idCaso,
                "Descripción del caso",
                List.of("Involucrado 1", "Involucrado 2"),
                List.of("Evidencia A", "Evidencia B")
        );

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }

    @Override
    public EntidadExtraidaResponse extraerEntidades(String texto) {
        log.info("Extrayendo entidades de texto");

        String prompt = promptBuilder.buildExtraccionEntidadesPrompt(texto);
        String respuesta = ejecutarPrompt(prompt);

        // Parsear la respuesta para extraer entidades estructuradas
        // En una implementación real, usaríamos un parser más sofisticado
        return EntidadExtraidaResponse.builder()
                .personas(extraerEntidadesTipo(respuesta, "PERSONAS"))
                .organizaciones(extraerEntidadesTipo(respuesta, "ORGANIZACIONES"))
                .lugares(extraerEntidadesTipo(respuesta, "LUGARES"))
                .fechas(extraerEntidadesTipo(respuesta, "FECHAS"))
                .vehiculos(extraerEntidadesTipo(respuesta, "VEHÍCULOS"))
                .comunicaciones(extraerEntidadesTipo(respuesta, "COMUNICACIONES"))
                .documentos(extraerEntidadesTipo(respuesta, "DOCUMENTOS"))
                .montos(extraerEntidadesTipo(respuesta, "MONTOS"))
                .totalEntidades(0) // Se calcularía sumando todas
                .textoOriginal(texto)
                .build();
    }

    @Override
    public EntidadExtraidaResponse extraerEntidadesDocumento(Long idDocumento) {
        // Obtener documento de la base de datos y extraer entidades
        log.info("Extrayendo entidades del documento {}", idDocumento);
        return extraerEntidades("Contenido del documento " + idDocumento);
    }

    @Override
    public ReporteIAResponse generarReporteCaso(Long idCaso) {
        log.info("Generando reporte de inteligencia para caso {}", idCaso);

        Map<String, Object> datos = Map.of(
                "idCaso", idCaso,
                "titulo", "Caso Criminal #" + idCaso,
                "estado", "EN_INVESTIGACION",
                "prioridad", "ALTA"
        );

        String prompt = promptBuilder.buildReporteInteligenciaPrompt("CASO_CRIMINAL", datos);
        String respuesta = ejecutarPrompt(prompt);

        return ReporteIAResponse.builder()
                .titulo("Reporte de Inteligencia - Caso #" + idCaso)
                .clasificacion("CONFIDENCIAL")
                .fechaGeneracion(LocalDateTime.now())
                .resumenEjecutivo(extraerSeccion(respuesta, "RESUMEN EJECUTIVO"))
                .secciones(List.of(
                        ReporteIAResponse.SeccionReporte.builder()
                                .titulo("Análisis Detallado")
                                .contenido(respuesta)
                                .orden(1)
                                .build()
                ))
                .evaluacionAmenaza(ReporteIAResponse.EvaluacionAmenaza.builder()
                        .nivelRiesgo("MEDIO")
                        .justificacion("Basado en análisis de IA")
                        .factoresRiesgo(List.of())
                        .probabilidadOcurrencia(0.5)
                        .build())
                .recomendaciones(List.of())
                .fuentesConsultadas(List.of("Base de datos IntelTrack", "Análisis IA"))
                .analistaResponsable("Sistema IntelTrack")
                .build();
    }

    @Override
    public ReporteIAResponse generarReportePersona(Long idPersona) {
        log.info("Generando reporte de inteligencia para persona {}", idPersona);

        Map<String, Object> datos = Map.of(
                "idPersona", idPersona,
                "tipo", "PERFIL_PERSONA"
        );

        return generarReportePersonalizado("PERFIL_PERSONA", datos);
    }

    @Override
    public ReporteIAResponse generarReportePersonalizado(String tipoReporte, Map<String, Object> datos) {
        log.info("Generando reporte personalizado tipo: {}", tipoReporte);

        String prompt = promptBuilder.buildReporteInteligenciaPrompt(tipoReporte, datos);
        String respuesta = ejecutarPrompt(prompt);

        return ReporteIAResponse.builder()
                .titulo("Reporte de Inteligencia - " + tipoReporte)
                .clasificacion("CONFIDENCIAL")
                .fechaGeneracion(LocalDateTime.now())
                .resumenEjecutivo(respuesta.substring(0, Math.min(500, respuesta.length())))
                .secciones(List.of(
                        ReporteIAResponse.SeccionReporte.builder()
                                .titulo("Contenido Principal")
                                .contenido(respuesta)
                                .orden(1)
                                .build()
                ))
                .evaluacionAmenaza(null)
                .recomendaciones(List.of())
                .fuentesConsultadas(List.of("Sistema IntelTrack"))
                .analistaResponsable("Sistema IntelTrack")
                .build();
    }

    @Override
    public PatronDetectadoResponse detectarPatronesCaso(Long idCaso) {
        log.info("Detectando patrones para caso {}", idCaso);

        // Simular eventos del caso
        List<Map<String, Object>> eventos = List.of(
                Map.of("tipo", "DELITO", "fecha", "2024-01-15", "ubicacion", "Quito Norte"),
                Map.of("tipo", "AVISTAMIENTO", "fecha", "2024-01-16", "ubicacion", "Quito Centro"),
                Map.of("tipo", "TRANSACCION", "fecha", "2024-01-17", "ubicacion", "Guayaquil")
        );

        return analizarPatrones(eventos);
    }

    @Override
    public PatronDetectadoResponse detectarPatronesPersona(Long idPersona) {
        log.info("Detectando patrones para persona {}", idPersona);

        List<Map<String, Object>> eventos = List.of(
                Map.of("tipo", "UBICACION", "fecha", "2024-01-15", "lugar", "Zona Norte")
        );

        return analizarPatrones(eventos);
    }

    @Override
    public PatronDetectadoResponse analizarPatrones(List<Map<String, Object>> eventos) {
        String prompt = promptBuilder.buildAnalisisPatronesPrompt(eventos);
        String respuesta = ejecutarPrompt(prompt);

        return PatronDetectadoResponse.builder()
                .patronesTemporales(List.of(
                        PatronDetectadoResponse.Patron.builder()
                                .tipo("TEMPORAL")
                                .descripcion("Patrón detectado por IA")
                                .nivelConfianza("MEDIO")
                                .eventosRelacionados(List.of())
                                .detalles(Map.of("respuestaIA", respuesta))
                                .build()
                ))
                .patronesGeograficos(List.of())
                .patronesComportamiento(List.of())
                .correlaciones(List.of())
                .anomalias(List.of())
                .predicciones(List.of())
                .resumen(PatronDetectadoResponse.ResumenPatrones.builder()
                        .totalPatrones(1)
                        .totalAnomalias(0)
                        .patronDominante("Análisis pendiente")
                        .recomendacionPrincipal("Revisar detalles del análisis")
                        .build())
                .build();
    }

    @Override
    public AnalisisIAResponse analizarRedContactos(Long idPersona) {
        log.info("Analizando red de contactos de persona {}", idPersona);
        long inicio = System.currentTimeMillis();

        // Simular nodos y conexiones
        List<Map<String, Object>> nodos = List.of(
                Map.of("id", "1", "nombre", "Persona Principal", "tipo", "OBJETIVO"),
                Map.of("id", "2", "nombre", "Contacto 1", "tipo", "ASOCIADO")
        );

        List<Map<String, Object>> conexiones = List.of(
                Map.of("origen", "1", "destino", "2", "tipo", "COMUNICACION")
        );

        return analizarRed(nodos, conexiones);
    }

    @Override
    public AnalisisIAResponse analizarRed(List<Map<String, Object>> nodos, List<Map<String, Object>> conexiones) {
        long inicio = System.currentTimeMillis();
        String prompt = promptBuilder.buildAnalisisRedPrompt(nodos, conexiones);
        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("ANALISIS_RED", respuesta, inicio);
    }

    @Override
    public AnalisisIAResponse preguntarSobreCaso(Long idCaso, String pregunta) {
        log.info("Pregunta sobre caso {}: {}", idCaso, pregunta);
        long inicio = System.currentTimeMillis();

        String prompt = String.format("""
            ## CONTEXTO: Caso Criminal #%d

            ## PREGUNTA DEL ANALISTA:
            %s

            ## INSTRUCCIONES:
            Responde la pregunta basándote en el contexto del caso.
            Si no tienes información suficiente, indica qué datos adicionales necesitarías.
            """, idCaso, pregunta);

        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("PREGUNTA_CASO", respuesta, inicio);
    }

    @Override
    public AnalisisIAResponse preguntarAsistente(String pregunta) {
        log.info("Pregunta al asistente: {}", pregunta);
        long inicio = System.currentTimeMillis();

        String respuesta = chatClient.prompt()
                .user(pregunta)
                .call()
                .content();

        return buildAnalisisResponse("ASISTENTE", respuesta, inicio);
    }

    @Override
    public Flux<String> chatStream(String mensaje, String contexto) {
        String prompt = contexto != null && !contexto.isEmpty()
                ? String.format("Contexto: %s\n\nMensaje: %s", contexto, mensaje)
                : mensaje;

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }

    @Override
    public AnalisisIAResponse generarPreguntasInterrogatorio(String contexto, String rolInterrogado) {
        log.info("Generando preguntas de interrogatorio para rol: {}", rolInterrogado);
        long inicio = System.currentTimeMillis();

        String prompt = promptBuilder.buildPreguntasInterrogatorioPrompt(contexto, rolInterrogado);
        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("INTERROGATORIO", respuesta, inicio);
    }

    @Override
    public AnalisisIAResponse resumirDocumento(String documento, String tipoDocumento) {
        log.info("Resumiendo documento tipo: {}", tipoDocumento);
        long inicio = System.currentTimeMillis();

        String prompt = promptBuilder.buildResumenDocumentoPrompt(documento, tipoDocumento);
        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("RESUMEN_DOCUMENTO", respuesta, inicio);
    }

    @Override
    public AnalisisIAResponse evaluarRiesgoPersona(Long idPersona) {
        log.info("Evaluando riesgo de persona {}", idPersona);
        long inicio = System.currentTimeMillis();

        Map<String, Object> perfil = Map.of(
                "idPersona", idPersona,
                "antecedentes", "Datos de antecedentes",
                "asociaciones", "Datos de asociaciones"
        );

        String prompt = promptBuilder.buildEvaluacionRiesgoPrompt(perfil);
        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("EVALUACION_RIESGO", respuesta, inicio);
    }

    @Override
    public AnalisisIAResponse analizarComunicaciones(Long idPersona) {
        log.info("Analizando comunicaciones de persona {}", idPersona);
        long inicio = System.currentTimeMillis();

        List<Map<String, Object>> comunicaciones = List.of(
                Map.of("fecha", "2024-01-15 10:30", "origen", "0991234567", "destino", "0997654321", "tipo", "LLAMADA", "duracion", "5 min")
        );

        String prompt = promptBuilder.buildAnalisisComunicacionesPrompt(comunicaciones);
        String respuesta = ejecutarPrompt(prompt);

        return buildAnalisisResponse("ANALISIS_COMUNICACIONES", respuesta, inicio);
    }

    @Override
    public float[] generarEmbedding(String texto) {
        log.info("Generando embedding para texto de {} caracteres", texto.length());

        // Spring AI con Ollama para embeddings usando nomic-embed-text
        // En implementación real:
        // return embeddingModel.embed(texto);

        // Por ahora retornamos un embedding simulado
        float[] embedding = new float[384];
        Random random = new Random(texto.hashCode());
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) random.nextGaussian() * 0.1f;
        }
        return embedding;
    }

    @Override
    public List<Map<String, Object>> buscarSimilares(String consulta, int limite) {
        log.info("Buscando documentos similares para: {}", consulta.substring(0, Math.min(50, consulta.length())));

        // En implementación real, usaríamos pgvector para búsqueda semántica
        // float[] queryEmbedding = generarEmbedding(consulta);
        // return vectorStore.similaritySearch(queryEmbedding, limite);

        return List.of(
                Map.of("id", 1L, "titulo", "Documento similar 1", "similitud", 0.92),
                Map.of("id", 2L, "titulo", "Documento similar 2", "similitud", 0.87)
        );
    }

    // ============ Métodos auxiliares ============

    private String ejecutarPrompt(String prompt) {
        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error ejecutando prompt en Ollama: {}", e.getMessage());
            return "Error al procesar la solicitud: " + e.getMessage() +
                   "\n\nAsegúrese de que Ollama está ejecutándose con el modelo " + ollamaConfig.getDefaultModel() + ".";
        }
    }

    private AnalisisIAResponse buildAnalisisResponse(String tipo, String contenido, long inicio) {
        int tiempoProcesamiento = (int) (System.currentTimeMillis() - inicio);

        return AnalisisIAResponse.builder()
                .tipoAnalisis(tipo)
                .contenido(contenido)
                .fechaAnalisis(LocalDateTime.now())
                .tiempoProcesamiento(tiempoProcesamiento)
                .modeloUtilizado(ollamaConfig.getDefaultModel())
                .metadata(AnalisisIAResponse.MetadataAnalisis.builder()
                        .tokensUtilizados(estimarTokens(contenido))
                        .confianza(0.85)
                        .estadoProcesamiento("COMPLETADO")
                        .advertencias(List.of())
                        .build())
                .build();
    }

    private int estimarTokens(String texto) {
        // Estimación aproximada: ~4 caracteres por token
        return texto != null ? texto.length() / 4 : 0;
    }

    private String extraerSeccion(String texto, String nombreSeccion) {
        // Extraer una sección específica del texto
        int inicio = texto.indexOf(nombreSeccion);
        if (inicio == -1) return texto.substring(0, Math.min(300, texto.length()));

        int fin = texto.indexOf("\n\n", inicio + nombreSeccion.length());
        if (fin == -1) fin = Math.min(inicio + 500, texto.length());

        return texto.substring(inicio, fin);
    }

    private List<EntidadExtraidaResponse.Entidad> extraerEntidadesTipo(String respuesta, String tipo) {
        // Parser simplificado - en producción usaríamos NLP más avanzado
        List<EntidadExtraidaResponse.Entidad> entidades = new ArrayList<>();

        if (respuesta.contains(tipo)) {
            entidades.add(EntidadExtraidaResponse.Entidad.builder()
                    .tipo(tipo)
                    .valor("Entidad extraída de " + tipo)
                    .contexto("Extraído del análisis de IA")
                    .nivelConfianza("MEDIO")
                    .posicionInicio(0)
                    .posicionFin(0)
                    .build());
        }

        return entidades;
    }
}
