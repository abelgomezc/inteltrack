package com.inteltrack.busqueda.dto;

import com.inteltrack.busqueda.TipoFuente;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO que representa un resultado individual de búsqueda OSINT.
 */
@Builder
public record ResultadoBusqueda(
        String id,
        TipoFuente fuente,
        String titulo,
        String descripcion,
        String tipo,                    // persona, empresa, vehiculo, leak, dominio, etc.
        Double relevancia,              // 0.0 a 1.0
        Map<String, Object> datos,      // Datos específicos del resultado
        String urlReferencia,           // URL de origen si aplica
        LocalDateTime fechaEncontrado,
        Boolean esCoincidenciaExacta,
        Map<String, String> metadatos   // Información adicional
) {}
