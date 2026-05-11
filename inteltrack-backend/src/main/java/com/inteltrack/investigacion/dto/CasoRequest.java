package com.inteltrack.investigacion.dto;

import com.inteltrack.investigacion.entity.Caso.CategoriaCaso;
import com.inteltrack.investigacion.entity.Caso.EstadoCaso;
import com.inteltrack.investigacion.entity.Caso.PrioridadCaso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CasoRequest {

    @NotBlank(message = "El titulo es obligatorio")
    @Size(max = 200, message = "El titulo no puede exceder 200 caracteres")
    private String titulo;

    private String descripcion;

    @NotBlank(message = "El tipo de delito es obligatorio")
    @Size(max = 100, message = "El tipo de delito no puede exceder 100 caracteres")
    private String tipoDelito;

    @NotNull(message = "La categoria es obligatoria")
    private CategoriaCaso categoria;

    private EstadoCaso estado;

    private PrioridadCaso nivelPrioridad;

    private LocalDate fechaInicio;

    private String ciudad;

    private String pais;

    private String fiscalAsignado;

    private String notas;
}
