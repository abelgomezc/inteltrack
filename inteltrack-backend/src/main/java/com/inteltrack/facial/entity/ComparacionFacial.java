package com.inteltrack.facial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Registro de comparaciones faciales realizadas.
 * Almacena resultados y métricas de cada comparación.
 */
@Entity
@Table(name = "comparaciones_faciales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComparacionFacial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_perfil_referencia")
    private Long idPerfilReferencia;

    @Column(name = "id_perfil_comparado")
    private Long idPerfilComparado;

    @Column(name = "url_imagen_consulta", length = 500)
    private String urlImagenConsulta;

    @Column(name = "porcentaje_similitud", nullable = false)
    private Double porcentajeSimilitud;

    @Column(name = "es_coincidencia", nullable = false)
    private Boolean esCoincidencia;

    @Column(name = "umbral_utilizado")
    private Double umbralUtilizado;

    @Column(name = "tiempo_procesamiento_ms")
    private Integer tiempoProcesamientoMs;

    @Column(name = "algoritmo_utilizado", length = 50)
    private String algoritmoUtilizado;

    @Column(name = "metadata_resultado", columnDefinition = "TEXT")
    private String metadataResultado;

    @Column(name = "fecha_comparacion")
    @Builder.Default
    private LocalDateTime fechaComparacion = LocalDateTime.now();

    @Column(name = "realizado_por", length = 100)
    private String realizadoPor;
}
