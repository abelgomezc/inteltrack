package com.inteltrack.ia;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Constructor de prompts especializados para análisis de inteligencia.
 * Genera prompts optimizados para diferentes tipos de análisis.
 */
@Component
public class PromptBuilder {

    // ============ Análisis de Casos ============

    public String buildAnalisisCasoPrompt(String tituloCaso, String descripcion,
                                          List<String> personas, List<String> evidencias) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ANÁLISIS DE CASO CRIMINAL\n\n");
        sb.append("### Caso: ").append(tituloCaso).append("\n\n");
        sb.append("### Descripción:\n").append(descripcion).append("\n\n");

        if (personas != null && !personas.isEmpty()) {
            sb.append("### Personas Involucradas:\n");
            personas.forEach(p -> sb.append("- ").append(p).append("\n"));
            sb.append("\n");
        }

        if (evidencias != null && !evidencias.isEmpty()) {
            sb.append("### Evidencias:\n");
            evidencias.forEach(e -> sb.append("- ").append(e).append("\n"));
            sb.append("\n");
        }

        sb.append("""
            ### Instrucciones de Análisis:
            1. Proporciona un resumen ejecutivo del caso (2-3 párrafos)
            2. Identifica los elementos clave y su relevancia
            3. Señala posibles líneas de investigación
            4. Indica cualquier patrón o conexión relevante
            5. Sugiere próximos pasos recomendados

            Responde de forma estructurada y profesional.
            """);

        return sb.toString();
    }

    // ============ Extracción de Entidades ============

    public String buildExtraccionEntidadesPrompt(String texto) {
        return """
            ## EXTRACCIÓN DE ENTIDADES

            Analiza el siguiente texto y extrae todas las entidades relevantes para una investigación criminal.

            ### Texto a analizar:
            %s

            ### Entidades a extraer:
            1. **PERSONAS**: Nombres completos, alias, apodos
            2. **ORGANIZACIONES**: Empresas, grupos, bandas
            3. **LUGARES**: Direcciones, ciudades, países, ubicaciones específicas
            4. **FECHAS**: Fechas, períodos, horarios mencionados
            5. **VEHÍCULOS**: Placas, marcas, modelos, colores
            6. **COMUNICACIONES**: Números de teléfono, emails, redes sociales
            7. **DOCUMENTOS**: Cédulas, pasaportes, licencias
            8. **MONTOS**: Cantidades de dinero, transacciones

            ### Formato de respuesta:
            Para cada entidad encontrada indica:
            - Tipo de entidad
            - Valor extraído
            - Contexto en el que aparece
            - Nivel de confianza (ALTO, MEDIO, BAJO)

            Responde en formato estructurado.
            """.formatted(texto);
    }

    // ============ Generación de Reportes ============

    public String buildReporteInteligenciaPrompt(String tipoReporte, Map<String, Object> datos) {
        StringBuilder sb = new StringBuilder();
        sb.append("## GENERACIÓN DE REPORTE DE INTELIGENCIA\n\n");
        sb.append("### Tipo de Reporte: ").append(tipoReporte).append("\n\n");
        sb.append("### Datos del Reporte:\n");

        datos.forEach((key, value) -> {
            sb.append("- **").append(key).append("**: ").append(value).append("\n");
        });

        sb.append("""

            ### Instrucciones:
            Genera un reporte de inteligencia profesional que incluya:

            1. **ENCABEZADO**
               - Clasificación de seguridad: CONFIDENCIAL
               - Fecha y hora de generación
               - Analista: Sistema IntelTrack

            2. **RESUMEN EJECUTIVO**
               - Síntesis en 2-3 párrafos de los hallazgos principales

            3. **ANÁLISIS DETALLADO**
               - Descripción de hechos relevantes
               - Conexiones identificadas
               - Patrones detectados

            4. **EVALUACIÓN DE AMENAZAS**
               - Nivel de riesgo (BAJO/MEDIO/ALTO/CRÍTICO)
               - Factores de riesgo identificados

            5. **RECOMENDACIONES**
               - Acciones sugeridas
               - Prioridades de investigación

            6. **ANEXOS** (si aplica)
               - Referencias a evidencias
               - Fuentes consultadas

            Usa formato profesional de agencias de inteligencia.
            """);

        return sb.toString();
    }

    // ============ Análisis de Patrones ============

    public String buildAnalisisPatronesPrompt(List<Map<String, Object>> eventos) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ANÁLISIS DE PATRONES CRIMINALES\n\n");
        sb.append("### Eventos a Analizar:\n\n");

        for (int i = 0; i < eventos.size(); i++) {
            Map<String, Object> evento = eventos.get(i);
            sb.append("#### Evento ").append(i + 1).append(":\n");
            evento.forEach((key, value) -> {
                sb.append("- ").append(key).append(": ").append(value).append("\n");
            });
            sb.append("\n");
        }

        sb.append("""
            ### Instrucciones de Análisis:
            1. Identifica patrones temporales (fechas, horarios, frecuencias)
            2. Identifica patrones geográficos (ubicaciones, rutas, zonas)
            3. Identifica patrones de comportamiento (modus operandi)
            4. Detecta correlaciones entre eventos
            5. Señala anomalías o irregularidades
            6. Predice posibles eventos futuros basándote en los patrones

            Proporciona un análisis detallado con nivel de confianza para cada patrón identificado.
            """);

        return sb.toString();
    }

    // ============ Análisis de Red de Contactos ============

    public String buildAnalisisRedPrompt(List<Map<String, Object>> nodos,
                                         List<Map<String, Object>> conexiones) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ANÁLISIS DE RED DE CONTACTOS\n\n");

        sb.append("### Nodos (Personas/Entidades):\n");
        nodos.forEach(nodo -> {
            sb.append("- ID: ").append(nodo.get("id"));
            sb.append(", Nombre: ").append(nodo.get("nombre"));
            sb.append(", Tipo: ").append(nodo.get("tipo")).append("\n");
        });

        sb.append("\n### Conexiones:\n");
        conexiones.forEach(conn -> {
            sb.append("- ").append(conn.get("origen"));
            sb.append(" → ").append(conn.get("destino"));
            sb.append(" (").append(conn.get("tipo")).append(")\n");
        });

        sb.append("""

            ### Instrucciones de Análisis:
            1. Identifica los nodos centrales (mayor número de conexiones)
            2. Detecta clusters o grupos dentro de la red
            3. Identifica posibles líderes o coordinadores
            4. Señala nodos puente que conectan diferentes grupos
            5. Evalúa la fortaleza de las conexiones
            6. Identifica vulnerabilidades en la estructura de la red

            Proporciona recomendaciones para desarticular la red si es criminal.
            """);

        return sb.toString();
    }

    // ============ Resumen de Documentos ============

    public String buildResumenDocumentoPrompt(String documento, String tipoDocumento) {
        return """
            ## RESUMEN DE DOCUMENTO

            ### Tipo de Documento: %s

            ### Contenido:
            %s

            ### Instrucciones:
            1. Genera un resumen ejecutivo (máximo 200 palabras)
            2. Lista los puntos clave del documento
            3. Identifica información relevante para investigación
            4. Extrae cualquier dato que pueda ser evidencia
            5. Señala inconsistencias o información que requiera verificación

            Responde de forma estructurada y concisa.
            """.formatted(tipoDocumento, documento);
    }

    // ============ Evaluación de Riesgo ============

    public String buildEvaluacionRiesgoPrompt(Map<String, Object> perfilPersona) {
        StringBuilder sb = new StringBuilder();
        sb.append("## EVALUACIÓN DE RIESGO\n\n");
        sb.append("### Perfil de la Persona:\n");

        perfilPersona.forEach((key, value) -> {
            sb.append("- **").append(key).append("**: ").append(value).append("\n");
        });

        sb.append("""

            ### Instrucciones de Evaluación:
            1. Analiza los factores de riesgo presentes
            2. Identifica factores protectores
            3. Evalúa la probabilidad de comportamiento delictivo
            4. Clasifica el nivel de riesgo: MUY BAJO, BAJO, MEDIO, ALTO, MUY ALTO, CRÍTICO
            5. Justifica tu evaluación con los datos proporcionados
            6. Sugiere medidas de monitoreo o intervención

            Sé objetivo y basa tu análisis en los hechos proporcionados.
            """);

        return sb.toString();
    }

    // ============ Interrogatorio Sugerido ============

    public String buildPreguntasInterrogatorioPrompt(String contexto, String rol) {
        return """
            ## GENERACIÓN DE PREGUNTAS PARA INTERROGATORIO

            ### Contexto del Caso:
            %s

            ### Rol del Interrogado: %s

            ### Instrucciones:
            Genera un conjunto de preguntas estratégicas para el interrogatorio considerando:

            1. **PREGUNTAS DE APERTURA** (3-5 preguntas)
               - Establecer rapport
               - Verificar información básica

            2. **PREGUNTAS DE DESARROLLO** (5-7 preguntas)
               - Obtener detalles del caso
               - Explorar inconsistencias

            3. **PREGUNTAS DE PROFUNDIZACIÓN** (3-5 preguntas)
               - Confirmar o descartar hipótesis
               - Obtener información sobre otros involucrados

            4. **PREGUNTAS DE CIERRE** (2-3 preguntas)
               - Verificar comprensión
               - Obtener información adicional voluntaria

            Indica para cada pregunta:
            - El objetivo de la pregunta
            - Posibles respuestas esperadas
            - Siguiente pregunta según la respuesta
            """.formatted(contexto, rol);
    }

    // ============ Análisis de Comunicaciones ============

    public String buildAnalisisComunicacionesPrompt(List<Map<String, Object>> comunicaciones) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ANÁLISIS DE COMUNICACIONES\n\n");
        sb.append("### Registro de Comunicaciones:\n\n");

        for (Map<String, Object> com : comunicaciones) {
            sb.append("- Fecha: ").append(com.get("fecha"));
            sb.append(", De: ").append(com.get("origen"));
            sb.append(", A: ").append(com.get("destino"));
            sb.append(", Tipo: ").append(com.get("tipo"));
            sb.append(", Duración: ").append(com.get("duracion")).append("\n");
        }

        sb.append("""

            ### Instrucciones de Análisis:
            1. Identifica patrones de comunicación (horarios frecuentes, contactos recurrentes)
            2. Detecta anomalías (comunicaciones inusuales, cambios de patrón)
            3. Identifica posibles comunicaciones de coordinación criminal
            4. Mapea la red de contactos basándote en la frecuencia
            5. Señala comunicaciones que requieran investigación adicional

            Proporciona visualización temporal de los patrones detectados.
            """);

        return sb.toString();
    }
}
