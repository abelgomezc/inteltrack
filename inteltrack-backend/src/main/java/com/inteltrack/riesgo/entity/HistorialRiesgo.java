package com.inteltrack.riesgo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Historial de cambios en el perfil de riesgo.
 * Permite análisis de tendencias y auditoría.
 */
@Entity
@Table(name = "historial_riesgo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialRiesgo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_perfil_riesgo")
    private Long idPerfilRiesgo;

    @Column(name = "puntuacion_anterior")
    private Double puntuacionAnterior;

    @Column(name = "puntuacion_nueva")
    private Double puntuacionNueva;

    @Column(name = "motivo_cambio", length = 500)
    private String motivoCambio;

    @Column(name = "fecha_calculo")
    @Builder.Default
    private LocalDateTime fechaCalculo = LocalDateTime.now();
}
