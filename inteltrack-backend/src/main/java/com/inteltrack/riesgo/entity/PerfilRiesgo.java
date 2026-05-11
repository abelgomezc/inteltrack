package com.inteltrack.riesgo.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Perfil de riesgo calculado mediante algoritmos de ML.
 * Almacena la puntuación de riesgo y factores asociados para cada persona.
 */
@Entity
@Table(name = "perfiles_riesgo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilRiesgo extends BaseEntity {

    @Column(name = "id_persona", unique = true)
    private Long idPersona;

    @Column(name = "puntuacion_riesgo", nullable = false)
    @Builder.Default
    private Double puntuacionRiesgo = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_riesgo", nullable = false, length = 20)
    @Builder.Default
    private NivelRiesgo nivelRiesgo = NivelRiesgo.BAJO;

    @Column(name = "probabilidad_reincidencia")
    private Double probabilidadReincidencia;

    @Column(name = "factores_riesgo", columnDefinition = "TEXT")
    private String factoresRiesgo;  // JSON con factores

    @Column(name = "factores_protectores", columnDefinition = "TEXT")
    private String factoresProtectores;  // JSON con factores

    @Enumerated(EnumType.STRING)
    @Column(name = "tendencia", length = 20)
    private Tendencia tendencia;

    @Column(name = "ultimo_calculo")
    private LocalDateTime ultimoCalculo;

    public enum NivelRiesgo {
        MUY_BAJO,
        BAJO,
        MEDIO,
        ALTO,
        MUY_ALTO,
        CRITICO
    }

    public enum Tendencia {
        MEJORANDO,
        ESTABLE,
        EMPEORANDO,
        INDETERMINADO
    }
}
