package com.inteltrack.comunicaciones.dto;

import lombok.Builder;

import java.util.List;

/**
 * Estructura de grafo para visualización de red de contactos.
 * Compatible con bibliotecas como Cytoscape.js, D3.js, Vis.js.
 */
@Builder
public record GrafoContactos(
        List<Nodo> nodos,
        List<Enlace> enlaces,
        MetricasGrafo metricas
) {
    @Builder
    public record Nodo(
            String id,
            String label,
            String tipo,        // persona, telefono, empresa
            Long idEntidad,
            Integer size,       // Basado en centralidad
            String color,
            String grupo,
            Double x,           // Posición sugerida
            Double y,
            java.util.Map<String, Object> datos
    ) {}

    @Builder
    public record Enlace(
            String id,
            String source,
            String target,
            String tipo,        // llamada, sms, asociacion
            Integer weight,     // Número de interacciones
            String color,
            Boolean bidireccional
    ) {}

    @Builder
    public record MetricasGrafo(
            Integer totalNodos,
            Integer totalEnlaces,
            Double densidad,
            String nodoCentral,     // Mayor centralidad
            Integer numClusters,
            List<String> nodosPuente // Conectan clusters
    ) {}
}
