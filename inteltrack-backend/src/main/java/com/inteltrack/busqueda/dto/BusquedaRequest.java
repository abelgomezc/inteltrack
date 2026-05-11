package com.inteltrack.busqueda.dto;

import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

/**
 * DTO para solicitar una búsqueda OSINT.
 */
public record BusquedaRequest(
        @NotBlank(message = "El término de búsqueda es requerido")
        String termino,

        TipoBusqueda tipoBusqueda,

        Set<TipoFuente> fuentes,        // Si es null, usa todas las disponibles

        Boolean incluirFuentesExternas, // Por defecto true

        Integer limiteResultados,       // Por defecto 100

        Double umbralRelevancia,        // Mínimo 0.0, por defecto 0.3

        String idInvestigacion,         // Para asociar a una investigación

        String notas
) {}
