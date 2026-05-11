package com.inteltrack.objetivo.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa un vehículo registrado.
 * Todos los datos son ficticios para propósitos de demostración.
 */
@Entity
@Table(name = "vehiculos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo extends BaseEntity {

    @Column(name = "placa", nullable = false, unique = true, length = 20)
    private String placa;

    @Column(name = "marca", length = 50)
    private String marca;

    @Column(name = "modelo", length = 50)
    private String modelo;

    @Column(name = "anio")
    private Integer anio;

    @Column(name = "color", length = 30)
    private String color;

    @Column(name = "tipo", length = 30)
    private String tipo;

    @Column(name = "numero_chasis", unique = true, length = 50)
    private String numeroChasis;

    @Column(name = "numero_motor", length = 50)
    private String numeroMotor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_propietario")
    private Persona propietario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(name = "es_robado", nullable = false)
    @Builder.Default
    private Boolean esRobado = false;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    // Método de utilidad
    public String getDescripcion() {
        StringBuilder sb = new StringBuilder();
        if (marca != null) sb.append(marca).append(" ");
        if (modelo != null) sb.append(modelo).append(" ");
        if (anio != null) sb.append("(").append(anio).append(") ");
        sb.append("- ").append(placa);
        return sb.toString().trim();
    }
}
