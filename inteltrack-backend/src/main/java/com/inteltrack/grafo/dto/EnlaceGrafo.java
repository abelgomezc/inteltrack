package com.inteltrack.grafo.dto;

import lombok.*;

/**
 * Representa un enlace/arista en el grafo de relaciones.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnlaceGrafo {
    private String id;
    private String source;
    private String target;
    private String tipoRelacion;
    private String descripcion;
    private String nivelConfianza;
    private Boolean bidireccional;
    private String fuente;
}
