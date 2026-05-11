package com.inteltrack.grafo.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta con el grafo completo de relaciones.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrafoResponse {

    @Builder.Default
    private List<NodoGrafo> nodos = new ArrayList<>();

    @Builder.Default
    private List<EnlaceGrafo> enlaces = new ArrayList<>();

    private Integer totalNodos;
    private Integer totalEnlaces;
    private String nodoCentral;
    private Integer profundidad;
}
