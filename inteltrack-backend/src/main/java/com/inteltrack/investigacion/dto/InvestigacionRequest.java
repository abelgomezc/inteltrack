package com.inteltrack.investigacion.dto;

import com.inteltrack.investigacion.entity.Investigacion.EstadoInvestigacion;
import com.inteltrack.investigacion.entity.Investigacion.PrioridadInvestigacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestigacionRequest {

    @NotBlank(message = "El titulo es obligatorio")
    @Size(max = 200, message = "El titulo no puede exceder 200 caracteres")
    private String titulo;

    private String descripcion;

    private Long casoId;

    @Size(max = 100, message = "El lider no puede exceder 100 caracteres")
    private String liderInvestigacion;

    private EstadoInvestigacion estado;

    private PrioridadInvestigacion prioridad;

    private LocalDateTime fechaInicio;

    private LocalDateTime fechaEstimadaCierre;

    private String hipotesis;

    private String conclusiones;

    private String observaciones;
}
