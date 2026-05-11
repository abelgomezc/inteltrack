package com.inteltrack.riesgo.dto;

import com.inteltrack.riesgo.entity.PerfilRiesgo;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Builder
public record PerfilRiesgoResponse(
        Long id,
        Long idPersona,
        String nombrePersona,
        Double puntuacionRiesgo,
        String nivelRiesgo,
        String nivelRiesgoDescripcion,
        Double probabilidadReincidencia,
        List<FactorRiesgo> factoresRiesgo,
        List<FactorProtector> factoresProtectores,
        String tendencia,
        LocalDateTime ultimoCalculo,
        IndicadoresRiesgo indicadores
) {
    @Builder
    public record FactorRiesgo(
            String codigo,
            String nombre,
            String descripcion,
            Double peso,
            Double valor,
            String categoria
    ) {}

    @Builder
    public record FactorProtector(
            String codigo,
            String nombre,
            String descripcion,
            Double impacto
    ) {}

    @Builder
    public record IndicadoresRiesgo(
            Integer antecedentes,
            Integer asociacionesCriminales,
            Integer alertasActivas,
            Double frecuenciaDelitos,
            Integer diasDesdeUltimoIncidente,
            Double estabilidadResidencial,
            Double estabilidadLaboral
    ) {}

    public static PerfilRiesgoResponse fromEntity(PerfilRiesgo p, String nombrePersona) {
        return PerfilRiesgoResponse.builder()
                .id(p.getId())
                .idPersona(p.getIdPersona())
                .nombrePersona(nombrePersona)
                .puntuacionRiesgo(p.getPuntuacionRiesgo())
                .nivelRiesgo(p.getNivelRiesgo().name())
                .nivelRiesgoDescripcion(obtenerDescripcionNivel(p.getNivelRiesgo()))
                .probabilidadReincidencia(p.getProbabilidadReincidencia())
                .tendencia(p.getTendencia() != null ? p.getTendencia().name() : null)
                .ultimoCalculo(p.getUltimoCalculo())
                .build();
    }

    private static String obtenerDescripcionNivel(PerfilRiesgo.NivelRiesgo nivel) {
        return switch (nivel) {
            case MUY_BAJO -> "Riesgo mínimo, sin indicadores significativos";
            case BAJO -> "Riesgo bajo, monitoreo estándar recomendado";
            case MEDIO -> "Riesgo moderado, requiere seguimiento periódico";
            case ALTO -> "Riesgo alto, requiere atención prioritaria";
            case MUY_ALTO -> "Riesgo muy alto, intervención urgente recomendada";
            case CRITICO -> "Riesgo crítico, acción inmediata requerida";
        };
    }
}
