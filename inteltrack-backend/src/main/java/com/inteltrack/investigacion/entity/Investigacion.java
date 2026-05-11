package com.inteltrack.investigacion.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "investigaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Investigacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_expediente", unique = true, nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoInvestigacion estado = EstadoInvestigacion.ABIERTA;

    @Column(name = "id_analista")
    private Long idAnalista;

    @Column(name = "id_caso_relacionado")
    private Long idCasoRelacionado;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_clasificacion", length = 20)
    @Builder.Default
    private NivelClasificacion nivelClasificacion = NivelClasificacion.INTERNO;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    @Builder.Default
    private PrioridadInvestigacion prioridad = PrioridadInvestigacion.MEDIO;

    @Column(name = "lider_investigacion", length = 100)
    private String liderInvestigacion;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_estimada_cierre")
    private LocalDateTime fechaEstimadaCierre;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(columnDefinition = "TEXT")
    private String hipotesis;

    @Column(columnDefinition = "TEXT")
    private String conclusiones;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "analisis_ia", columnDefinition = "TEXT")
    private String analisisIa;

    @Column(name = "puntuacion_riesgo_ia")
    private Integer puntuacionRiesgoIa;

    @Column(name = "recomendaciones_ia", columnDefinition = "TEXT")
    private String recomendacionesIa;

    @Column(name = "creado_por", length = 50)
    private String creadoPor;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public enum EstadoInvestigacion {
        ABIERTA,
        EN_ANALISIS,
        CERRADA,
        ARCHIVADA,
        ACTIVO,
        EN_INVESTIGACION,
        RESUELTO,
        ARCHIVADO
    }

    public enum NivelClasificacion {
        PUBLICO,
        INTERNO,
        CONFIDENCIAL,
        SECRETO
    }

    public enum PrioridadInvestigacion {
        BAJO,
        MEDIO,
        ALTO,
        CRITICO
    }
}
