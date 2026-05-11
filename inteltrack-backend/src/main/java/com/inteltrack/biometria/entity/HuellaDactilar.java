package com.inteltrack.biometria.entity;

import com.inteltrack.objetivo.entity.Persona;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad que representa una huella dactilar.
 * Todos los datos son ficticios para propositos de demostracion.
 */
@Entity
@Table(name = "huellas_dactilares")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HuellaDactilar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_huella", unique = true, nullable = false, length = 20)
    private String codigoHuella;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona")
    private Persona persona;

    @Enumerated(EnumType.STRING)
    @Column(name = "dedo", nullable = false, length = 30)
    private TipoDedo dedo;

    @Column(name = "hash_minutiae", nullable = false, length = 128)
    private String hashMinutiae;

    @Column(name = "plantilla_base64", columnDefinition = "TEXT")
    private String plantillaBase64;

    @Enumerated(EnumType.STRING)
    @Column(name = "calidad", nullable = false, length = 10)
    @Builder.Default
    private CalidadHuella calidad = CalidadHuella.MEDIA;

    @Column(name = "tipo_sensor", length = 50)
    private String tipoSensor;

    @Column(name = "origen", length = 100)
    private String origen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_caso_origen")
    private com.inteltrack.investigacion.entity.Caso casoOrigen;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "registrado_por", length = 100)
    private String registradoPor;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public enum TipoDedo {
        PULGAR_DERECHO,
        INDICE_DERECHO,
        MEDIO_DERECHO,
        ANULAR_DERECHO,
        MENIQUE_DERECHO,
        PULGAR_IZQUIERDO,
        INDICE_IZQUIERDO,
        MEDIO_IZQUIERDO,
        ANULAR_IZQUIERDO,
        MENIQUE_IZQUIERDO
    }

    public enum CalidadHuella {
        BAJA,
        MEDIA,
        ALTA,
        MUY_ALTA
    }
}
