package com.inteltrack.comunicaciones.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Resultado de análisis de registros de llamadas (CDR).
 */
@Builder
public record AnalisisCDR(
        String numeroAnalizado,
        Long idPersona,
        String nombrePersona,
        LocalDateTime periodoDesde,
        LocalDateTime periodoHasta,

        // Estadísticas generales
        Integer totalLlamadas,
        Integer totalSMS,
        Long duracionTotalSegundos,
        Double duracionPromedioSegundos,

        // Patrones de comunicación
        List<ContactoFrecuente> contactosFrecuentes,
        Map<Integer, Integer> llamadasPorHora,      // Hora del día -> cantidad
        Map<String, Integer> llamadasPorDiaSemana,  // Día -> cantidad

        // Anomalías detectadas
        List<AnomaliaDetectada> anomalias,
        Integer llamadasSospechosas,
        Integer llamadasInternacionales,
        List<String> antenasMasFrecuentes,

        // Gráfico de red
        List<NodoRed> redContactos
) {
    @Builder
    public record ContactoFrecuente(
            String numero,
            Long idPersona,
            String nombrePersona,
            Integer totalLlamadas,
            Integer totalSMS,
            Long duracionTotalSegundos,
            LocalDateTime primeraLlamada,
            LocalDateTime ultimaLlamada,
            String tipoRelacion  // FRECUENTE, MODERADO, OCASIONAL
    ) {}

    @Builder
    public record AnomaliaDetectada(
            String tipo,        // HORARIO_INUSUAL, DURACION_EXTREMA, PATRON_RAFAGA, etc.
            String descripcion,
            LocalDateTime fechaDeteccion,
            Double severidad    // 0.0 a 1.0
    ) {}

    @Builder
    public record NodoRed(
            String id,
            String numero,
            String nombre,
            Long idPersona,
            Integer totalInteracciones,
            Double peso,        // Para visualización
            String grupo        // Cluster de contactos
    ) {}
}
