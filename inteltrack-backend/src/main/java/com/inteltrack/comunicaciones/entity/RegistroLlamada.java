package com.inteltrack.comunicaciones.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa un registro de llamada (CDR - Call Detail Record).
 * Datos simulados para demostración.
 */
@Entity
@Table(name = "registros_llamadas", indexes = {
        @Index(name = "idx_llamada_fecha", columnList = "fecha_llamada"),
        @Index(name = "idx_llamada_origen", columnList = "numero_origen"),
        @Index(name = "idx_llamada_destino", columnList = "numero_destino")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroLlamada extends BaseEntity {

    @Column(name = "numero_origen", nullable = false, length = 20)
    private String numeroOrigen;

    @Column(name = "numero_destino", nullable = false, length = 20)
    private String numeroDestino;

    @Column(name = "fecha_llamada", nullable = false)
    private LocalDateTime fechaLlamada;

    @Column(name = "duracion_segundos", nullable = false)
    private Integer duracionSegundos;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_llamada", nullable = false, length = 20)
    private TipoLlamada tipoLlamada;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_llamada", nullable = false, length = 20)
    private EstadoLlamada estadoLlamada;

    @Column(name = "id_persona_origen")
    private Long idPersonaOrigen;

    @Column(name = "id_persona_destino")
    private Long idPersonaDestino;

    @Column(name = "imei_origen", length = 20)
    private String imeiOrigen;

    @Column(name = "imei_destino", length = 20)
    private String imeiDestino;

    @Column(name = "antena_origen", length = 50)
    private String antenaOrigen;

    @Column(name = "antena_destino", length = 50)
    private String antenDestino;

    @Column(name = "latitud_origen")
    private Double latitudOrigen;

    @Column(name = "longitud_origen")
    private Double longitudOrigen;

    @Column(name = "latitud_destino")
    private Double latitudDestino;

    @Column(name = "longitud_destino")
    private Double longitudDestino;

    @Column(name = "operador_origen", length = 50)
    private String operadorOrigen;

    @Column(name = "operador_destino", length = 50)
    private String operadorDestino;

    @Column(name = "es_internacional", nullable = false)
    @Builder.Default
    private Boolean esInternacional = false;

    @Column(name = "es_sospechosa", nullable = false)
    @Builder.Default
    private Boolean esSospechosa = false;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    public enum TipoLlamada {
        VOZ_ENTRANTE,
        VOZ_SALIENTE,
        SMS_ENTRANTE,
        SMS_SALIENTE,
        DATOS,
        VIDEOLLAMADA
    }

    public enum EstadoLlamada {
        COMPLETADA,
        NO_CONTESTADA,
        OCUPADO,
        RECHAZADA,
        FALLIDA
    }
}
