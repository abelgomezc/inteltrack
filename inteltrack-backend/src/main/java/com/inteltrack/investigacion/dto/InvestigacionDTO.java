package com.inteltrack.investigacion.dto;

import com.inteltrack.investigacion.entity.Investigacion.EstadoInvestigacion;
import com.inteltrack.investigacion.entity.Investigacion.PrioridadInvestigacion;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestigacionDTO {
    private Long id;
    private String codigo;
    private String titulo;
    private String descripcion;
    private CasoResumenDTO caso;
    private String liderInvestigacion;
    private EstadoInvestigacion estado;
    private PrioridadInvestigacion prioridad;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaEstimadaCierre;
    private LocalDateTime fechaCierre;
    private String hipotesis;
    private String conclusiones;
    private String observaciones;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String creadoPor;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CasoResumenDTO {
        private Long id;
        private String codigo;
        private String titulo;
    }
}
