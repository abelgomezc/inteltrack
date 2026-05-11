package com.inteltrack.biometria.dto;

import lombok.Builder;

/**
 * DTO para solicitud de comparación de ADN por loci STR.
 */
@Builder
public record ComparacionAdnRequest(
        String d3s1358,
        String vwa,
        String fga,
        String d8s1179,
        String d21s11,
        String d18s51,
        String d5s818,
        String d13s317,
        String d7s820,
        String amelogenina
) {}
