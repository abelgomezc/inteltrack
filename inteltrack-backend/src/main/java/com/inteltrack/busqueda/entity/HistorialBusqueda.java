package com.inteltrack.busqueda.entity;

import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad para almacenar el historial de búsquedas OSINT.
 */
@Entity
@Table(name = "historial_busquedas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialBusqueda extends BaseEntity {

    @Column(name = "id_busqueda", unique = true, nullable = false, length = 50)
    private String idBusqueda;

    @Column(name = "termino", nullable = false, length = 500)
    private String termino;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_busqueda", nullable = false, length = 20)
    private TipoBusqueda tipoBusqueda;

    @Column(name = "usuario", nullable = false, length = 100)
    private String usuario;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "duracion_ms")
    private Long duracionMs;

    @Column(name = "total_resultados", nullable = false)
    @Builder.Default
    private Integer totalResultados = 0;

    @Column(name = "fuentes_consultadas")
    private Integer fuentesConsultadas;

    @Column(name = "fuentes_con_error")
    private Integer fuentesConError;

    @Column(name = "resultados_json", columnDefinition = "TEXT")
    private String resultadosJson;

    @Column(name = "id_investigacion")
    private Long idInvestigacion;

    @Column(name = "ip_origen", length = 50)
    private String ipOrigen;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;
}
