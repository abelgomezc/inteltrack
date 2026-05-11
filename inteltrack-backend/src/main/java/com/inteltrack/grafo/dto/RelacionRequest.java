package com.inteltrack.grafo.dto;

import com.inteltrack.grafo.entity.RelacionPersona.NivelConfianza;
import com.inteltrack.grafo.entity.RelacionPersona.TipoRelacion;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Request para crear una relación entre personas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelacionRequest {

    @NotNull(message = "ID de persona origen es requerido")
    private Long idPersonaA;

    @NotNull(message = "ID de persona destino es requerido")
    private Long idPersonaB;

    @NotNull(message = "Tipo de relación es requerido")
    private TipoRelacion tipoRelacion;

    private String descripcion;

    private NivelConfianza nivelConfianza;

    private String fuente;

    @Builder.Default
    private Boolean bidireccional = true;
}
