package com.inteltrack.objetivo.dto;

import com.inteltrack.objetivo.entity.AliasPersona;
import lombok.Builder;

/**
 * DTO para alias de persona.
 */
@Builder
public record AliasResponse(
        Long id,
        String alias,
        String contexto
) {
    public static AliasResponse fromEntity(AliasPersona alias) {
        return AliasResponse.builder()
                .id(alias.getId())
                .alias(alias.getAlias())
                .contexto(alias.getContexto())
                .build();
    }
}
