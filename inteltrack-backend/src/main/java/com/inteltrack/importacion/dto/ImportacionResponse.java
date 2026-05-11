package com.inteltrack.importacion.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ImportacionResponse {
    private int exitosos;
    private int fallidos;
    private int total;
    private List<String> errores;
    private List<Long> idsCreados;
    private long tiempoProcesamiento;
}
