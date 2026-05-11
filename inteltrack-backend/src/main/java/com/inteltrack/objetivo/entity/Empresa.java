package com.inteltrack.objetivo.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa una empresa investigada.
 * Todos los datos son ficticios para propósitos de demostración.
 */
@Entity
@Table(name = "empresas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empresa extends BaseEntity {

    @Column(name = "razon_social", nullable = false, length = 200)
    private String razonSocial;

    @Column(name = "nombre_comercial", length = 200)
    private String nombreComercial;

    @Column(name = "ruc", unique = true, length = 20)
    private String ruc;

    @Column(name = "tipo", length = 50)
    private String tipo;

    @Column(name = "actividad", length = 200)
    private String actividad;

    @Column(name = "direccion", columnDefinition = "TEXT")
    private String direccion;

    @Column(name = "ciudad", length = 100)
    private String ciudad;

    @Column(name = "pais", length = 100)
    @Builder.Default
    private String pais = "Ecuador";

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "correo", length = 255)
    private String correo;

    @Column(name = "sitio_web", length = 255)
    private String sitioWeb;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_riesgo", nullable = false, length = 10)
    @Builder.Default
    private NivelRiesgo nivelRiesgo = NivelRiesgo.BAJO;

    @Column(name = "es_empresa_fachada", nullable = false)
    @Builder.Default
    private Boolean esEmpresaFachada = false;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    // Método de utilidad
    public String getNombreMostrar() {
        return nombreComercial != null ? nombreComercial : razonSocial;
    }
}
