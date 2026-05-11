package com.inteltrack.geolocalizacion.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa una ubicación geográfica registrada.
 * Puede ser de una persona, vehículo, teléfono, o evento.
 */
@Entity
@Table(name = "ubicaciones_registro", indexes = {
        @Index(name = "idx_ubicacion_coords", columnList = "latitud, longitud"),
        @Index(name = "idx_ubicacion_fecha", columnList = "fecha_registro"),
        @Index(name = "idx_ubicacion_persona", columnList = "id_persona")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UbicacionRegistro extends BaseEntity {

    @Column(name = "latitud", nullable = false)
    private Double latitud;

    @Column(name = "longitud", nullable = false)
    private Double longitud;

    @Column(name = "altitud")
    private Double altitud;

    @Column(name = "precision_metros")
    private Double precisionMetros;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_fuente", nullable = false, length = 30)
    private TipoFuenteUbicacion tipoFuente;

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "id_vehiculo")
    private Long idVehiculo;

    @Column(name = "id_caso")
    private Long idCaso;

    @Column(name = "nombre_lugar", length = 200)
    private String nombreLugar;

    @Column(name = "direccion", columnDefinition = "TEXT")
    private String direccion;

    @Column(name = "ciudad", length = 100)
    private String ciudad;

    @Column(name = "pais", length = 100)
    @Builder.Default
    private String pais = "Ecuador";

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "es_ubicacion_frecuente", nullable = false)
    @Builder.Default
    private Boolean esUbicacionFrecuente = false;

    @Column(name = "es_punto_interes", nullable = false)
    @Builder.Default
    private Boolean esPuntoInteres = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_confianza", length = 15)
    @Builder.Default
    private NivelConfianza nivelConfianza = NivelConfianza.MEDIO;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    public enum TipoFuenteUbicacion {
        GPS_TELEFONO,
        ANTENA_CELULAR,
        WIFI_TRIANGULACION,
        FOTO_EXIF,
        REGISTRO_MANUAL,
        CAMARA_VIGILANCIA,
        TRANSACCION_BANCARIA,
        PEAJE_VEHICULAR,
        CHECK_IN_SOCIAL,
        TESTIGO
    }

    public enum NivelConfianza {
        MUY_ALTO,   // GPS preciso
        ALTO,       // Triangulación WiFi
        MEDIO,      // Antena celular
        BAJO,       // Estimación
        MUY_BAJO    // Referencia indirecta
    }
}
