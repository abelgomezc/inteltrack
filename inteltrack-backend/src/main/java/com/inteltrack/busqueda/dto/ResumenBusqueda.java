package com.inteltrack.busqueda.dto;

import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO con el resumen completo de una búsqueda OSINT.
 */
@Builder
public record ResumenBusqueda(
        String idBusqueda,
        String termino,
        TipoBusqueda tipoBusqueda,
        String usuario,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        Long duracionMs,
        Integer totalResultados,
        Map<TipoFuente, Integer> resultadosPorFuente,
        Map<TipoFuente, String> erroresPorFuente,
        List<ResultadoBusqueda> resultados,
        Boolean completado,
        String idInvestigacion
) {}
