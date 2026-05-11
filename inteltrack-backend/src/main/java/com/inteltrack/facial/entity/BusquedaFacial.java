package com.inteltrack.facial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Registro de búsquedas faciales en la base de datos.
 * Almacena métricas y resultados de búsquedas 1:N.
 */
@Entity
@Table(name = "busquedas_faciales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusquedaFacial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "url_imagen_consulta", nullable = false, length = 500)
    private String urlImagenConsulta;

    @Column(name = "total_comparaciones")
    private Integer totalComparaciones;

    @Column(name = "coincidencias_encontradas")
    private Integer coincidenciasEncontradas;

    @Column(name = "mejor_coincidencia_id")
    private Long mejorCoincidenciaId;

    @Column(name = "mejor_similitud")
    private Double mejorSimilitud;

    @Column(name = "tiempo_total_ms")
    private Integer tiempoTotalMs;

    @Column(name = "fecha_busqueda")
    @Builder.Default
    private LocalDateTime fechaBusqueda = LocalDateTime.now();

    @Column(name = "realizado_por", length = 100)
    private String realizadoPor;
}
