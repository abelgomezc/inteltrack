package com.inteltrack.investigacion.dto;

import com.inteltrack.investigacion.entity.Caso.CategoriaCaso;
import com.inteltrack.investigacion.entity.Caso.EstadoCaso;
import com.inteltrack.investigacion.entity.Caso.PrioridadCaso;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CasoDTO {
    private Long id;
    private String numeroCaso;
    private String titulo;
    private String descripcion;
    private String tipoDelito;
    private CategoriaCaso categoria;
    private EstadoCaso estado;
    private PrioridadCaso nivelPrioridad;
    private LocalDate fechaInicio;
    private LocalDate fechaCierre;
    private String ciudad;
    private String pais;
    private String fiscalAsignado;
    private String notas;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
