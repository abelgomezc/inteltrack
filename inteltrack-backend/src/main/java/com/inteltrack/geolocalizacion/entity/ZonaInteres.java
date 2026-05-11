package com.inteltrack.geolocalizacion.entity;

import com.inteltrack.config.BaseEntity;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que representa una zona de interés para investigación.
 * Puede ser una zona caliente, área de vigilancia, o punto crítico.
 */
@Entity
@Table(name = "zonas_interes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZonaInteres extends BaseEntity {

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_zona", nullable = false, length = 30)
    private TipoZona tipoZona;

    // Centro de la zona
    @Column(name = "latitud_centro", nullable = false)
    private Double latitudCentro;

    @Column(name = "longitud_centro", nullable = false)
    private Double longitudCentro;

    // Radio en metros (para zonas circulares)
    @Column(name = "radio_metros")
    private Double radioMetros;

    // Para zonas poligonales (GeoJSON)
    @Column(name = "poligono_geojson", columnDefinition = "TEXT")
    private String poligonoGeoJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_riesgo", length = 10)
    @Builder.Default
    private NivelRiesgo nivelRiesgo = NivelRiesgo.MEDIO;

    @Column(name = "ciudad", length = 100)
    private String ciudad;

    @Column(name = "pais", length = 100)
    @Builder.Default
    private String pais = "Ecuador";

    @Column(name = "total_incidentes")
    @Builder.Default
    private Integer totalIncidentes = 0;

    @Column(name = "puntuacion_calor")
    @Builder.Default
    private Double puntuacionCalor = 0.0;

    @Column(name = "activa", nullable = false)
    @Builder.Default
    private Boolean activa = true;

    @Column(name = "id_caso")
    private Long idCaso;

    public enum TipoZona {
        ZONA_CALIENTE,          // Alta actividad criminal
        PUNTO_ENCUENTRO,        // Lugar de reunión de sospechosos
        RUTA_FRECUENTE,         // Ruta habitual
        ESCENA_CRIMEN,          // Escena del crimen
        ZONA_VIGILANCIA,        // Área bajo vigilancia
        ZONA_EXCLUSION,         // Área restringida
        PUNTO_TRANSACCION,      // Lugar de transacciones sospechosas
        DOMICILIO,              // Residencia
        LUGAR_TRABAJO,          // Lugar de trabajo
        ZONA_FRONTERIZA         // Área cerca de frontera
    }
}
