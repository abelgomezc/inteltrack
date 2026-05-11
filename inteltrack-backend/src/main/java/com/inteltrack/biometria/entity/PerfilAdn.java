package com.inteltrack.biometria.entity;

import com.inteltrack.objetivo.entity.Persona;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que representa un perfil de ADN.
 * Todos los datos son ficticios para propositos de demostracion.
 */
@Entity
@Table(name = "perfiles_adn")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilAdn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_adn", unique = true, nullable = false, length = 20)
    private String codigoAdn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona")
    private Persona persona;

    // Loci STR individuales para comparacion
    @Column(name = "locus_d3s1358", length = 10)
    private String locusD3s1358;

    @Column(name = "locus_vwa", length = 10)
    private String locusVwa;

    @Column(name = "locus_fga", length = 10)
    private String locusFga;

    @Column(name = "locus_d8s1179", length = 10)
    private String locusD8s1179;

    @Column(name = "locus_d21s11", length = 10)
    private String locusD21s11;

    @Column(name = "locus_d18s51", length = 10)
    private String locusD18s51;

    @Column(name = "locus_d5s818", length = 10)
    private String locusD5s818;

    @Column(name = "locus_d13s317", length = 10)
    private String locusD13s317;

    @Column(name = "locus_d7s820", length = 10)
    private String locusD7s820;

    @Column(name = "locus_d16s539", length = 10)
    private String locusD16s539;

    @Column(name = "locus_th01", length = 10)
    private String locusTh01;

    @Column(name = "locus_tpox", length = 10)
    private String locusTpox;

    @Column(name = "locus_csf1po", length = 10)
    private String locusCsf1po;

    @Column(name = "locus_amelogenina", length = 5)
    private String locusAmelogenina;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_muestra", nullable = false, length = 30)
    private TipoMuestra tipoMuestra;

    @Column(name = "origen", length = 100)
    private String origen;

    @Column(name = "laboratorio", length = 200)
    private String laboratorio;

    @Column(name = "analista", length = 100)
    private String analista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_caso_origen")
    private com.inteltrack.investigacion.entity.Caso casoOrigen;

    @Column(name = "fecha_analisis")
    private LocalDate fechaAnalisis;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public enum TipoMuestra {
        SANGRE,
        SALIVA,
        CABELLO,
        TEJIDO,
        SEMEN,
        UNAS,
        HUESO,
        OTRO
    }

    // Metodo de utilidad para obtener la secuencia STR formateada
    public String getLociStr() {
        StringBuilder sb = new StringBuilder();
        if (locusD3s1358 != null) sb.append("D3S1358:").append(locusD3s1358).append(";");
        if (locusVwa != null) sb.append("vWA:").append(locusVwa).append(";");
        if (locusFga != null) sb.append("FGA:").append(locusFga).append(";");
        if (locusD8s1179 != null) sb.append("D8S1179:").append(locusD8s1179).append(";");
        if (locusD21s11 != null) sb.append("D21S11:").append(locusD21s11).append(";");
        if (locusD18s51 != null) sb.append("D18S51:").append(locusD18s51).append(";");
        if (locusD5s818 != null) sb.append("D5S818:").append(locusD5s818).append(";");
        if (locusD13s317 != null) sb.append("D13S317:").append(locusD13s317).append(";");
        if (locusD7s820 != null) sb.append("D7S820:").append(locusD7s820).append(";");
        if (locusAmelogenina != null) sb.append("AMEL:").append(locusAmelogenina);
        return sb.toString();
    }
}
