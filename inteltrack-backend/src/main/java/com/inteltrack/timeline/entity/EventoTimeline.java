package com.inteltrack.timeline.entity;

import com.inteltrack.config.BaseEntity;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa un evento en la línea de tiempo de una investigación.
 */
@Entity
@Table(name = "eventos_timeline", indexes = {
        @Index(name = "idx_evento_fecha", columnList = "fecha_evento"),
        @Index(name = "idx_evento_caso", columnList = "id_caso"),
        @Index(name = "idx_evento_persona", columnList = "id_persona")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventoTimeline extends BaseEntity {

    @Column(name = "fecha_evento", nullable = false)
    private LocalDateTime fechaEvento;

    @Column(name = "fecha_fin_evento")
    private LocalDateTime fechaFinEvento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 30)
    private TipoEvento tipoEvento;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "id_caso")
    private Long idCaso;

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "id_empresa")
    private Long idEmpresa;

    @Column(name = "id_vehiculo")
    private Long idVehiculo;

    @Enumerated(EnumType.STRING)
    @Column(name = "importancia", length = 10)
    @Builder.Default
    private NivelRiesgo importancia = NivelRiesgo.MEDIO;

    @Column(name = "ubicacion", length = 300)
    private String ubicacion;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @Column(name = "fuente_informacion", length = 200)
    private String fuenteInformacion;

    @Column(name = "evidencia_url", length = 500)
    private String evidenciaUrl;

    @Column(name = "verificado", nullable = false)
    @Builder.Default
    private Boolean verificado = false;

    @Column(name = "verificado_por", length = 100)
    private String verificadoPor;

    @Column(name = "etiquetas", length = 500)
    private String etiquetas; // Comma-separated

    @Column(name = "icono", length = 50)
    private String icono;

    @Column(name = "color", length = 20)
    private String color;

    public enum TipoEvento {
        DELITO,              // Crimen cometido
        ARRESTO,             // Detención
        AVISTAMIENTO,        // Visto en ubicación
        TRANSACCION,         // Transacción financiera
        COMUNICACION,        // Llamada, mensaje
        VIAJE,               // Movimiento geográfico
        REUNION,             // Encuentro con otras personas
        TESTIMONIO,          // Declaración de testigo
        EVIDENCIA,           // Hallazgo de evidencia
        ALLANAMIENTO,        // Registro de propiedad
        AUDIENCIA,           // Audiencia judicial
        SENTENCIA,           // Sentencia dictada
        LIBERACION,          // Salida de prisión
        VINCULACION,         // Nueva relación establecida
        ACTIVIDAD_DIGITAL,   // Actividad en redes sociales
        OTRO
    }
}
