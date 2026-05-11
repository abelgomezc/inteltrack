-- =====================================================
-- V6: STORED PROCEDURES PL/pgSQL
-- Sistema IntelTrack - Plataforma OSINT
-- =====================================================

-- =====================================================
-- FUNCION: fn_buscar_persona
-- Busca personas por multiples criterios simultaneamente
-- =====================================================
CREATE OR REPLACE FUNCTION fn_buscar_persona(p_termino VARCHAR)
RETURNS TABLE(
    id BIGINT,
    nombres VARCHAR,
    apellidos VARCHAR,
    alias VARCHAR,
    cedula VARCHAR,
    nivel_riesgo VARCHAR,
    puntuacion_riesgo INTEGER,
    tiene_antecedentes BOOLEAN,
    es_buscado BOOLEAN,
    relevancia FLOAT
) AS $$
DECLARE
    v_termino_lower VARCHAR;
BEGIN
    v_termino_lower := LOWER(TRIM(p_termino));

    RETURN QUERY
    SELECT DISTINCT
        p.id,
        p.nombres,
        p.apellidos,
        p.alias,
        p.cedula,
        p.nivel_riesgo,
        p.puntuacion_riesgo,
        p.tiene_antecedentes,
        p.es_buscado,
        CASE
            -- Coincidencia exacta en cedula = maxima relevancia
            WHEN LOWER(p.cedula) = v_termino_lower THEN 1.0::FLOAT
            -- Coincidencia exacta en nombre completo
            WHEN LOWER(p.nombres || ' ' || p.apellidos) = v_termino_lower THEN 0.95::FLOAT
            -- Coincidencia parcial en cedula
            WHEN p.cedula ILIKE '%' || p_termino || '%' THEN 0.9::FLOAT
            -- Coincidencia en nombres
            WHEN LOWER(p.nombres) = v_termino_lower THEN 0.85::FLOAT
            WHEN LOWER(p.apellidos) = v_termino_lower THEN 0.85::FLOAT
            -- Coincidencia en alias exacto
            WHEN LOWER(p.alias) = v_termino_lower THEN 0.8::FLOAT
            -- Coincidencia parcial en alias
            WHEN p.alias ILIKE '%' || p_termino || '%' THEN 0.7::FLOAT
            -- Similitud por trigramas
            WHEN similarity(LOWER(p.nombres || ' ' || p.apellidos), v_termino_lower) > 0.3 THEN
                similarity(LOWER(p.nombres || ' ' || p.apellidos), v_termino_lower)::FLOAT
            -- Coincidencia parcial en correo
            WHEN p.correo ILIKE '%' || p_termino || '%' THEN 0.5::FLOAT
            -- Coincidencia parcial en telefono
            WHEN p.telefono ILIKE '%' || p_termino || '%' THEN 0.5::FLOAT
            ELSE 0.3::FLOAT
        END AS relevancia
    FROM personas p
    WHERE
        p.cedula ILIKE '%' || p_termino || '%'
        OR p.pasaporte ILIKE '%' || p_termino || '%'
        OR p.nombres ILIKE '%' || p_termino || '%'
        OR p.apellidos ILIKE '%' || p_termino || '%'
        OR p.alias ILIKE '%' || p_termino || '%'
        OR p.correo ILIKE '%' || p_termino || '%'
        OR p.telefono ILIKE '%' || p_termino || '%'
        OR (p.nombres || ' ' || p.apellidos) ILIKE '%' || p_termino || '%'
        OR similarity(LOWER(p.nombres || ' ' || p.apellidos), v_termino_lower) > 0.3
    ORDER BY relevancia DESC, p.puntuacion_riesgo DESC
    LIMIT 50;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION fn_buscar_persona IS 'Busca personas por cedula, nombre, alias, correo o telefono con relevancia';

-- =====================================================
-- FUNCION: fn_comparar_huella
-- Compara hash de huella dactilar contra la base de datos
-- =====================================================
CREATE OR REPLACE FUNCTION fn_comparar_huella(p_hash_minutiae VARCHAR)
RETURNS TABLE(
    id_huella BIGINT,
    codigo_huella VARCHAR,
    id_persona BIGINT,
    nombre_completo TEXT,
    porcentaje_coincidencia DECIMAL,
    nivel_coincidencia VARCHAR
) AS $$
DECLARE
    v_hash_length INTEGER;
BEGIN
    v_hash_length := LENGTH(p_hash_minutiae);

    RETURN QUERY
    SELECT
        h.id AS id_huella,
        h.codigo_huella,
        h.id_persona,
        CASE
            WHEN p.id IS NOT NULL THEN p.nombres || ' ' || p.apellidos
            ELSE 'Sin identificar'
        END AS nombre_completo,
        CASE
            -- Coincidencia exacta
            WHEN h.hash_minutiae = p_hash_minutiae THEN 100.00::DECIMAL
            -- Comparacion por similitud de caracteres (simulada)
            ELSE ROUND(
                (LENGTH(
                    (SELECT string_agg(c, '')
                     FROM unnest(string_to_array(h.hash_minutiae, NULL)) WITH ORDINALITY AS t(c, i)
                     WHERE substring(p_hash_minutiae from i::INT for 1) = c)
                )::DECIMAL / GREATEST(v_hash_length, LENGTH(h.hash_minutiae)) * 100)::DECIMAL, 2
            )
        END AS porcentaje_coincidencia,
        CASE
            WHEN h.hash_minutiae = p_hash_minutiae THEN 'EXACTA'
            WHEN LENGTH(
                (SELECT string_agg(c, '')
                 FROM unnest(string_to_array(h.hash_minutiae, NULL)) WITH ORDINALITY AS t(c, i)
                 WHERE substring(p_hash_minutiae from i::INT for 1) = c)
            )::DECIMAL / GREATEST(v_hash_length, LENGTH(h.hash_minutiae)) > 0.9 THEN 'ALTA'
            WHEN LENGTH(
                (SELECT string_agg(c, '')
                 FROM unnest(string_to_array(h.hash_minutiae, NULL)) WITH ORDINALITY AS t(c, i)
                 WHERE substring(p_hash_minutiae from i::INT for 1) = c)
            )::DECIMAL / GREATEST(v_hash_length, LENGTH(h.hash_minutiae)) > 0.8 THEN 'PROBABLE'
            ELSE 'BAJA'
        END AS nivel_coincidencia
    FROM huellas_dactilares h
    LEFT JOIN personas p ON h.id_persona = p.id
    WHERE
        h.hash_minutiae = p_hash_minutiae
        OR similarity(h.hash_minutiae, p_hash_minutiae) > 0.5
    ORDER BY porcentaje_coincidencia DESC
    LIMIT 20;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION fn_comparar_huella IS 'Compara hash de huella contra la BD y retorna coincidencias';

-- =====================================================
-- FUNCION: fn_comparar_adn
-- Compara perfil de ADN (loci STR) contra la base de datos
-- =====================================================
CREATE OR REPLACE FUNCTION fn_comparar_adn(
    p_d3s1358 VARCHAR DEFAULT NULL,
    p_vwa VARCHAR DEFAULT NULL,
    p_fga VARCHAR DEFAULT NULL,
    p_d8s1179 VARCHAR DEFAULT NULL,
    p_d21s11 VARCHAR DEFAULT NULL,
    p_d18s51 VARCHAR DEFAULT NULL,
    p_d5s818 VARCHAR DEFAULT NULL,
    p_d13s317 VARCHAR DEFAULT NULL,
    p_d7s820 VARCHAR DEFAULT NULL,
    p_amelogenina VARCHAR DEFAULT NULL
) RETURNS TABLE(
    id_adn BIGINT,
    codigo_adn VARCHAR,
    id_persona BIGINT,
    nombre_completo TEXT,
    loci_coincidentes INTEGER,
    total_loci INTEGER,
    porcentaje_coincidencia DECIMAL,
    nivel_coincidencia VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        a.id AS id_adn,
        a.codigo_adn,
        a.id_persona,
        CASE
            WHEN p.id IS NOT NULL THEN p.nombres || ' ' || p.apellidos
            ELSE 'Sin identificar'
        END AS nombre_completo,
        (
            CASE WHEN p_d3s1358 IS NOT NULL AND a.locus_d3s1358 = p_d3s1358 THEN 1 ELSE 0 END +
            CASE WHEN p_vwa IS NOT NULL AND a.locus_vwa = p_vwa THEN 1 ELSE 0 END +
            CASE WHEN p_fga IS NOT NULL AND a.locus_fga = p_fga THEN 1 ELSE 0 END +
            CASE WHEN p_d8s1179 IS NOT NULL AND a.locus_d8s1179 = p_d8s1179 THEN 1 ELSE 0 END +
            CASE WHEN p_d21s11 IS NOT NULL AND a.locus_d21s11 = p_d21s11 THEN 1 ELSE 0 END +
            CASE WHEN p_d18s51 IS NOT NULL AND a.locus_d18s51 = p_d18s51 THEN 1 ELSE 0 END +
            CASE WHEN p_d5s818 IS NOT NULL AND a.locus_d5s818 = p_d5s818 THEN 1 ELSE 0 END +
            CASE WHEN p_d13s317 IS NOT NULL AND a.locus_d13s317 = p_d13s317 THEN 1 ELSE 0 END +
            CASE WHEN p_d7s820 IS NOT NULL AND a.locus_d7s820 = p_d7s820 THEN 1 ELSE 0 END +
            CASE WHEN p_amelogenina IS NOT NULL AND a.locus_amelogenina = p_amelogenina THEN 1 ELSE 0 END
        )::INTEGER AS loci_coincidentes,
        (
            CASE WHEN p_d3s1358 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_vwa IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_fga IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_d8s1179 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_d21s11 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_d18s51 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_d5s818 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_d13s317 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_d7s820 IS NOT NULL THEN 1 ELSE 0 END +
            CASE WHEN p_amelogenina IS NOT NULL THEN 1 ELSE 0 END
        )::INTEGER AS total_loci,
        ROUND(
            (
                CASE WHEN p_d3s1358 IS NOT NULL AND a.locus_d3s1358 = p_d3s1358 THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL AND a.locus_vwa = p_vwa THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL AND a.locus_fga = p_fga THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL AND a.locus_d8s1179 = p_d8s1179 THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL AND a.locus_d21s11 = p_d21s11 THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL AND a.locus_d18s51 = p_d18s51 THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL AND a.locus_d5s818 = p_d5s818 THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL AND a.locus_d13s317 = p_d13s317 THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL AND a.locus_d7s820 = p_d7s820 THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL AND a.locus_amelogenina = p_amelogenina THEN 1 ELSE 0 END
            )::DECIMAL * 100 / NULLIF(
                CASE WHEN p_d3s1358 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL THEN 1 ELSE 0 END
            , 0), 2
        )::DECIMAL AS porcentaje_coincidencia,
        CASE
            WHEN (
                CASE WHEN p_d3s1358 IS NOT NULL AND a.locus_d3s1358 = p_d3s1358 THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL AND a.locus_vwa = p_vwa THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL AND a.locus_fga = p_fga THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL AND a.locus_d8s1179 = p_d8s1179 THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL AND a.locus_d21s11 = p_d21s11 THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL AND a.locus_d18s51 = p_d18s51 THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL AND a.locus_d5s818 = p_d5s818 THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL AND a.locus_d13s317 = p_d13s317 THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL AND a.locus_d7s820 = p_d7s820 THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL AND a.locus_amelogenina = p_amelogenina THEN 1 ELSE 0 END
            ) = (
                CASE WHEN p_d3s1358 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL THEN 1 ELSE 0 END
            ) THEN 'EXACTA'
            WHEN (
                CASE WHEN p_d3s1358 IS NOT NULL AND a.locus_d3s1358 = p_d3s1358 THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL AND a.locus_vwa = p_vwa THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL AND a.locus_fga = p_fga THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL AND a.locus_d8s1179 = p_d8s1179 THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL AND a.locus_d21s11 = p_d21s11 THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL AND a.locus_d18s51 = p_d18s51 THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL AND a.locus_d5s818 = p_d5s818 THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL AND a.locus_d13s317 = p_d13s317 THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL AND a.locus_d7s820 = p_d7s820 THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL AND a.locus_amelogenina = p_amelogenina THEN 1 ELSE 0 END
            )::DECIMAL / NULLIF(
                CASE WHEN p_d3s1358 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL THEN 1 ELSE 0 END
            , 0) >= 0.9 THEN 'ALTA'
            WHEN (
                CASE WHEN p_d3s1358 IS NOT NULL AND a.locus_d3s1358 = p_d3s1358 THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL AND a.locus_vwa = p_vwa THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL AND a.locus_fga = p_fga THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL AND a.locus_d8s1179 = p_d8s1179 THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL AND a.locus_d21s11 = p_d21s11 THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL AND a.locus_d18s51 = p_d18s51 THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL AND a.locus_d5s818 = p_d5s818 THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL AND a.locus_d13s317 = p_d13s317 THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL AND a.locus_d7s820 = p_d7s820 THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL AND a.locus_amelogenina = p_amelogenina THEN 1 ELSE 0 END
            )::DECIMAL / NULLIF(
                CASE WHEN p_d3s1358 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_vwa IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_fga IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d8s1179 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d21s11 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d18s51 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d5s818 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d13s317 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_d7s820 IS NOT NULL THEN 1 ELSE 0 END +
                CASE WHEN p_amelogenina IS NOT NULL THEN 1 ELSE 0 END
            , 0) >= 0.7 THEN 'PROBABLE'
            ELSE 'BAJA'
        END AS nivel_coincidencia
    FROM perfiles_adn a
    LEFT JOIN personas p ON a.id_persona = p.id
    WHERE
        (p_d3s1358 IS NOT NULL AND a.locus_d3s1358 = p_d3s1358) OR
        (p_vwa IS NOT NULL AND a.locus_vwa = p_vwa) OR
        (p_fga IS NOT NULL AND a.locus_fga = p_fga) OR
        (p_d8s1179 IS NOT NULL AND a.locus_d8s1179 = p_d8s1179) OR
        (p_d21s11 IS NOT NULL AND a.locus_d21s11 = p_d21s11) OR
        (p_d18s51 IS NOT NULL AND a.locus_d18s51 = p_d18s51) OR
        (p_d5s818 IS NOT NULL AND a.locus_d5s818 = p_d5s818) OR
        (p_d13s317 IS NOT NULL AND a.locus_d13s317 = p_d13s317) OR
        (p_d7s820 IS NOT NULL AND a.locus_d7s820 = p_d7s820) OR
        (p_amelogenina IS NOT NULL AND a.locus_amelogenina = p_amelogenina)
    ORDER BY porcentaje_coincidencia DESC
    LIMIT 20;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION fn_comparar_adn IS 'Compara perfil ADN (loci STR) contra la BD';

-- =====================================================
-- FUNCION: fn_red_relaciones
-- Obtiene red de relaciones para grafo Cytoscape
-- =====================================================
CREATE OR REPLACE FUNCTION fn_red_relaciones(p_id_persona BIGINT, p_grados INTEGER DEFAULT 2)
RETURNS TABLE(
    tipo VARCHAR,
    id_origen BIGINT,
    id_destino BIGINT,
    etiqueta VARCHAR,
    tipo_relacion VARCHAR,
    nivel_riesgo VARCHAR,
    tipo_entidad VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    WITH RECURSIVE red AS (
        -- Nivel 0: persona inicial
        SELECT
            p.id AS id_persona,
            0 AS nivel,
            ARRAY[p.id] AS visitados
        FROM personas p
        WHERE p.id = p_id_persona

        UNION ALL

        -- Niveles siguientes
        SELECT
            CASE
                WHEN r.id_persona_a = red.id_persona THEN r.id_persona_b
                ELSE r.id_persona_a
            END AS id_persona,
            red.nivel + 1 AS nivel,
            red.visitados || CASE
                WHEN r.id_persona_a = red.id_persona THEN r.id_persona_b
                ELSE r.id_persona_a
            END AS visitados
        FROM red
        JOIN relaciones_personas r ON
            (r.id_persona_a = red.id_persona OR r.id_persona_b = red.id_persona)
        WHERE
            red.nivel < p_grados
            AND NOT (
                CASE
                    WHEN r.id_persona_a = red.id_persona THEN r.id_persona_b
                    ELSE r.id_persona_a
                END = ANY(red.visitados)
            )
    )
    -- Nodos (personas)
    SELECT
        'nodo'::VARCHAR AS tipo,
        p.id AS id_origen,
        NULL::BIGINT AS id_destino,
        (p.nombres || ' ' || p.apellidos)::VARCHAR AS etiqueta,
        NULL::VARCHAR AS tipo_relacion,
        p.nivel_riesgo::VARCHAR AS nivel_riesgo,
        'PERSONA'::VARCHAR AS tipo_entidad
    FROM (SELECT DISTINCT id_persona FROM red) ids
    JOIN personas p ON p.id = ids.id_persona

    UNION ALL

    -- Aristas (relaciones)
    SELECT
        'arista'::VARCHAR AS tipo,
        r.id_persona_a AS id_origen,
        r.id_persona_b AS id_destino,
        r.descripcion::VARCHAR AS etiqueta,
        r.tipo_relacion::VARCHAR AS tipo_relacion,
        r.nivel_confianza::VARCHAR AS nivel_riesgo,
        NULL::VARCHAR AS tipo_entidad
    FROM relaciones_personas r
    WHERE
        r.id_persona_a IN (SELECT DISTINCT id_persona FROM red)
        AND r.id_persona_b IN (SELECT DISTINCT id_persona FROM red)

    UNION ALL

    -- Nodos de empresas relacionadas
    SELECT
        'nodo'::VARCHAR AS tipo,
        e.id AS id_origen,
        NULL::BIGINT AS id_destino,
        e.razon_social::VARCHAR AS etiqueta,
        NULL::VARCHAR AS tipo_relacion,
        e.nivel_riesgo::VARCHAR AS nivel_riesgo,
        'EMPRESA'::VARCHAR AS tipo_entidad
    FROM empresas e
    JOIN relaciones_persona_empresa rpe ON rpe.id_empresa = e.id
    WHERE rpe.id_persona IN (SELECT DISTINCT id_persona FROM red)

    UNION ALL

    -- Aristas persona-empresa
    SELECT
        'arista'::VARCHAR AS tipo,
        rpe.id_persona AS id_origen,
        rpe.id_empresa AS id_destino,
        COALESCE(rpe.cargo, 'Vinculado')::VARCHAR AS etiqueta,
        'EMPRESA'::VARCHAR AS tipo_relacion,
        NULL::VARCHAR AS nivel_riesgo,
        NULL::VARCHAR AS tipo_entidad
    FROM relaciones_persona_empresa rpe
    WHERE rpe.id_persona IN (SELECT DISTINCT id_persona FROM red);
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION fn_red_relaciones IS 'Obtiene red de relaciones hasta N grados para visualizar en grafo';

-- =====================================================
-- PROCEDIMIENTO: sp_recalcular_riesgo
-- Calcula y actualiza puntuacion de riesgo de una persona
-- =====================================================
CREATE OR REPLACE PROCEDURE sp_recalcular_riesgo(p_id_persona BIGINT)
LANGUAGE plpgsql AS $$
DECLARE
    v_puntuacion INTEGER := 0;
    v_casos_sospechoso INTEGER;
    v_casos_imputado INTEGER;
    v_casos_condenado INTEGER;
    v_conexiones_alto_riesgo INTEGER;
    v_tiene_antecedentes BOOLEAN;
    v_empresas_fachada INTEGER;
    v_nivel_riesgo VARCHAR(10);
BEGIN
    -- Casos como sospechoso (+15 cada uno, max 30)
    SELECT COUNT(*) INTO v_casos_sospechoso
    FROM personas_casos
    WHERE id_persona = p_id_persona AND rol = 'SOSPECHOSO';
    v_puntuacion := v_puntuacion + LEAST(v_casos_sospechoso * 15, 30);

    -- Casos como imputado (+20 cada uno, max 40)
    SELECT COUNT(*) INTO v_casos_imputado
    FROM personas_casos
    WHERE id_persona = p_id_persona AND rol = 'IMPUTADO';
    v_puntuacion := v_puntuacion + LEAST(v_casos_imputado * 20, 40);

    -- Casos con condena (+25 cada uno)
    SELECT COUNT(*) INTO v_casos_condenado
    FROM personas_casos
    WHERE id_persona = p_id_persona AND rol = 'CONDENADO';
    v_puntuacion := v_puntuacion + LEAST(v_casos_condenado * 25, 50);

    -- Conexiones con personas de alto riesgo (+5 cada una, max 20)
    SELECT COUNT(*) INTO v_conexiones_alto_riesgo
    FROM relaciones_personas r
    JOIN personas p ON (
        (r.id_persona_a = p_id_persona AND r.id_persona_b = p.id) OR
        (r.id_persona_b = p_id_persona AND r.id_persona_a = p.id)
    )
    WHERE p.nivel_riesgo IN ('ALTO', 'CRITICO');
    v_puntuacion := v_puntuacion + LEAST(v_conexiones_alto_riesgo * 5, 20);

    -- Empresas fachada asociadas (+15 cada una, max 30)
    SELECT COUNT(*) INTO v_empresas_fachada
    FROM relaciones_persona_empresa rpe
    JOIN empresas e ON rpe.id_empresa = e.id
    WHERE rpe.id_persona = p_id_persona AND e.es_empresa_fachada = TRUE;
    v_puntuacion := v_puntuacion + LEAST(v_empresas_fachada * 15, 30);

    -- Antecedentes previos
    SELECT tiene_antecedentes INTO v_tiene_antecedentes
    FROM personas WHERE id = p_id_persona;
    IF v_tiene_antecedentes THEN
        v_puntuacion := v_puntuacion + 10;
    END IF;

    -- Limitar a 100
    v_puntuacion := LEAST(v_puntuacion, 100);

    -- Determinar nivel de riesgo
    v_nivel_riesgo := CASE
        WHEN v_puntuacion >= 76 THEN 'CRITICO'
        WHEN v_puntuacion >= 51 THEN 'ALTO'
        WHEN v_puntuacion >= 26 THEN 'MEDIO'
        ELSE 'BAJO'
    END;

    -- Actualizar persona
    UPDATE personas
    SET puntuacion_riesgo = v_puntuacion,
        nivel_riesgo = v_nivel_riesgo,
        fecha_actualizacion = NOW()
    WHERE id = p_id_persona;
END;
$$;

COMMENT ON PROCEDURE sp_recalcular_riesgo IS 'Recalcula puntuacion y nivel de riesgo de una persona';

-- =====================================================
-- FUNCION: fn_estadisticas_dashboard
-- Genera estadisticas para el dashboard
-- =====================================================
CREATE OR REPLACE FUNCTION fn_estadisticas_dashboard()
RETURNS TABLE(
    total_personas BIGINT,
    personas_alto_riesgo BIGINT,
    personas_buscadas BIGINT,
    total_empresas BIGINT,
    empresas_fachada BIGINT,
    total_casos BIGINT,
    casos_activos BIGINT,
    total_investigaciones BIGINT,
    investigaciones_abiertas BIGINT,
    total_huellas BIGINT,
    huellas_sin_identificar BIGINT,
    total_adn BIGINT,
    adn_sin_identificar BIGINT,
    busquedas_hoy BIGINT,
    busquedas_semana BIGINT
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        (SELECT COUNT(*) FROM personas)::BIGINT AS total_personas,
        (SELECT COUNT(*) FROM personas WHERE nivel_riesgo IN ('ALTO', 'CRITICO'))::BIGINT AS personas_alto_riesgo,
        (SELECT COUNT(*) FROM personas WHERE es_buscado = TRUE)::BIGINT AS personas_buscadas,
        (SELECT COUNT(*) FROM empresas)::BIGINT AS total_empresas,
        (SELECT COUNT(*) FROM empresas WHERE es_empresa_fachada = TRUE)::BIGINT AS empresas_fachada,
        (SELECT COUNT(*) FROM casos_criminales)::BIGINT AS total_casos,
        (SELECT COUNT(*) FROM casos_criminales WHERE estado IN ('ABIERTO', 'EN_INVESTIGACION'))::BIGINT AS casos_activos,
        (SELECT COUNT(*) FROM investigaciones)::BIGINT AS total_investigaciones,
        (SELECT COUNT(*) FROM investigaciones WHERE estado IN ('ABIERTA', 'EN_ANALISIS'))::BIGINT AS investigaciones_abiertas,
        (SELECT COUNT(*) FROM huellas_dactilares)::BIGINT AS total_huellas,
        (SELECT COUNT(*) FROM huellas_dactilares WHERE id_persona IS NULL)::BIGINT AS huellas_sin_identificar,
        (SELECT COUNT(*) FROM perfiles_adn)::BIGINT AS total_adn,
        (SELECT COUNT(*) FROM perfiles_adn WHERE id_persona IS NULL)::BIGINT AS adn_sin_identificar,
        (SELECT COUNT(*) FROM historial_busquedas WHERE fecha_creacion::date = CURRENT_DATE)::BIGINT AS busquedas_hoy,
        (SELECT COUNT(*) FROM historial_busquedas WHERE fecha_creacion >= CURRENT_DATE - INTERVAL '7 days')::BIGINT AS busquedas_semana;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION fn_estadisticas_dashboard IS 'Estadisticas generales para el dashboard';

-- =====================================================
-- TRIGGERS: fecha_actualizacion automatica
-- =====================================================
CREATE OR REPLACE FUNCTION trg_actualizar_fecha()
RETURNS TRIGGER AS $$
BEGIN
    NEW.fecha_actualizacion = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_usuarios_fecha BEFORE UPDATE ON usuarios FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_personas_fecha BEFORE UPDATE ON personas FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_empresas_fecha BEFORE UPDATE ON empresas FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_vehiculos_fecha BEFORE UPDATE ON vehiculos FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_propiedades_fecha BEFORE UPDATE ON propiedades FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_casos_fecha BEFORE UPDATE ON casos_criminales FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_investigaciones_fecha BEFORE UPDATE ON investigaciones FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_huellas_fecha BEFORE UPDATE ON huellas_dactilares FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_adn_fecha BEFORE UPDATE ON perfiles_adn FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_importaciones_fecha BEFORE UPDATE ON importaciones FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
CREATE TRIGGER trg_cache_fecha BEFORE UPDATE ON cache_busquedas FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
