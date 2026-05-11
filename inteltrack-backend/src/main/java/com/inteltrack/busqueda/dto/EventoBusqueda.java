package com.inteltrack.busqueda.dto;

import com.inteltrack.busqueda.TipoFuente;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * DTO para eventos SSE durante la búsqueda.
 * Se envía al cliente en tiempo real mientras se procesan las fuentes.
 */
@Builder
public record EventoBusqueda(
        String idBusqueda,
        TipoEvento tipo,
        TipoFuente fuente,
        String mensaje,
        ResultadoBusqueda resultado,    // Solo cuando tipo = RESULTADO
        Integer progreso,               // Porcentaje 0-100
        Integer totalFuentes,
        Integer fuentesProcesadas,
        Integer resultadosEncontrados,
        Long tiempoTranscurridoMs,
        LocalDateTime timestamp
) {
    public enum TipoEvento {
        INICIO,              // Inicio de búsqueda
        FUENTE_INICIADA,     // Comenzando a procesar una fuente
        FUENTE_COMPLETADA,   // Fuente procesada
        FUENTE_ERROR,        // Error en una fuente
        RESULTADO,           // Nuevo resultado encontrado
        PROGRESO,            // Actualización de progreso
        COMPLETADO,          // Búsqueda finalizada
        ERROR                // Error general
    }
}
