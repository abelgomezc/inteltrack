package com.inteltrack.grafo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa una relación entre dos personas.
 */
@Entity
@Table(name = "relaciones_personas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelacionPersona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_persona_a", nullable = false)
    private Long idPersonaA;

    @Column(name = "id_persona_b", nullable = false)
    private Long idPersonaB;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_relacion", nullable = false, length = 50)
    private TipoRelacion tipoRelacion;

    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_confianza", nullable = false, length = 10)
    @Builder.Default
    private NivelConfianza nivelConfianza = NivelConfianza.PROBABLE;

    @Column(name = "fuente", length = 100)
    private String fuente;

    @Column(name = "bidireccional", nullable = false)
    @Builder.Default
    private Boolean bidireccional = true;

    @Column(name = "fecha_creacion", nullable = false)
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public enum TipoRelacion {
        // Relaciones familiares específicas
        PADRE,
        MADRE,
        HIJO,
        HIJA,
        HERMANO,
        HERMANA,
        ESPOSO,
        ESPOSA,
        ABUELO,
        ABUELA,
        NIETO,
        NIETA,
        TIO,
        TIA,
        PRIMO,
        PRIMA,
        SUEGRO,
        SUEGRA,
        CUNADO,
        CUNADA,
        YERNO,
        NUERA,
        PADRASTRO,
        MADRASTRA,
        HIJASTRO,
        HIJASTRA,
        FAMILIAR_OTRO,
        FAMILIAR, // Legacy - usar tipo específico

        // Relaciones laborales
        JEFE,
        EMPLEADO,
        COMPAÑERO_TRABAJO,
        LABORAL, // Legacy - usar tipo específico
        SOCIO_NEGOCIO,
        CLIENTE,
        PROVEEDOR,

        // Relaciones sociales
        AMIGO,
        CONOCIDO,
        CONTACTO_CONOCIDO, // Legacy - usar CONOCIDO
        VECINO,
        COMPAÑERO_ESTUDIO,
        EX_PAREJA,
        PAREJA,
        ROMANTICA, // Legacy - usar PAREJA
        NOVIO,
        NOVIA,

        // Relaciones criminales
        COMPLICE,
        LIDER_BANDA,
        SUBORDINADO_BANDA,
        CONTACTO_ILEGAL,
        SICARIO,
        INTERMEDIARIO,
        TESTAFERRO,

        // Relaciones por coincidencias técnicas
        MISMA_IP,
        MISMO_TELEFONO,
        MISMO_DOMICILIO,
        MISMO_VEHICULO,
        MISMA_CUENTA_BANCARIA,
        MISMO_CORREO,

        // Relaciones financieras
        TRANSACCION_FINANCIERA,
        DEUDOR,
        ACREEDOR,
        BENEFICIARIO,

        // Otras
        COMUNICACION,
        TESTIGO,
        VICTIMA,
        OTRO
    }

    public enum NivelConfianza {
        CONFIRMADO,
        PROBABLE,
        SOSPECHOSO
    }
}
