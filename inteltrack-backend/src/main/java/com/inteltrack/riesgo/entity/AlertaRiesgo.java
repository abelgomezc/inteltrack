package com.inteltrack.riesgo.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Alertas generadas por el sistema de predicción de riesgo.
 * Notifica a los analistas sobre cambios significativos o situaciones de riesgo.
 */
@Entity
@Table(name = "alertas_riesgo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertaRiesgo extends BaseEntity {

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "id_caso")
    private Long idCaso;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_alerta", nullable = false, length = 50)
    private TipoAlerta tipoAlerta;

    @Enumerated(EnumType.STRING)
    @Column(name = "severidad", nullable = false, length = 20)
    private Severidad severidad;

    @Column(name = "titulo", nullable = false, length = 300)
    private String titulo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "recomendacion", columnDefinition = "TEXT")
    private String recomendacion;

    @Column(name = "activa", nullable = false)
    @Builder.Default
    private Boolean activa = true;

    @Column(name = "fecha_generacion")
    @Builder.Default
    private LocalDateTime fechaGeneracion = LocalDateTime.now();

    @Column(name = "fecha_atendida")
    private LocalDateTime fechaAtendida;

    @Column(name = "atendida_por", length = 100)
    private String atendidaPor;

    public enum TipoAlerta {
        INCREMENTO_RIESGO,
        PATRON_ANOMALO,
        NUEVA_ASOCIACION_CRIMINAL,
        REINCIDENCIA_PROBABLE,
        ACTIVIDAD_SOSPECHOSA,
        UBICACION_RIESGO,
        COMUNICACION_INUSUAL,
        CAMBIO_COMPORTAMIENTO,
        PROXIMIDAD_OBJETIVO,
        CORRELACION_DETECTADA
    }

    public enum Severidad {
        INFORMATIVA,
        BAJA,
        MEDIA,
        ALTA,
        CRITICA
    }
}
