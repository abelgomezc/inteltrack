package com.inteltrack.investigacion.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "casos_criminales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Caso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_caso", unique = true, nullable = false, length = 30)
    private String numeroCaso;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "tipo_delito", nullable = false, length = 100)
    private String tipoDelito;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CategoriaCaso categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoCaso estado = EstadoCaso.ABIERTO;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_prioridad", nullable = false, length = 10)
    @Builder.Default
    private PrioridadCaso nivelPrioridad = PrioridadCaso.NORMAL;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_cierre")
    private LocalDate fechaCierre;

    @Column(length = 100)
    private String ciudad;

    @Column(length = 100)
    @Builder.Default
    private String pais = "Ecuador";

    @Column(name = "fiscal_asignado", length = 150)
    private String fiscalAsignado;

    @Column(columnDefinition = "TEXT")
    private String notas;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public enum EstadoCaso {
        ABIERTO,
        EN_INVESTIGACION,
        CERRADO,
        ARCHIVADO
    }

    public enum PrioridadCaso {
        BAJA,
        NORMAL,
        ALTA,
        CRITICA
    }

    public enum CategoriaCaso {
        NARCOTRAFICO,
        LAVADO_ACTIVOS,
        ROBO,
        FRAUDE,
        TRATA_PERSONAS,
        HOMICIDIO,
        EXTORSION,
        SECUESTRO,
        CORRUPCION,
        CIBERDELITO,
        OTRO
    }
}
