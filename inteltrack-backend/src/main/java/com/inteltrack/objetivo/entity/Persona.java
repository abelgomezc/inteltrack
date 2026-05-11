package com.inteltrack.objetivo.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa una persona investigada.
 * Todos los datos son ficticios para propósitos de demostración.
 */
@Entity
@Table(name = "personas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Persona extends BaseEntity {

    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "alias", length = 200)
    private String alias;

    @Column(name = "cedula", unique = true, length = 20)
    private String cedula;

    @Column(name = "pasaporte", unique = true, length = 20)
    private String pasaporte;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nacionalidad", length = 50)
    @Builder.Default
    private String nacionalidad = "Ecuatoriana";

    @Enumerated(EnumType.STRING)
    @Column(name = "genero", length = 10)
    private Genero genero;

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

    @Column(name = "ocupacion", length = 100)
    private String ocupacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_riesgo", nullable = false, length = 10)
    @Builder.Default
    private NivelRiesgo nivelRiesgo = NivelRiesgo.BAJO;

    @Column(name = "puntuacion_riesgo", nullable = false)
    @Builder.Default
    private Integer puntuacionRiesgo = 0;

    @Column(name = "tiene_antecedentes", nullable = false)
    @Builder.Default
    private Boolean tieneAntecedentes = false;

    @Column(name = "es_buscado", nullable = false)
    @Builder.Default
    private Boolean esBuscado = false;

    @Column(name = "foto_url", columnDefinition = "TEXT")
    private String fotoUrl;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    // Relaciones
    @OneToMany(mappedBy = "persona", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AliasPersona> aliasAdicionales = new ArrayList<>();

    @OneToMany(mappedBy = "persona", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<IdentidadDigital> identidadesDigitales = new ArrayList<>();

    // Métodos de utilidad
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public void agregarAlias(AliasPersona aliasPersona) {
        aliasAdicionales.add(aliasPersona);
        aliasPersona.setPersona(this);
    }

    public void agregarIdentidadDigital(IdentidadDigital identidad) {
        identidadesDigitales.add(identidad);
        identidad.setPersona(this);
    }
}
