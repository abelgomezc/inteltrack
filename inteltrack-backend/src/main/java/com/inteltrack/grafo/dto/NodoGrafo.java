package com.inteltrack.grafo.dto;

import lombok.*;

import java.util.Map;

/**
 * Representa un nodo en el grafo de relaciones.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodoGrafo {
    private String id;
    private String label;
    private String tipo; // PERSONA, EMPRESA, VEHICULO, etc.
    private String nivelRiesgo;
    private Integer puntuacionRiesgo;
    private String fotoUrl;
    private Boolean esCentral;
    private Map<String, Object> datos;
}
