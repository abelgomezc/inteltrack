package com.inteltrack.biometria.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa una comparación biométrica entre muestras.
 * Todos los datos son ficticios para propósitos de demostración.
 */
@Entity
@Table(name = "comparaciones_biometricas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComparacionBiometrica extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_biometria", nullable = false, length = 20)
    private TipoBiometria tipoBiometria;

    @Column(name = "id_muestra_1", nullable = false)
    private Long idMuestra1;

    @Column(name = "id_muestra_2", nullable = false)
    private Long idMuestra2;

    @Column(name = "porcentaje_coincidencia", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeCoincidencia;

    @Column(name = "es_coincidencia", nullable = false)
    @Builder.Default
    private Boolean esCoincidencia = false;

    @Column(name = "umbral_utilizado", precision = 5, scale = 2)
    private BigDecimal umbralUtilizado;

    @Column(name = "algoritmo", length = 100)
    private String algoritmo;

    @Column(name = "fecha_comparacion", nullable = false)
    @Builder.Default
    private LocalDateTime fechaComparacion = LocalDateTime.now();

    @Column(name = "realizado_por", length = 100)
    private String realizadoPor;

    @Column(name = "tiempo_proceso_ms")
    private Integer tiempoProcesoMs;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    @Column(name = "validado", nullable = false)
    @Builder.Default
    private Boolean validado = false;

    @Column(name = "validado_por", length = 100)
    private String validadoPor;

    @Column(name = "fecha_validacion")
    private LocalDateTime fechaValidacion;
}
