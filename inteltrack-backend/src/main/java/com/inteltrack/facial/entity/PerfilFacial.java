package com.inteltrack.facial.entity;

import com.inteltrack.config.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Perfil facial con embeddings para reconocimiento.
 * Almacena la imagen y vector de características faciales.
 */
@Entity
@Table(name = "perfiles_faciales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilFacial extends BaseEntity {

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "url_imagen", nullable = false, length = 500)
    private String urlImagen;

    @Lob
    @Column(name = "embedding_facial")
    private byte[] embeddingFacial;  // Vector de características

    @Enumerated(EnumType.STRING)
    @Column(name = "calidad_imagen", length = 20)
    private CalidadImagen calidadImagen;

    @Enumerated(EnumType.STRING)
    @Column(name = "angulo_rostro", length = 20)
    private AnguloRostro anguloRostro;

    @Enumerated(EnumType.STRING)
    @Column(name = "iluminacion", length = 20)
    private Iluminacion iluminacion;

    @Column(name = "fecha_captura")
    private LocalDateTime fechaCaptura;

    @Column(name = "fuente_imagen", length = 100)
    private String fuenteImagen;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    public enum CalidadImagen {
        EXCELENTE,
        BUENA,
        ACEPTABLE,
        BAJA,
        MUY_BAJA
    }

    public enum AnguloRostro {
        FRONTAL,
        TRES_CUARTOS,
        PERFIL,
        INCLINADO,
        VARIABLE
    }

    public enum Iluminacion {
        OPTIMA,
        BUENA,
        IRREGULAR,
        CONTRALUZ,
        BAJA
    }
}
