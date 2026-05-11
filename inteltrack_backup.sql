--
-- PostgreSQL database dump
--

\restrict sgFhameFYki5Jde1LISd9ymP6kxfZt0gMEwSYY64lUTK6HlHppuO2V7n1T9l644

-- Dumped from database version 14.22 (Ubuntu 14.22-0ubuntu0.22.04.1)
-- Dumped by pg_dump version 14.22 (Ubuntu 14.22-0ubuntu0.22.04.1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: pg_trgm; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA public;


--
-- Name: EXTENSION pg_trgm; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pg_trgm IS 'text similarity measurement and index searching based on trigrams';


--
-- Name: pgcrypto; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;


--
-- Name: EXTENSION pgcrypto; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pgcrypto IS 'cryptographic functions';


--
-- Name: vector; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS vector WITH SCHEMA public;


--
-- Name: EXTENSION vector; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION vector IS 'vector data type and ivfflat and hnsw access methods';


--
-- Name: fn_buscar_persona(character varying); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_buscar_persona(p_termino character varying) RETURNS TABLE(id bigint, nombres character varying, apellidos character varying, alias character varying, cedula character varying, nivel_riesgo character varying, puntuacion_riesgo integer, tiene_antecedentes boolean, es_buscado boolean, relevancia double precision)
    LANGUAGE plpgsql
    AS $$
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
$$;


--
-- Name: FUNCTION fn_buscar_persona(p_termino character varying); Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON FUNCTION public.fn_buscar_persona(p_termino character varying) IS 'Busca personas por cedula, nombre, alias, correo o telefono con relevancia';


--
-- Name: fn_comparar_adn(character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_comparar_adn(p_d3s1358 character varying DEFAULT NULL::character varying, p_vwa character varying DEFAULT NULL::character varying, p_fga character varying DEFAULT NULL::character varying, p_d8s1179 character varying DEFAULT NULL::character varying, p_d21s11 character varying DEFAULT NULL::character varying, p_d18s51 character varying DEFAULT NULL::character varying, p_d5s818 character varying DEFAULT NULL::character varying, p_d13s317 character varying DEFAULT NULL::character varying, p_d7s820 character varying DEFAULT NULL::character varying, p_amelogenina character varying DEFAULT NULL::character varying) RETURNS TABLE(id_adn bigint, codigo_adn character varying, id_persona bigint, nombre_completo text, loci_coincidentes integer, total_loci integer, porcentaje_coincidencia numeric, nivel_coincidencia character varying)
    LANGUAGE plpgsql
    AS $$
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
$$;


--
-- Name: FUNCTION fn_comparar_adn(p_d3s1358 character varying, p_vwa character varying, p_fga character varying, p_d8s1179 character varying, p_d21s11 character varying, p_d18s51 character varying, p_d5s818 character varying, p_d13s317 character varying, p_d7s820 character varying, p_amelogenina character varying); Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON FUNCTION public.fn_comparar_adn(p_d3s1358 character varying, p_vwa character varying, p_fga character varying, p_d8s1179 character varying, p_d21s11 character varying, p_d18s51 character varying, p_d5s818 character varying, p_d13s317 character varying, p_d7s820 character varying, p_amelogenina character varying) IS 'Compara perfil ADN (loci STR) contra la BD';


--
-- Name: fn_comparar_huella(character varying); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_comparar_huella(p_hash_minutiae character varying) RETURNS TABLE(id_huella bigint, codigo_huella character varying, id_persona bigint, nombre_completo text, porcentaje_coincidencia numeric, nivel_coincidencia character varying)
    LANGUAGE plpgsql
    AS $$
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
$$;


--
-- Name: FUNCTION fn_comparar_huella(p_hash_minutiae character varying); Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON FUNCTION public.fn_comparar_huella(p_hash_minutiae character varying) IS 'Compara hash de huella contra la BD y retorna coincidencias';


--
-- Name: fn_estadisticas_dashboard(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_estadisticas_dashboard() RETURNS TABLE(total_personas bigint, personas_alto_riesgo bigint, personas_buscadas bigint, total_empresas bigint, empresas_fachada bigint, total_casos bigint, casos_activos bigint, total_investigaciones bigint, investigaciones_abiertas bigint, total_huellas bigint, huellas_sin_identificar bigint, total_adn bigint, adn_sin_identificar bigint, busquedas_hoy bigint, busquedas_semana bigint)
    LANGUAGE plpgsql
    AS $$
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
$$;


--
-- Name: FUNCTION fn_estadisticas_dashboard(); Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON FUNCTION public.fn_estadisticas_dashboard() IS 'Estadisticas generales para el dashboard';


--
-- Name: fn_red_relaciones(bigint, integer); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_red_relaciones(p_id_persona bigint, p_grados integer DEFAULT 2) RETURNS TABLE(tipo character varying, id_origen bigint, id_destino bigint, etiqueta character varying, tipo_relacion character varying, nivel_riesgo character varying, tipo_entidad character varying)
    LANGUAGE plpgsql
    AS $$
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
$$;


--
-- Name: FUNCTION fn_red_relaciones(p_id_persona bigint, p_grados integer); Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON FUNCTION public.fn_red_relaciones(p_id_persona bigint, p_grados integer) IS 'Obtiene red de relaciones hasta N grados para visualizar en grafo';


--
-- Name: sp_recalcular_riesgo(bigint); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.sp_recalcular_riesgo(IN p_id_persona bigint)
    LANGUAGE plpgsql
    AS $$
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


--
-- Name: PROCEDURE sp_recalcular_riesgo(IN p_id_persona bigint); Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON PROCEDURE public.sp_recalcular_riesgo(IN p_id_persona bigint) IS 'Recalcula puntuacion y nivel de riesgo de una persona';


--
-- Name: trg_actualizar_fecha(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.trg_actualizar_fecha() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    NEW.fecha_actualizacion = NOW();
    RETURN NEW;
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: alertas_riesgo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alertas_riesgo (
    id bigint NOT NULL,
    id_persona bigint,
    id_caso bigint,
    tipo_alerta character varying(50) NOT NULL,
    severidad character varying(20) NOT NULL,
    titulo character varying(300) NOT NULL,
    descripcion text,
    recomendacion text,
    activa boolean DEFAULT true,
    fecha_generacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_atendida timestamp without time zone,
    atendida_por character varying(100),
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100)
);


--
-- Name: TABLE alertas_riesgo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alertas_riesgo IS 'Alertas generadas por el sistema de predicción de riesgo';


--
-- Name: alertas_riesgo_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.alertas_riesgo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: alertas_riesgo_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.alertas_riesgo_id_seq OWNED BY public.alertas_riesgo.id;


--
-- Name: alias_personas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alias_personas (
    id bigint NOT NULL,
    id_persona bigint NOT NULL,
    alias character varying(100) NOT NULL,
    contexto character varying(100),
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE alias_personas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alias_personas IS 'Alias o apodos adicionales de personas';


--
-- Name: COLUMN alias_personas.contexto; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alias_personas.contexto IS 'Contexto del alias: apodo callejero, nombre falso, etc.';


--
-- Name: alias_personas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.alias_personas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: alias_personas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.alias_personas_id_seq OWNED BY public.alias_personas.id;


--
-- Name: auditoria_accesos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.auditoria_accesos (
    id bigint NOT NULL,
    id_usuario bigint,
    accion character varying(100) NOT NULL,
    descripcion text,
    ip_origen character varying(50),
    user_agent character varying(500),
    exitoso boolean DEFAULT true NOT NULL,
    datos_adicionales jsonb,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE auditoria_accesos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.auditoria_accesos IS 'Auditoria de accesos y acciones del sistema';


--
-- Name: auditoria_accesos_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.auditoria_accesos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: auditoria_accesos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.auditoria_accesos_id_seq OWNED BY public.auditoria_accesos.id;


--
-- Name: busquedas_faciales; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.busquedas_faciales (
    id bigint NOT NULL,
    url_imagen_consulta character varying(500) NOT NULL,
    total_comparaciones integer,
    coincidencias_encontradas integer,
    mejor_coincidencia_id bigint,
    mejor_similitud double precision,
    tiempo_total_ms integer,
    fecha_busqueda timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    realizado_por character varying(100)
);


--
-- Name: TABLE busquedas_faciales; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.busquedas_faciales IS 'Registro de búsquedas faciales en la base de datos';


--
-- Name: busquedas_faciales_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.busquedas_faciales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: busquedas_faciales_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.busquedas_faciales_id_seq OWNED BY public.busquedas_faciales.id;


--
-- Name: cache_busquedas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.cache_busquedas (
    id bigint NOT NULL,
    clave_cache character varying(255) NOT NULL,
    tipo_busqueda character varying(30) NOT NULL,
    termino_normalizado character varying(500) NOT NULL,
    resultado_json jsonb NOT NULL,
    hits integer DEFAULT 1 NOT NULL,
    fecha_expiracion timestamp without time zone NOT NULL,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE cache_busquedas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.cache_busquedas IS 'Cache de resultados de busquedas para optimizar rendimiento';


--
-- Name: cache_busquedas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.cache_busquedas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: cache_busquedas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.cache_busquedas_id_seq OWNED BY public.cache_busquedas.id;


--
-- Name: caso_etiquetas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.caso_etiquetas (
    caso_id bigint NOT NULL,
    etiqueta character varying(255)
);


--
-- Name: casos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.casos (
    id bigint NOT NULL,
    creado_por character varying(50),
    descripcion text,
    es_confidencial boolean,
    estado character varying(255) NOT NULL,
    fecha_actualizacion timestamp(6) without time zone,
    fecha_cierre timestamp(6) without time zone,
    fecha_creacion timestamp(6) without time zone,
    fecha_inicio timestamp(6) without time zone,
    investigador_principal character varying(100),
    nivel_acceso integer,
    notas_internas text,
    numero_caso character varying(50) NOT NULL,
    prioridad character varying(255) NOT NULL,
    tipo_delito character varying(255),
    titulo character varying(200) NOT NULL,
    ubicacion character varying(200),
    unidad_asignada character varying(100),
    CONSTRAINT casos_estado_check CHECK (((estado)::text = ANY ((ARRAY['ABIERTO'::character varying, 'EN_INVESTIGACION'::character varying, 'PENDIENTE'::character varying, 'RESUELTO'::character varying, 'CERRADO'::character varying, 'ARCHIVADO'::character varying])::text[]))),
    CONSTRAINT casos_prioridad_check CHECK (((prioridad)::text = ANY ((ARRAY['BAJA'::character varying, 'MEDIA'::character varying, 'ALTA'::character varying, 'URGENTE'::character varying, 'CRITICA'::character varying])::text[]))),
    CONSTRAINT casos_tipo_delito_check CHECK (((tipo_delito)::text = ANY ((ARRAY['HOMICIDIO'::character varying, 'ROBO'::character varying, 'FRAUDE'::character varying, 'NARCOTRAFICO'::character varying, 'LAVADO_DINERO'::character varying, 'SECUESTRO'::character varying, 'EXTORSION'::character varying, 'CORRUPCION'::character varying, 'CIBERDELITO'::character varying, 'TRAFICO_PERSONAS'::character varying, 'TERRORISMO'::character varying, 'CRIMEN_ORGANIZADO'::character varying, 'DELITO_SEXUAL'::character varying, 'OTRO'::character varying])::text[])))
);


--
-- Name: casos_criminales; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.casos_criminales (
    id bigint NOT NULL,
    numero_caso character varying(30) NOT NULL,
    titulo character varying(200) NOT NULL,
    descripcion text,
    tipo_delito character varying(100) NOT NULL,
    categoria character varying(50) NOT NULL,
    estado character varying(20) DEFAULT 'ABIERTO'::character varying NOT NULL,
    nivel_prioridad character varying(10) DEFAULT 'NORMAL'::character varying NOT NULL,
    fecha_inicio date,
    fecha_cierre date,
    ciudad character varying(100),
    pais character varying(100) DEFAULT 'Ecuador'::character varying,
    fiscal_asignado character varying(150),
    notas text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT casos_criminales_categoria_check CHECK (((categoria)::text = ANY ((ARRAY['NARCOTRAFICO'::character varying, 'LAVADO_ACTIVOS'::character varying, 'ROBO'::character varying, 'FRAUDE'::character varying, 'TRATA_PERSONAS'::character varying, 'HOMICIDIO'::character varying, 'EXTORSION'::character varying, 'SECUESTRO'::character varying, 'CORRUPCION'::character varying, 'CIBERDELITO'::character varying, 'OTRO'::character varying])::text[]))),
    CONSTRAINT casos_criminales_estado_check CHECK (((estado)::text = ANY ((ARRAY['ABIERTO'::character varying, 'EN_INVESTIGACION'::character varying, 'CERRADO'::character varying, 'ARCHIVADO'::character varying])::text[]))),
    CONSTRAINT casos_criminales_nivel_prioridad_check CHECK (((nivel_prioridad)::text = ANY ((ARRAY['BAJA'::character varying, 'NORMAL'::character varying, 'ALTA'::character varying, 'CRITICA'::character varying])::text[])))
);


--
-- Name: TABLE casos_criminales; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.casos_criminales IS 'Casos criminales - Datos ficticios para demostracion';


--
-- Name: COLUMN casos_criminales.numero_caso; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.casos_criminales.numero_caso IS 'Formato CASO-YYYY-NNN';


--
-- Name: casos_criminales_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.casos_criminales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: casos_criminales_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.casos_criminales_id_seq OWNED BY public.casos_criminales.id;


--
-- Name: casos_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.casos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: casos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.casos_id_seq OWNED BY public.casos.id;


--
-- Name: comparaciones_biometricas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.comparaciones_biometricas (
    id bigint NOT NULL,
    tipo_biometria character varying(20) NOT NULL,
    id_muestra_1 bigint NOT NULL,
    id_muestra_2 bigint NOT NULL,
    porcentaje_coincidencia numeric(5,2) NOT NULL,
    es_coincidencia boolean DEFAULT false NOT NULL,
    umbral_utilizado numeric(5,2),
    algoritmo character varying(100),
    fecha_comparacion timestamp without time zone DEFAULT now() NOT NULL,
    realizado_por character varying(100),
    tiempo_proceso_ms integer,
    notas text,
    validado boolean DEFAULT false NOT NULL,
    validado_por character varying(100),
    fecha_validacion timestamp without time zone,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT comparaciones_biometricas_tipo_biometria_check CHECK (((tipo_biometria)::text = ANY ((ARRAY['HUELLA'::character varying, 'ADN'::character varying, 'FACIAL'::character varying, 'IRIS'::character varying])::text[])))
);


--
-- Name: TABLE comparaciones_biometricas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.comparaciones_biometricas IS 'Registro de comparaciones biometricas entre muestras';


--
-- Name: comparaciones_biometricas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.comparaciones_biometricas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: comparaciones_biometricas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.comparaciones_biometricas_id_seq OWNED BY public.comparaciones_biometricas.id;


--
-- Name: comparaciones_faciales; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.comparaciones_faciales (
    id bigint NOT NULL,
    id_perfil_referencia bigint,
    id_perfil_comparado bigint,
    url_imagen_consulta character varying(500),
    porcentaje_similitud double precision NOT NULL,
    es_coincidencia boolean NOT NULL,
    umbral_utilizado double precision,
    tiempo_procesamiento_ms integer,
    algoritmo_utilizado character varying(50),
    metadata_resultado text,
    fecha_comparacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    realizado_por character varying(100)
);


--
-- Name: TABLE comparaciones_faciales; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.comparaciones_faciales IS 'Historial de comparaciones faciales realizadas';


--
-- Name: comparaciones_faciales_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.comparaciones_faciales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: comparaciones_faciales_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.comparaciones_faciales_id_seq OWNED BY public.comparaciones_faciales.id;


--
-- Name: empresas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.empresas (
    id bigint NOT NULL,
    razon_social character varying(200) NOT NULL,
    nombre_comercial character varying(200),
    ruc character varying(20),
    tipo character varying(50),
    actividad character varying(200),
    direccion text,
    ciudad character varying(100),
    pais character varying(100) DEFAULT 'Ecuador'::character varying,
    telefono character varying(20),
    correo character varying(255),
    sitio_web character varying(255),
    nivel_riesgo character varying(10) DEFAULT 'BAJO'::character varying NOT NULL,
    es_empresa_fachada boolean DEFAULT false NOT NULL,
    notas text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT empresas_nivel_riesgo_check CHECK (((nivel_riesgo)::text = ANY ((ARRAY['BAJO'::character varying, 'MEDIO'::character varying, 'ALTO'::character varying, 'CRITICO'::character varying])::text[])))
);


--
-- Name: TABLE empresas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.empresas IS 'Empresas investigadas - Datos ficticios para demostracion';


--
-- Name: COLUMN empresas.tipo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.empresas.tipo IS 'Tipo societario: SRL, SA, Unipersonal, etc.';


--
-- Name: COLUMN empresas.es_empresa_fachada; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.empresas.es_empresa_fachada IS 'Indica si es sospechosa de ser empresa fachada';


--
-- Name: empresas_casos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.empresas_casos (
    id bigint NOT NULL,
    id_caso bigint NOT NULL,
    id_empresa bigint NOT NULL,
    rol character varying(100),
    descripcion character varying(500),
    fecha_vinculacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE empresas_casos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.empresas_casos IS 'Relacion entre empresas y casos criminales';


--
-- Name: empresas_casos_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.empresas_casos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: empresas_casos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.empresas_casos_id_seq OWNED BY public.empresas_casos.id;


--
-- Name: empresas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.empresas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: empresas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.empresas_id_seq OWNED BY public.empresas.id;


--
-- Name: eventos_timeline; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.eventos_timeline (
    id bigint NOT NULL,
    tipo_evento character varying(30) NOT NULL,
    titulo character varying(300) NOT NULL,
    descripcion text,
    fecha_evento timestamp without time zone NOT NULL,
    fecha_fin_evento timestamp without time zone,
    id_caso bigint,
    id_persona bigint,
    id_empresa bigint,
    id_vehiculo bigint,
    importancia character varying(20) DEFAULT 'MEDIA'::character varying,
    ubicacion character varying(500),
    latitud double precision,
    longitud double precision,
    fuente_informacion character varying(200),
    evidencia_url character varying(500),
    verificado boolean DEFAULT false,
    verificado_por character varying(100),
    etiquetas character varying(500),
    icono character varying(50),
    color character varying(20),
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100)
);


--
-- Name: TABLE eventos_timeline; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.eventos_timeline IS 'Línea de tiempo de eventos relacionados con casos e investigaciones';


--
-- Name: eventos_timeline_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.eventos_timeline_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: eventos_timeline_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.eventos_timeline_id_seq OWNED BY public.eventos_timeline.id;


--
-- Name: evidencias; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.evidencias (
    id bigint NOT NULL,
    id_caso bigint NOT NULL,
    tipo character varying(50) NOT NULL,
    descripcion text NOT NULL,
    referencia character varying(200),
    ubicacion character varying(200),
    fecha_recoleccion date,
    recolectado_por character varying(150),
    cadena_custodia text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT evidencias_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['DOCUMENTO'::character varying, 'HUELLA'::character varying, 'ADN'::character varying, 'FOTO'::character varying, 'VIDEO'::character varying, 'AUDIO'::character varying, 'DIGITAL'::character varying, 'OTRO'::character varying])::text[])))
);


--
-- Name: TABLE evidencias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.evidencias IS 'Evidencias de casos criminales - Datos ficticios';


--
-- Name: COLUMN evidencias.referencia; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.evidencias.referencia IS 'Codigo de huella/ADN o descripcion del elemento';


--
-- Name: evidencias_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.evidencias_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: evidencias_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.evidencias_id_seq OWNED BY public.evidencias.id;


--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


--
-- Name: historial_busquedas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.historial_busquedas (
    id bigint NOT NULL,
    id_usuario bigint NOT NULL,
    tipo_busqueda character varying(30) NOT NULL,
    termino_busqueda character varying(500) NOT NULL,
    fuentes_consultadas integer DEFAULT 0,
    resultados_encontrados integer DEFAULT 0,
    duracion_ms bigint,
    incluyo_fuentes_externas boolean DEFAULT false NOT NULL,
    ip_origen character varying(50),
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp(6) without time zone NOT NULL,
    fecha_fin timestamp(6) without time zone,
    fecha_inicio timestamp(6) without time zone NOT NULL,
    fuentes_con_error integer,
    id_busqueda character varying(50) NOT NULL,
    id_investigacion bigint,
    notas text,
    resultados_json text,
    termino character varying(500) NOT NULL,
    total_resultados integer NOT NULL,
    usuario character varying(100) NOT NULL,
    CONSTRAINT historial_busquedas_tipo_busqueda_check CHECK (((tipo_busqueda)::text = ANY ((ARRAY['PERSONA'::character varying, 'EMPRESA'::character varying, 'HUELLA'::character varying, 'ADN'::character varying, 'EMAIL'::character varying, 'TELEFONO'::character varying, 'DOMINIO'::character varying, 'IP'::character varying, 'VEHICULO'::character varying, 'DIRECCION'::character varying, 'REDES_SOCIALES'::character varying, 'GENERAL'::character varying])::text[])))
);


--
-- Name: TABLE historial_busquedas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.historial_busquedas IS 'Historial de busquedas OSINT realizadas';


--
-- Name: historial_busquedas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.historial_busquedas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: historial_busquedas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.historial_busquedas_id_seq OWNED BY public.historial_busquedas.id;


--
-- Name: historial_riesgo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.historial_riesgo (
    id bigint NOT NULL,
    id_perfil_riesgo bigint,
    puntuacion_anterior double precision,
    puntuacion_nueva double precision,
    motivo_cambio character varying(500),
    fecha_calculo timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: historial_riesgo_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.historial_riesgo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: historial_riesgo_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.historial_riesgo_id_seq OWNED BY public.historial_riesgo.id;


--
-- Name: huellas_dactilares; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.huellas_dactilares (
    id bigint NOT NULL,
    codigo_huella character varying(20) NOT NULL,
    id_persona bigint,
    dedo character varying(30) NOT NULL,
    hash_minutiae character varying(128) NOT NULL,
    plantilla_base64 text,
    calidad character varying(10) DEFAULT 'MEDIA'::character varying NOT NULL,
    tipo_sensor character varying(50),
    origen character varying(100),
    id_caso_origen bigint,
    fecha_registro timestamp without time zone DEFAULT now() NOT NULL,
    registrado_por character varying(100),
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    capturado_por character varying(100),
    caso_referencia character varying(50),
    fecha_captura timestamp(6) without time zone,
    fuente character varying(100),
    imagen_url character varying(500),
    notas text,
    ubicacion_escena character varying(200),
    es_latente boolean DEFAULT false,
    tipo_huella character varying(20),
    CONSTRAINT huellas_dactilares_calidad_check CHECK (((calidad)::text = ANY ((ARRAY['EXCELENTE'::character varying, 'BUENA'::character varying, 'ACEPTABLE'::character varying, 'DEFICIENTE'::character varying, 'INUTILIZABLE'::character varying])::text[])))
);


--
-- Name: TABLE huellas_dactilares; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.huellas_dactilares IS 'Huellas dactilares - Datos ficticios para demostracion';


--
-- Name: COLUMN huellas_dactilares.codigo_huella; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.huellas_dactilares.codigo_huella IS 'Codigo unico formato HD-XXXX-X';


--
-- Name: COLUMN huellas_dactilares.hash_minutiae; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.huellas_dactilares.hash_minutiae IS 'Hash hexadecimal 64 chars de puntos caracteristicos';


--
-- Name: COLUMN huellas_dactilares.tipo_sensor; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.huellas_dactilares.tipo_sensor IS 'optico, capacitivo, ultrasonico';


--
-- Name: COLUMN huellas_dactilares.origen; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.huellas_dactilares.origen IS 'Escena del crimen, Registro policial, etc.';


--
-- Name: huellas_dactilares_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.huellas_dactilares_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: huellas_dactilares_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.huellas_dactilares_id_seq OWNED BY public.huellas_dactilares.id;


--
-- Name: identidades_digitales; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.identidades_digitales (
    id bigint NOT NULL,
    id_persona bigint,
    plataforma character varying(50) NOT NULL,
    nombre_usuario character varying(100) NOT NULL,
    url_perfil character varying(500),
    correo_asociado character varying(255),
    es_verificado boolean DEFAULT false NOT NULL,
    esta_activo boolean DEFAULT true NOT NULL,
    notas text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE identidades_digitales; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.identidades_digitales IS 'Perfiles digitales de personas en redes sociales';


--
-- Name: COLUMN identidades_digitales.plataforma; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.identidades_digitales.plataforma IS 'Twitter, Instagram, Facebook, Telegram, etc.';


--
-- Name: identidades_digitales_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.identidades_digitales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: identidades_digitales_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.identidades_digitales_id_seq OWNED BY public.identidades_digitales.id;


--
-- Name: importaciones; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.importaciones (
    id bigint NOT NULL,
    id_usuario bigint NOT NULL,
    tipo_datos character varying(50) NOT NULL,
    nombre_archivo character varying(255) NOT NULL,
    formato character varying(10) NOT NULL,
    tamano_bytes bigint,
    total_registros integer DEFAULT 0 NOT NULL,
    exitosos integer DEFAULT 0 NOT NULL,
    fallidos integer DEFAULT 0 NOT NULL,
    errores_detalle jsonb,
    estado character varying(30) DEFAULT 'PROCESANDO'::character varying NOT NULL,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT importaciones_estado_check CHECK (((estado)::text = ANY ((ARRAY['PROCESANDO'::character varying, 'COMPLETADO'::character varying, 'COMPLETADO_CON_ERRORES'::character varying, 'FALLIDO'::character varying])::text[]))),
    CONSTRAINT importaciones_formato_check CHECK (((formato)::text = ANY ((ARRAY['CSV'::character varying, 'JSON'::character varying])::text[]))),
    CONSTRAINT importaciones_tipo_datos_check CHECK (((tipo_datos)::text = ANY ((ARRAY['PERSONAS'::character varying, 'EMPRESAS'::character varying, 'CASOS'::character varying, 'HUELLAS'::character varying, 'ADN'::character varying, 'RELACIONES'::character varying, 'VEHICULOS'::character varying])::text[])))
);


--
-- Name: TABLE importaciones; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.importaciones IS 'Registro de importaciones de datos al sistema';


--
-- Name: COLUMN importaciones.errores_detalle; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.importaciones.errores_detalle IS 'JSON con detalle de errores por fila';


--
-- Name: importaciones_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.importaciones_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: importaciones_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.importaciones_id_seq OWNED BY public.importaciones.id;


--
-- Name: investigacion_objetivos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.investigacion_objetivos (
    id bigint NOT NULL,
    id_investigacion bigint NOT NULL,
    tipo_objetivo character varying(10) NOT NULL,
    id_persona bigint,
    id_empresa bigint,
    notas character varying(500),
    es_principal boolean DEFAULT false NOT NULL,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_objetivo CHECK (((((tipo_objetivo)::text = 'PERSONA'::text) AND (id_persona IS NOT NULL) AND (id_empresa IS NULL)) OR (((tipo_objetivo)::text = 'EMPRESA'::text) AND (id_empresa IS NOT NULL) AND (id_persona IS NULL)))),
    CONSTRAINT investigacion_objetivos_tipo_objetivo_check CHECK (((tipo_objetivo)::text = ANY ((ARRAY['PERSONA'::character varying, 'EMPRESA'::character varying])::text[])))
);


--
-- Name: TABLE investigacion_objetivos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.investigacion_objetivos IS 'Objetivos (personas o empresas) de una investigacion';


--
-- Name: investigacion_objetivos_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.investigacion_objetivos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: investigacion_objetivos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.investigacion_objetivos_id_seq OWNED BY public.investigacion_objetivos.id;


--
-- Name: investigaciones; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.investigaciones (
    id bigint NOT NULL,
    numero_expediente character varying(30) NOT NULL,
    titulo character varying(200) NOT NULL,
    descripcion text,
    estado character varying(20) DEFAULT 'ABIERTA'::character varying NOT NULL,
    id_analista bigint,
    id_caso_relacionado bigint,
    nivel_clasificacion character varying(20) DEFAULT 'INTERNO'::character varying NOT NULL,
    analisis_ia text,
    puntuacion_riesgo_ia integer,
    recomendaciones_ia text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    lider_investigacion character varying(100),
    prioridad character varying(10) DEFAULT 'MEDIO'::character varying,
    fecha_inicio timestamp without time zone,
    fecha_estimada_cierre timestamp without time zone,
    fecha_cierre timestamp without time zone,
    hipotesis text,
    conclusiones text,
    observaciones text,
    creado_por character varying(50),
    CONSTRAINT investigaciones_estado_check CHECK (((estado)::text = ANY ((ARRAY['ABIERTA'::character varying, 'EN_ANALISIS'::character varying, 'CERRADA'::character varying, 'ARCHIVADA'::character varying, 'ACTIVO'::character varying, 'EN_INVESTIGACION'::character varying, 'RESUELTO'::character varying, 'ARCHIVADO'::character varying])::text[]))),
    CONSTRAINT investigaciones_nivel_clasificacion_check CHECK (((nivel_clasificacion)::text = ANY ((ARRAY['PUBLICO'::character varying, 'INTERNO'::character varying, 'CONFIDENCIAL'::character varying, 'SECRETO'::character varying])::text[]))),
    CONSTRAINT investigaciones_prioridad_check CHECK (((prioridad)::text = ANY ((ARRAY['BAJO'::character varying, 'MEDIO'::character varying, 'ALTO'::character varying, 'CRITICO'::character varying])::text[]))),
    CONSTRAINT investigaciones_puntuacion_riesgo_ia_check CHECK (((puntuacion_riesgo_ia >= 0) AND (puntuacion_riesgo_ia <= 100)))
);


--
-- Name: TABLE investigaciones; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.investigaciones IS 'Expedientes de investigacion de analistas';


--
-- Name: COLUMN investigaciones.numero_expediente; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.investigaciones.numero_expediente IS 'Formato EXP-YYYY-NNN';


--
-- Name: COLUMN investigaciones.analisis_ia; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.investigaciones.analisis_ia IS 'Narrativa de inteligencia generada por IA';


--
-- Name: investigaciones_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.investigaciones_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: investigaciones_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.investigaciones_id_seq OWNED BY public.investigaciones.id;


--
-- Name: linea_tiempo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linea_tiempo (
    id bigint NOT NULL,
    id_investigacion bigint NOT NULL,
    fecha_evento timestamp without time zone NOT NULL,
    titulo_evento character varying(200) NOT NULL,
    descripcion text,
    tipo character varying(30),
    fuente character varying(100),
    importancia character varying(10) DEFAULT 'MEDIA'::character varying,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT linea_tiempo_importancia_check CHECK (((importancia)::text = ANY ((ARRAY['BAJA'::character varying, 'MEDIA'::character varying, 'ALTA'::character varying, 'CRITICA'::character varying])::text[]))),
    CONSTRAINT linea_tiempo_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['HALLAZGO'::character varying, 'MOVIMIENTO'::character varying, 'CONTACTO'::character varying, 'INCIDENTE'::character varying, 'TRANSACCION'::character varying, 'COMUNICACION'::character varying, 'OTRO'::character varying])::text[])))
);


--
-- Name: TABLE linea_tiempo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.linea_tiempo IS 'Linea de tiempo de eventos en investigaciones';


--
-- Name: linea_tiempo_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linea_tiempo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linea_tiempo_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linea_tiempo_id_seq OWNED BY public.linea_tiempo.id;


--
-- Name: perfiles_adn; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.perfiles_adn (
    id bigint NOT NULL,
    codigo_adn character varying(20) NOT NULL,
    id_persona bigint,
    locus_d3s1358 character varying(10),
    locus_vwa character varying(10),
    locus_fga character varying(10),
    locus_d8s1179 character varying(10),
    locus_d21s11 character varying(10),
    locus_d18s51 character varying(10),
    locus_d5s818 character varying(10),
    locus_d13s317 character varying(10),
    locus_d7s820 character varying(10),
    locus_d16s539 character varying(10),
    locus_th01 character varying(10),
    locus_tpox character varying(10),
    locus_csf1po character varying(10),
    locus_amelogenina character varying(5),
    tipo_muestra character varying(30) NOT NULL,
    origen character varying(100),
    laboratorio character varying(200),
    analista character varying(100),
    id_caso_origen bigint,
    fecha_analisis timestamp(6) without time zone,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    caso_referencia character varying(50),
    fuente character varying(100),
    haplogrupo_mt character varying(20),
    haplogrupo_y character varying(20),
    loci_str text,
    notas text,
    ubicacion_escena character varying(200),
    codigo_muestra character varying(50),
    es_muestra_escena boolean DEFAULT false,
    calidad character varying(15) DEFAULT 'BUENA'::character varying,
    CONSTRAINT perfiles_adn_tipo_muestra_check CHECK (((tipo_muestra)::text = ANY ((ARRAY['SANGRE'::character varying, 'SALIVA'::character varying, 'CABELLO'::character varying, 'TEJIDO'::character varying, 'SEMEN'::character varying, 'UNAS'::character varying, 'HUESO'::character varying, 'OTRO'::character varying])::text[])))
);


--
-- Name: TABLE perfiles_adn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.perfiles_adn IS 'Perfiles de ADN STR - Datos ficticios para demostracion';


--
-- Name: COLUMN perfiles_adn.codigo_adn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.perfiles_adn.codigo_adn IS 'Codigo unico formato ADN-XXXX-X';


--
-- Name: COLUMN perfiles_adn.locus_amelogenina; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.perfiles_adn.locus_amelogenina IS 'X,X para femenino, X,Y para masculino';


--
-- Name: perfiles_adn_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.perfiles_adn_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: perfiles_adn_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.perfiles_adn_id_seq OWNED BY public.perfiles_adn.id;


--
-- Name: perfiles_faciales; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.perfiles_faciales (
    id bigint NOT NULL,
    id_persona bigint,
    url_imagen character varying(500) NOT NULL,
    embedding_facial bytea,
    calidad_imagen character varying(20),
    angulo_rostro character varying(20),
    iluminacion character varying(20),
    fecha_captura timestamp without time zone,
    fuente_imagen character varying(100),
    activo boolean DEFAULT true,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100)
);


--
-- Name: TABLE perfiles_faciales; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.perfiles_faciales IS 'Perfiles faciales con embeddings para reconocimiento';


--
-- Name: perfiles_faciales_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.perfiles_faciales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: perfiles_faciales_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.perfiles_faciales_id_seq OWNED BY public.perfiles_faciales.id;


--
-- Name: perfiles_riesgo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.perfiles_riesgo (
    id bigint NOT NULL,
    id_persona bigint,
    puntuacion_riesgo double precision DEFAULT 0.0 NOT NULL,
    nivel_riesgo character varying(20) DEFAULT 'BAJO'::character varying NOT NULL,
    probabilidad_reincidencia double precision,
    factores_riesgo text,
    factores_protectores text,
    tendencia character varying(20),
    ultimo_calculo timestamp without time zone,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100)
);


--
-- Name: TABLE perfiles_riesgo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.perfiles_riesgo IS 'Perfiles de riesgo calculados mediante ML para predicción';


--
-- Name: perfiles_riesgo_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.perfiles_riesgo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: perfiles_riesgo_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.perfiles_riesgo_id_seq OWNED BY public.perfiles_riesgo.id;


--
-- Name: personas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.personas (
    id bigint NOT NULL,
    nombres character varying(100) NOT NULL,
    apellidos character varying(100) NOT NULL,
    alias character varying(200),
    cedula character varying(20),
    pasaporte character varying(20),
    fecha_nacimiento date,
    nacionalidad character varying(50) DEFAULT 'Ecuatoriana'::character varying,
    genero character varying(10),
    direccion text,
    ciudad character varying(100),
    pais character varying(100) DEFAULT 'Ecuador'::character varying,
    telefono character varying(20),
    correo character varying(255),
    ocupacion character varying(100),
    nivel_riesgo character varying(10) DEFAULT 'BAJO'::character varying NOT NULL,
    puntuacion_riesgo integer DEFAULT 0 NOT NULL,
    tiene_antecedentes boolean DEFAULT false NOT NULL,
    es_buscado boolean DEFAULT false NOT NULL,
    foto_url character varying(500),
    notas text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT personas_genero_check CHECK (((genero)::text = ANY ((ARRAY['MASCULINO'::character varying, 'FEMENINO'::character varying, 'OTRO'::character varying])::text[]))),
    CONSTRAINT personas_nivel_riesgo_check CHECK (((nivel_riesgo)::text = ANY ((ARRAY['BAJO'::character varying, 'MEDIO'::character varying, 'ALTO'::character varying, 'CRITICO'::character varying])::text[]))),
    CONSTRAINT personas_puntuacion_riesgo_check CHECK (((puntuacion_riesgo >= 0) AND (puntuacion_riesgo <= 100)))
);


--
-- Name: TABLE personas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.personas IS 'Personas investigadas - Datos ficticios para demostracion';


--
-- Name: COLUMN personas.nivel_riesgo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.personas.nivel_riesgo IS 'BAJO: 0-25, MEDIO: 26-50, ALTO: 51-75, CRITICO: 76-100';


--
-- Name: personas_casos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.personas_casos (
    id bigint NOT NULL,
    id_caso bigint NOT NULL,
    id_persona bigint NOT NULL,
    rol character varying(30) NOT NULL,
    descripcion character varying(500),
    fecha_vinculacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT personas_casos_rol_check CHECK (((rol)::text = ANY ((ARRAY['SOSPECHOSO'::character varying, 'IMPUTADO'::character varying, 'CONDENADO'::character varying, 'VICTIMA'::character varying, 'TESTIGO'::character varying, 'COLABORADOR'::character varying])::text[])))
);


--
-- Name: TABLE personas_casos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.personas_casos IS 'Relacion entre personas y casos criminales';


--
-- Name: personas_casos_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.personas_casos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: personas_casos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.personas_casos_id_seq OWNED BY public.personas_casos.id;


--
-- Name: personas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.personas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: personas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.personas_id_seq OWNED BY public.personas.id;


--
-- Name: propiedades; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.propiedades (
    id bigint NOT NULL,
    direccion text NOT NULL,
    ciudad character varying(100),
    pais character varying(100) DEFAULT 'Ecuador'::character varying,
    tipo character varying(50),
    descripcion text,
    numero_catastral character varying(50),
    id_propietario bigint,
    id_empresa bigint,
    valor_estimado numeric(15,2),
    notas text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE propiedades; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.propiedades IS 'Propiedades e inmuebles - Datos ficticios';


--
-- Name: COLUMN propiedades.tipo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.propiedades.tipo IS 'casa, departamento, terreno, bodega, local, etc.';


--
-- Name: propiedades_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.propiedades_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: propiedades_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.propiedades_id_seq OWNED BY public.propiedades.id;


--
-- Name: registros_llamadas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.registros_llamadas (
    id bigint NOT NULL,
    numero_origen character varying(20) NOT NULL,
    numero_destino character varying(20) NOT NULL,
    fecha_llamada timestamp without time zone NOT NULL,
    duracion_segundos integer DEFAULT 0 NOT NULL,
    tipo_llamada character varying(20) NOT NULL,
    estado_llamada character varying(20) NOT NULL,
    id_persona_origen bigint,
    id_persona_destino bigint,
    imei_origen character varying(20),
    imei_destino character varying(20),
    antena_origen character varying(50),
    antena_destino character varying(50),
    latitud_origen double precision,
    longitud_origen double precision,
    latitud_destino double precision,
    longitud_destino double precision,
    operador_origen character varying(50),
    operador_destino character varying(50),
    es_internacional boolean DEFAULT false,
    es_sospechosa boolean DEFAULT false,
    notas text,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100)
);


--
-- Name: TABLE registros_llamadas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.registros_llamadas IS 'Registros de llamadas telefónicas (CDR) para análisis de comunicaciones';


--
-- Name: registros_llamadas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.registros_llamadas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: registros_llamadas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.registros_llamadas_id_seq OWNED BY public.registros_llamadas.id;


--
-- Name: relaciones_persona_empresa; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.relaciones_persona_empresa (
    id bigint NOT NULL,
    id_persona bigint NOT NULL,
    id_empresa bigint NOT NULL,
    cargo character varying(100),
    porcentaje_participacion numeric(5,2),
    es_actual boolean DEFAULT true NOT NULL,
    fecha_inicio date,
    fecha_fin date,
    notas character varying(300),
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE relaciones_persona_empresa; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.relaciones_persona_empresa IS 'Relaciones laborales/societarias persona-empresa';


--
-- Name: COLUMN relaciones_persona_empresa.cargo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.relaciones_persona_empresa.cargo IS 'Director, Socio, Representante Legal, Empleado, etc.';


--
-- Name: relaciones_persona_empresa_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.relaciones_persona_empresa_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: relaciones_persona_empresa_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.relaciones_persona_empresa_id_seq OWNED BY public.relaciones_persona_empresa.id;


--
-- Name: relaciones_personas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.relaciones_personas (
    id bigint NOT NULL,
    id_persona_a bigint NOT NULL,
    id_persona_b bigint NOT NULL,
    tipo_relacion character varying(50) NOT NULL,
    descripcion character varying(300),
    nivel_confianza character varying(10) DEFAULT 'PROBABLE'::character varying NOT NULL,
    fuente character varying(100),
    bidireccional boolean DEFAULT true NOT NULL,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT no_auto_relacion CHECK ((id_persona_a <> id_persona_b)),
    CONSTRAINT relaciones_personas_nivel_confianza_check CHECK (((nivel_confianza)::text = ANY ((ARRAY['CONFIRMADO'::character varying, 'PROBABLE'::character varying, 'SOSPECHOSO'::character varying])::text[]))),
    CONSTRAINT relaciones_personas_tipo_relacion_check CHECK (((tipo_relacion)::text = ANY ((ARRAY['FAMILIAR'::character varying, 'SOCIO_NEGOCIO'::character varying, 'COMPLICE'::character varying, 'CONTACTO_CONOCIDO'::character varying, 'MISMA_IP'::character varying, 'MISMO_TELEFONO'::character varying, 'MISMO_DOMICILIO'::character varying, 'MISMO_VEHICULO'::character varying, 'TRANSACCION_FINANCIERA'::character varying, 'COMUNICACION'::character varying, 'LABORAL'::character varying, 'ROMANTICA'::character varying, 'OTRO'::character varying])::text[])))
);


--
-- Name: TABLE relaciones_personas; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.relaciones_personas IS 'Red de relaciones entre personas para grafo';


--
-- Name: COLUMN relaciones_personas.tipo_relacion; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.relaciones_personas.tipo_relacion IS 'Tipo de vinculo entre las personas';


--
-- Name: COLUMN relaciones_personas.nivel_confianza; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.relaciones_personas.nivel_confianza IS 'CONFIRMADO: evidencia solida, PROBABLE: indicios, SOSPECHOSO: hipotesis';


--
-- Name: relaciones_personas_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.relaciones_personas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: relaciones_personas_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.relaciones_personas_id_seq OWNED BY public.relaciones_personas.id;


--
-- Name: tokens_refresco; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tokens_refresco (
    id bigint NOT NULL,
    id_usuario bigint NOT NULL,
    token character varying(500) NOT NULL,
    fecha_expiracion timestamp without time zone NOT NULL,
    revocado boolean DEFAULT false NOT NULL,
    ip_origen character varying(50),
    user_agent character varying(500),
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE tokens_refresco; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tokens_refresco IS 'Tokens de refresco JWT para mantener sesiones activas';


--
-- Name: tokens_refresco_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tokens_refresco_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tokens_refresco_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tokens_refresco_id_seq OWNED BY public.tokens_refresco.id;


--
-- Name: ubicaciones_registro; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ubicaciones_registro (
    id bigint NOT NULL,
    id_persona bigint,
    id_vehiculo bigint,
    id_caso bigint,
    tipo_registro character varying(30) NOT NULL,
    latitud double precision NOT NULL,
    longitud double precision NOT NULL,
    precision_metros double precision,
    altitud double precision,
    velocidad_kmh double precision,
    direccion_grados double precision,
    fuente_datos character varying(50),
    direccion_legible character varying(500),
    ciudad character varying(100),
    provincia character varying(100),
    pais character varying(100) DEFAULT 'Ecuador'::character varying,
    fecha_registro timestamp without time zone NOT NULL,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100),
    descripcion text,
    direccion text,
    es_punto_interes boolean NOT NULL,
    es_ubicacion_frecuente boolean NOT NULL,
    metadata_json text,
    nivel_confianza character varying(15),
    nombre_lugar character varying(200),
    tipo_fuente character varying(30) NOT NULL,
    CONSTRAINT ubicaciones_registro_nivel_confianza_check CHECK (((nivel_confianza)::text = ANY ((ARRAY['MUY_ALTO'::character varying, 'ALTO'::character varying, 'MEDIO'::character varying, 'BAJO'::character varying, 'MUY_BAJO'::character varying])::text[]))),
    CONSTRAINT ubicaciones_registro_tipo_fuente_check CHECK (((tipo_fuente)::text = ANY ((ARRAY['GPS_TELEFONO'::character varying, 'ANTENA_CELULAR'::character varying, 'WIFI_TRIANGULACION'::character varying, 'FOTO_EXIF'::character varying, 'REGISTRO_MANUAL'::character varying, 'CAMARA_VIGILANCIA'::character varying, 'TRANSACCION_BANCARIA'::character varying, 'PEAJE_VEHICULAR'::character varying, 'CHECK_IN_SOCIAL'::character varying, 'TESTIGO'::character varying])::text[])))
);


--
-- Name: TABLE ubicaciones_registro; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ubicaciones_registro IS 'Registros de ubicación geográfica de personas y vehículos';


--
-- Name: ubicaciones_registro_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ubicaciones_registro_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ubicaciones_registro_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ubicaciones_registro_id_seq OWNED BY public.ubicaciones_registro.id;


--
-- Name: usuarios; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.usuarios (
    id bigint NOT NULL,
    nombre_usuario character varying(50) NOT NULL,
    nombre_completo character varying(150) NOT NULL,
    correo character varying(255) NOT NULL,
    contrasena_hash character varying(255) NOT NULL,
    rol character varying(20) DEFAULT 'ANALISTA'::character varying NOT NULL,
    es_activo boolean DEFAULT true NOT NULL,
    ultimo_acceso timestamp without time zone,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT usuarios_rol_check CHECK (((rol)::text = ANY ((ARRAY['ADMINISTRADOR'::character varying, 'ANALISTA'::character varying, 'SUPERVISOR'::character varying])::text[])))
);


--
-- Name: TABLE usuarios; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.usuarios IS 'Usuarios autorizados del sistema IntelTrack';


--
-- Name: COLUMN usuarios.rol; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.usuarios.rol IS 'ADMINISTRADOR: acceso total, SUPERVISOR: lectura+escritura, ANALISTA: lectura+busquedas';


--
-- Name: usuarios_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.usuarios_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: usuarios_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.usuarios_id_seq OWNED BY public.usuarios.id;


--
-- Name: vehiculos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.vehiculos (
    id bigint NOT NULL,
    placa character varying(20) NOT NULL,
    marca character varying(50),
    modelo character varying(50),
    anio integer,
    color character varying(30),
    tipo character varying(30),
    numero_chasis character varying(50),
    numero_motor character varying(50),
    id_propietario bigint,
    id_empresa bigint,
    es_robado boolean DEFAULT false NOT NULL,
    notas text,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE vehiculos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.vehiculos IS 'Vehiculos registrados - Datos ficticios';


--
-- Name: COLUMN vehiculos.tipo; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vehiculos.tipo IS 'sedan, camioneta, moto, camion, etc.';


--
-- Name: vehiculos_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.vehiculos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: vehiculos_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.vehiculos_id_seq OWNED BY public.vehiculos.id;


--
-- Name: zonas_interes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.zonas_interes (
    id bigint NOT NULL,
    nombre character varying(200) NOT NULL,
    descripcion text,
    tipo_zona character varying(30) NOT NULL,
    nivel_riesgo character varying(20) DEFAULT 'BAJO'::character varying,
    latitud_centro double precision NOT NULL,
    longitud_centro double precision NOT NULL,
    radio_metros double precision NOT NULL,
    color character varying(20) DEFAULT '#ef4444'::character varying,
    activa boolean DEFAULT true,
    id_caso bigint,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(100),
    actualizado_por character varying(100),
    ciudad character varying(100),
    pais character varying(100),
    poligono_geojson text,
    puntuacion_calor double precision,
    total_incidentes integer
);


--
-- Name: TABLE zonas_interes; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.zonas_interes IS 'Zonas geográficas de interés para investigación';


--
-- Name: zonas_interes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.zonas_interes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: zonas_interes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.zonas_interes_id_seq OWNED BY public.zonas_interes.id;


--
-- Name: alertas_riesgo id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alertas_riesgo ALTER COLUMN id SET DEFAULT nextval('public.alertas_riesgo_id_seq'::regclass);


--
-- Name: alias_personas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alias_personas ALTER COLUMN id SET DEFAULT nextval('public.alias_personas_id_seq'::regclass);


--
-- Name: auditoria_accesos id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.auditoria_accesos ALTER COLUMN id SET DEFAULT nextval('public.auditoria_accesos_id_seq'::regclass);


--
-- Name: busquedas_faciales id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.busquedas_faciales ALTER COLUMN id SET DEFAULT nextval('public.busquedas_faciales_id_seq'::regclass);


--
-- Name: cache_busquedas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cache_busquedas ALTER COLUMN id SET DEFAULT nextval('public.cache_busquedas_id_seq'::regclass);


--
-- Name: casos id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.casos ALTER COLUMN id SET DEFAULT nextval('public.casos_id_seq'::regclass);


--
-- Name: casos_criminales id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.casos_criminales ALTER COLUMN id SET DEFAULT nextval('public.casos_criminales_id_seq'::regclass);


--
-- Name: comparaciones_biometricas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comparaciones_biometricas ALTER COLUMN id SET DEFAULT nextval('public.comparaciones_biometricas_id_seq'::regclass);


--
-- Name: comparaciones_faciales id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comparaciones_faciales ALTER COLUMN id SET DEFAULT nextval('public.comparaciones_faciales_id_seq'::regclass);


--
-- Name: empresas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas ALTER COLUMN id SET DEFAULT nextval('public.empresas_id_seq'::regclass);


--
-- Name: empresas_casos id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas_casos ALTER COLUMN id SET DEFAULT nextval('public.empresas_casos_id_seq'::regclass);


--
-- Name: eventos_timeline id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.eventos_timeline ALTER COLUMN id SET DEFAULT nextval('public.eventos_timeline_id_seq'::regclass);


--
-- Name: evidencias id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.evidencias ALTER COLUMN id SET DEFAULT nextval('public.evidencias_id_seq'::regclass);


--
-- Name: historial_busquedas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_busquedas ALTER COLUMN id SET DEFAULT nextval('public.historial_busquedas_id_seq'::regclass);


--
-- Name: historial_riesgo id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_riesgo ALTER COLUMN id SET DEFAULT nextval('public.historial_riesgo_id_seq'::regclass);


--
-- Name: huellas_dactilares id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.huellas_dactilares ALTER COLUMN id SET DEFAULT nextval('public.huellas_dactilares_id_seq'::regclass);


--
-- Name: identidades_digitales id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.identidades_digitales ALTER COLUMN id SET DEFAULT nextval('public.identidades_digitales_id_seq'::regclass);


--
-- Name: importaciones id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.importaciones ALTER COLUMN id SET DEFAULT nextval('public.importaciones_id_seq'::regclass);


--
-- Name: investigacion_objetivos id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigacion_objetivos ALTER COLUMN id SET DEFAULT nextval('public.investigacion_objetivos_id_seq'::regclass);


--
-- Name: investigaciones id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigaciones ALTER COLUMN id SET DEFAULT nextval('public.investigaciones_id_seq'::regclass);


--
-- Name: linea_tiempo id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linea_tiempo ALTER COLUMN id SET DEFAULT nextval('public.linea_tiempo_id_seq'::regclass);


--
-- Name: perfiles_adn id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_adn ALTER COLUMN id SET DEFAULT nextval('public.perfiles_adn_id_seq'::regclass);


--
-- Name: perfiles_faciales id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_faciales ALTER COLUMN id SET DEFAULT nextval('public.perfiles_faciales_id_seq'::regclass);


--
-- Name: perfiles_riesgo id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_riesgo ALTER COLUMN id SET DEFAULT nextval('public.perfiles_riesgo_id_seq'::regclass);


--
-- Name: personas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas ALTER COLUMN id SET DEFAULT nextval('public.personas_id_seq'::regclass);


--
-- Name: personas_casos id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas_casos ALTER COLUMN id SET DEFAULT nextval('public.personas_casos_id_seq'::regclass);


--
-- Name: propiedades id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.propiedades ALTER COLUMN id SET DEFAULT nextval('public.propiedades_id_seq'::regclass);


--
-- Name: registros_llamadas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.registros_llamadas ALTER COLUMN id SET DEFAULT nextval('public.registros_llamadas_id_seq'::regclass);


--
-- Name: relaciones_persona_empresa id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_persona_empresa ALTER COLUMN id SET DEFAULT nextval('public.relaciones_persona_empresa_id_seq'::regclass);


--
-- Name: relaciones_personas id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_personas ALTER COLUMN id SET DEFAULT nextval('public.relaciones_personas_id_seq'::regclass);


--
-- Name: tokens_refresco id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tokens_refresco ALTER COLUMN id SET DEFAULT nextval('public.tokens_refresco_id_seq'::regclass);


--
-- Name: ubicaciones_registro id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ubicaciones_registro ALTER COLUMN id SET DEFAULT nextval('public.ubicaciones_registro_id_seq'::regclass);


--
-- Name: usuarios id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios ALTER COLUMN id SET DEFAULT nextval('public.usuarios_id_seq'::regclass);


--
-- Name: vehiculos id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vehiculos ALTER COLUMN id SET DEFAULT nextval('public.vehiculos_id_seq'::regclass);


--
-- Name: zonas_interes id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.zonas_interes ALTER COLUMN id SET DEFAULT nextval('public.zonas_interes_id_seq'::regclass);


--
-- Data for Name: alertas_riesgo; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: alias_personas; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: auditoria_accesos; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (6, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:03:56.084809');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (7, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:04:28.560421');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (8, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:04:35.809918');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (9, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:04:44.072477');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (10, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:04:51.276263');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (11, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:05:01.541461');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (12, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:05:16.06337');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (13, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:05:35.889173');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (14, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:06:03.436936');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (15, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:06:12.654203');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (16, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:06:52.027806');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (17, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:10:26.016214');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (18, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:10:37.313139');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (19, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:10:44.471902');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (20, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 15:33:15.119705');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (21, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 15:36:01.584373');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (22, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 18:33:23.919649');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (23, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 18:37:38.738791');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (24, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 18:39:34.062888');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (25, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 18:45:19.15453');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (26, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 18:45:37.381579');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (27, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 18:45:43.981578');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (28, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 18:49:16.187609');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (29, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 20:36:35.359021');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (30, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 20:39:14.749201');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (33, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:03:17.906175');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (34, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:07:00.628671');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (35, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:03.489628');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (36, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:09.706292');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (37, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:15.824605');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (38, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:23.999259');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (39, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:29.114241');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (40, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:34.734984');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (41, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:09:40.416442');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (42, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:10:41.964594');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (43, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:10:54.051669');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (44, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:10:59.589031');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (45, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:11:04.714227');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (48, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:13:45.508843');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (51, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:16:47.040336');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (52, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 21:17:11.125391');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (53, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:22:52.432605');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (54, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:22:58.206239');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (55, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:25:01.3488');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (56, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:25:06.475299');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (57, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:27:56.411016');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (58, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:43:43.154183');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (59, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '127.0.0.1', 'curl/7.81.0', true, NULL, '2026-04-28 21:44:05.402432');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (60, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 21:44:35.661637');
INSERT INTO public.auditoria_accesos (id, id_usuario, accion, descripcion, ip_origen, user_agent, exitoso, datos_adicionales, fecha_creacion) VALUES (61, 1, 'LOGIN_EXITOSO', 'Usuario admin inicio sesion', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', true, NULL, '2026-04-28 22:02:49.649206');


--
-- Data for Name: busquedas_faciales; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: cache_busquedas; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: caso_etiquetas; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: casos; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.casos (id, creado_por, descripcion, es_confidencial, estado, fecha_actualizacion, fecha_cierre, fecha_creacion, fecha_inicio, investigador_principal, nivel_acceso, notas_internas, numero_caso, prioridad, tipo_delito, titulo, ubicacion, unidad_asignada) VALUES (1, 'admin', 'Investigacion de transferencias sospechosas detectadas en cuentas corporativas', false, 'EN_INVESTIGACION', '2026-04-28 18:46:08.894681', NULL, '2026-04-28 18:46:08.894749', '2026-04-28 18:46:08.892381', 'Carlos Mendoza', 1, NULL, 'CASO-2026-00001', 'ALTA', 'FRAUDE', 'Fraude Bancario en Banco Pacifico', 'Guayaquil, Ecuador', 'Delitos Financieros');
INSERT INTO public.casos (id, creado_por, descripcion, es_confidencial, estado, fecha_actualizacion, fecha_cierre, fecha_creacion, fecha_inicio, investigador_principal, nivel_acceso, notas_internas, numero_caso, prioridad, tipo_delito, titulo, ubicacion, unidad_asignada) VALUES (2, 'admin', 'Investigacion de organizacion criminal dedicada al trafico de sustancias ilegales', false, 'ABIERTO', '2026-04-28 18:46:23.444223', NULL, '2026-04-28 18:46:23.444253', '2026-04-28 18:46:23.443802', 'Maria Rodriguez', 1, NULL, 'CASO-2026-00002', 'CRITICA', 'NARCOTRAFICO', 'Red de Narcotrafico Norte', 'Esmeraldas, Ecuador', 'Narcoticos');
INSERT INTO public.casos (id, creado_por, descripcion, es_confidencial, estado, fecha_actualizacion, fecha_cierre, fecha_creacion, fecha_inicio, investigador_principal, nivel_acceso, notas_internas, numero_caso, prioridad, tipo_delito, titulo, ubicacion, unidad_asignada) VALUES (3, 'admin', 'Victima liberada tras pago de rescate. Se busca identificar a los perpetradores', false, 'EN_INVESTIGACION', '2026-04-28 18:46:23.474242', NULL, '2026-04-28 18:46:23.474272', '2026-04-28 18:46:23.473856', 'Pedro Villacis', 1, NULL, 'CASO-2026-00003', 'URGENTE', 'SECUESTRO', 'Secuestro Express Samborondon', 'Samborondon, Guayas', 'Antisecuestros');
INSERT INTO public.casos (id, creado_por, descripcion, es_confidencial, estado, fecha_actualizacion, fecha_cierre, fecha_creacion, fecha_inicio, investigador_principal, nivel_acceso, notas_internas, numero_caso, prioridad, tipo_delito, titulo, ubicacion, unidad_asignada) VALUES (4, 'admin', 'Sospechas de blanqueo de capitales a traves de compraventa de propiedades', false, 'PENDIENTE', '2026-04-28 18:46:23.500149', NULL, '2026-04-28 18:46:23.500182', '2026-04-28 18:46:23.499723', 'Ana Lucia Torres', 1, NULL, 'CASO-2026-00004', 'ALTA', 'LAVADO_DINERO', 'Lavado de Activos Inmobiliaria XYZ', 'Quito, Ecuador', 'Delitos Financieros');
INSERT INTO public.casos (id, creado_por, descripcion, es_confidencial, estado, fecha_actualizacion, fecha_cierre, fecha_creacion, fecha_inicio, investigador_principal, nivel_acceso, notas_internas, numero_caso, prioridad, tipo_delito, titulo, ubicacion, unidad_asignada) VALUES (6, NULL, 'RESUMEN:
Victima Roberto Mendoza (35) encontrado en bodega abandonada. Multiples heridas de arma blanca.

EVIDENCIA:
- Sangre de 2 individuos
- Huellas latentes en cuchillo
- Fibras textiles rojas

HIPOTESIS: Crimen pasional', NULL, 'EN_INVESTIGACION', '2026-04-28 22:12:16.785823', NULL, '2026-04-28 22:12:16.785823', '2024-03-15 08:00:00', 'Cpt. Ana Morales', NULL, NULL, 'CASO-2024-0042', 'CRITICA', 'HOMICIDIO', 'Homicidio en Bodega Industrial Norte', 'Bodega 47, Sector Industrial Norte, Guayaquil', 'Unidad de Homicidios');


--
-- Data for Name: casos_criminales; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (1, 'CASO-2021-001', 'Red de narcotrafico Costa Norte', 'Investigacion de red de distribucion de sustancias ilicitas desde la costa norte hacia el interior del pais. Involucra multiples provincias.', 'Trafico de sustancias controladas', 'NARCOTRAFICO', 'EN_INVESTIGACION', 'CRITICA', '2021-03-15', NULL, 'Esmeraldas', 'Ecuador', 'Dra. Patricia Mendoza', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (2, 'CASO-2021-002', 'Lavado de activos Empresas Fachada', 'Esquema de lavado de dinero mediante empresas de construccion e importacion. Flujos financieros sospechosos detectados.', 'Lavado de activos', 'LAVADO_ACTIVOS', 'EN_INVESTIGACION', 'CRITICA', '2021-06-20', NULL, 'Guayaquil', 'Ecuador', 'Dr. Roberto Alvarado', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (3, 'CASO-2022-001', 'Banda de robo de vehiculos', 'Organizacion dedicada al robo y desmantelamiento de vehiculos de alta gama. Opera en Quito y Guayaquil.', 'Robo de vehiculos', 'ROBO', 'ABIERTO', 'ALTA', '2022-01-10', NULL, 'Quito', 'Ecuador', 'Dr. Carlos Vera', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (4, 'CASO-2022-002', 'Fraude bancario sistematico', 'Estafa mediante clonacion de tarjetas y phishing. Mas de 200 victimas identificadas.', 'Fraude electronico', 'FRAUDE', 'EN_INVESTIGACION', 'ALTA', '2022-03-25', NULL, 'Guayaquil', 'Ecuador', 'Dra. Maria Sanchez', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (5, 'CASO-2022-003', 'Red de trata de personas', 'Investigacion de red que opera desde la frontera norte. Victimas menores de edad identificadas.', 'Trata de personas', 'TRATA_PERSONAS', 'EN_INVESTIGACION', 'CRITICA', '2022-05-08', NULL, 'Tulcan', 'Ecuador', 'Dr. Luis Paredes', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (6, 'CASO-2022-004', 'Extorsion a comerciantes', 'Banda que extorsiona a comerciantes del sector sur de Guayaquil. Multiples denuncias recibidas.', 'Extorsion', 'EXTORSION', 'ABIERTO', 'ALTA', '2022-07-12', NULL, 'Guayaquil', 'Ecuador', 'Dra. Ana Briones', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (7, 'CASO-2023-001', 'Homicidio sector industrial', 'Homicidio de empresario en zona industrial. Indicios de ajuste de cuentas.', 'Homicidio calificado', 'HOMICIDIO', 'EN_INVESTIGACION', 'CRITICA', '2023-02-18', NULL, 'Duran', 'Ecuador', 'Dr. Fernando Loor', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (8, 'CASO-2023-002', 'Contrabando de mercaderia', 'Ingreso ilegal de mercaderia por puertos menores. Evasion de impuestos estimada en millones.', 'Contrabando', 'FRAUDE', 'ABIERTO', 'NORMAL', '2023-04-05', NULL, 'Manta', 'Ecuador', 'Dra. Silvia Chavez', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (9, 'CASO-2023-003', 'Secuestro express Samborondon', 'Serie de secuestros express en zonas residenciales de alto nivel economico.', 'Secuestro', 'SECUESTRO', 'EN_INVESTIGACION', 'CRITICA', '2023-06-22', NULL, 'Samborondon', 'Ecuador', 'Dr. Jorge Mendez', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (10, 'CASO-2023-004', 'Corrupcion municipio costero', 'Sobornos y malversacion de fondos en municipio costero. Funcionarios publicos involucrados.', 'Peculado', 'CORRUPCION', 'ABIERTO', 'ALTA', '2023-08-30', NULL, 'Playas', 'Ecuador', 'Dra. Carmen Ponce', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (11, 'CASO-2023-005', 'Ciberdelito bancario', 'Ataque informatico a sistema bancario. Transferencias fraudulentas detectadas.', 'Delito informatico', 'CIBERDELITO', 'EN_INVESTIGACION', 'ALTA', '2023-10-15', NULL, 'Quito', 'Ecuador', 'Dr. Ricardo Vera', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (12, 'CASO-2024-001', 'Narcotrafico via maritima', 'Interceptacion de embarcacion con cargamento de sustancias. Ruta desde el sur.', 'Narcotrafico maritimo', 'NARCOTRAFICO', 'ABIERTO', 'CRITICA', '2024-01-08', NULL, 'Puerto Bolivar', 'Ecuador', 'Dra. Lorena Macias', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (13, 'CASO-2024-002', 'Mineria ilegal frontera', 'Explotacion ilegal de recursos en zona fronteriza. Dano ambiental severo.', 'Mineria ilegal', 'OTRO', 'ABIERTO', 'NORMAL', '2024-02-20', NULL, 'Zamora', 'Ecuador', 'Dr. Pablo Guerrero', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (14, 'CASO-2021-003', 'Homicidio caso cerrado', 'Homicidio resuelto. Perpetrador identificado y condenado.', 'Homicidio', 'HOMICIDIO', 'CERRADO', 'NORMAL', '2021-09-10', NULL, 'Cuenca', 'Ecuador', 'Dra. Gabriela Vega', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.casos_criminales (id, numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, fecha_cierre, ciudad, pais, fiscal_asignado, notas, fecha_creacion, fecha_actualizacion) VALUES (15, 'CASO-2020-001', 'Fraude caso archivado', 'Caso de fraude archivado por prescripcion. Investigacion inconclusa.', 'Fraude', 'FRAUDE', 'ARCHIVADO', 'BAJA', '2020-05-15', NULL, 'Ambato', 'Ecuador', 'Dr. Edison Morales', NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');


--
-- Data for Name: comparaciones_biometricas; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: comparaciones_faciales; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: empresas; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (1, 'Importadora del Pacifico S.A.', 'IMPACIFICO', '0991234567001', 'SA', 'Importacion de maquinaria', 'Av. de las Americas Km 2.5', 'Guayaquil', 'Ecuador', '042234567', 'info@impacifico.com', 'www.impacifico.com', 'CRITICO', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (2, 'Transportes Andinos CIA. LTDA.', 'TRANSANDINOS', '1791234567001', 'CIA. LTDA.', 'Transporte de carga', 'Panamericana Norte Km 15', 'Quito', 'Ecuador', '022234567', 'contacto@transandinos.com', NULL, 'CRITICO', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (3, 'Agropecuaria Costa Verde S.A.', 'AGROCOSTAVERDE', '1391234567001', 'SA', 'Agricultura y ganaderia', 'Via a la Costa Km 20', 'Guayaquil', 'Ecuador', '042345678', NULL, NULL, 'ALTO', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (4, 'Inversiones Marinas del Ecuador', 'INVERMAR', '0891234567001', 'SA', 'Pesca y procesamiento', 'Malecon de Manta', 'Manta', 'Ecuador', '052234567', 'info@invermar.ec', 'www.invermar.ec', 'ALTO', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (5, 'Constructora Horizonte Azul', 'CONSHORIZON', '0791234567001', 'SA', 'Construccion', 'Av. 9 de Octubre 100', 'Guayaquil', 'Ecuador', '042456789', 'ventas@conshorizon.com', NULL, 'CRITICO', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (6, 'Comercializadora Global Trade', 'GLOBALTRADE', '0912345678001', 'SA', 'Comercio exterior', 'Puerto Maritimo', 'Guayaquil', 'Ecuador', '042567890', 'info@globaltrade.ec', 'www.globaltrade.ec', 'ALTO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (7, 'Financiera Creditos del Sur', 'CREDISUR', '1712345678001', 'SA', 'Servicios financieros', 'Av. Amazonas 500', 'Quito', 'Ecuador', '022345678', 'atencion@credisur.com', 'www.credisur.com', 'ALTO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (8, 'Distribuidora de Alimentos Unidos', 'DIALIMENTOS', '0612345678001', 'CIA. LTDA.', 'Distribucion de alimentos', 'Sector Industrial', 'Babahoyo', 'Ecuador', '052456789', NULL, NULL, 'MEDIO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (9, 'Exportadora Bananera del Litoral', 'EXPOBANLIT', '0712345678001', 'SA', 'Exportacion de banano', 'Av. Principal', 'Machala', 'Ecuador', '072234567', 'export@expobanlit.com', 'www.expobanlit.com', 'MEDIO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (10, 'Servicios Logisticos Express', 'LOGEXPRESS', '2312345678001', 'CIA. LTDA.', 'Logistica y courier', 'Terminal Terrestre', 'Santo Domingo', 'Ecuador', '022567890', 'info@logexpress.ec', NULL, 'ALTO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (11, 'Inmobiliaria Terrenos del Ecuador', 'INMOTERR', '2412345678001', 'SA', 'Bienes raices', 'Av. Francisco de Orellana', 'Guayaquil', 'Ecuador', '042678901', 'ventas@inmoterr.com', 'www.inmoterr.com', 'MEDIO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (12, 'Compania de Taxis Ejecutivos', 'TAXIEJEC', '1312345678001', 'CIA. LTDA.', 'Transporte de pasajeros', 'Centro de Portoviejo', 'Portoviejo', 'Ecuador', '052567890', NULL, NULL, 'MEDIO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (13, 'Restaurant y Catering Delicias', 'DELICIASCATER', '0512345678001', 'UNIPERSONAL', 'Servicios de catering', 'Ciudadela Kennedy', 'Guayaquil', 'Ecuador', '042789012', 'pedidos@delicias.ec', NULL, 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (14, 'Ferreteria Industrial del Norte', 'FERRINORTE', '1012345678001', 'CIA. LTDA.', 'Venta de materiales', 'Panamericana Norte', 'Ibarra', 'Ecuador', '062234567', 'ventas@ferrinorte.com', NULL, 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (15, 'Clinica Medica Santa Maria', 'CLINICASM', '1112345678001', 'SA', 'Servicios de salud', 'Av. 10 de Agosto', 'Quito', 'Ecuador', '022678901', 'citas@clinicasm.com', 'www.clinicasm.com', 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (16, 'Universidad Tecnologica del Ecuador', 'UNITEC', '1712345679001', 'FUNDACION', 'Educacion superior', 'Campus Norte', 'Quito', 'Ecuador', '022789012', 'info@unitec.edu.ec', 'www.unitec.edu.ec', 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (17, 'Supermercados La Favorita', 'SUPERMAXI', '1791234568001', 'SA', 'Comercio minorista', 'Multiple locaciones', 'Quito', 'Ecuador', '022890123', 'atencion@supermaxi.com', 'www.supermaxi.com', 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (18, 'Banco del Austro', 'AUSTRO', '0190123456001', 'SA', 'Banca', 'Av. Gran Colombia', 'Cuenca', 'Ecuador', '072890123', 'info@bancodelaustro.com', 'www.bancodelaustro.com', 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (19, 'Farmacia Cruz Azul', 'CRUZAZUL', '0990123456001', 'CIA. LTDA.', 'Farmaceutica', 'Ciudadela Alborada', 'Guayaquil', 'Ecuador', '042901234', 'farmacias@cruzazul.ec', 'www.cruzazul.ec', 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas (id, razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, pais, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada, notas, fecha_creacion, fecha_actualizacion) VALUES (20, 'Telefonica Ecuador', 'MOVISTAR', '1790123456001', 'SA', 'Telecomunicaciones', 'Av. Republica', 'Quito', 'Ecuador', '022901234', 'atencion@movistar.ec', 'www.movistar.com.ec', 'BAJO', false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');


--
-- Data for Name: empresas_casos; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (1, 2, 1, 'Empresa fachada principal', 'Utilizada para facturacion ficticia', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (2, 2, 2, 'Empresa de transporte', 'Movimiento de mercancias sin registro real', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (3, 2, 3, 'Empresa fachada secundaria', 'Agricultura ficticia para justificar ingresos', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (4, 2, 5, 'Empresa constructora', 'Contratos inflados para lavar dinero', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (5, 1, 4, 'Empresa pesquera', 'Posible cobertura para transporte maritimo', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (6, 8, 6, 'Comercializadora investigada', 'Posible evasion de impuestos', '2026-04-28 14:43:31.695781');
INSERT INTO public.empresas_casos (id, id_caso, id_empresa, rol, descripcion, fecha_vinculacion) VALUES (7, 3, 7, 'Financiera sospechosa', 'Financiamiento de compra de vehiculos', '2026-04-28 14:43:31.695781');


--
-- Data for Name: eventos_timeline; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: evidencias; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (1, 1, 'HUELLA', 'Huella encontrada en paquete decomisado', 'HD-0026-Z', 'Bodega de evidencias Esmeraldas', '2021-05-20', 'Perito Lopez', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (2, 1, 'ADN', 'Muestra de sangre en vehiculo', 'ADN-0001-A', 'Laboratorio Nacional', '2021-04-15', 'Dra. Mora', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (3, 1, 'DOCUMENTO', 'Registros de embarque falsificados', 'DOC-001-2021', 'Fiscalia Esmeraldas', '2021-06-10', 'Fiscal Mendoza', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (4, 2, 'DOCUMENTO', 'Estados financieros alterados', 'DOC-002-2021', 'Fiscalia Guayaquil', '2021-08-25', 'Fiscal Alvarado', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (5, 2, 'DIGITAL', 'Disco duro con registros contables', 'DIG-001-2022', 'Laboratorio informatico', '2022-03-10', 'Perito informatico', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (6, 3, 'HUELLA', 'Huella en vehiculo robado recuperado', 'HD-0028-B', 'Bodega evidencias Quito', '2022-02-15', 'Perito Sanchez', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (7, 7, 'HUELLA', 'Huellas en escena del crimen', 'HD-0029-C, HD-0030-D', 'Bodega evidencias Duran', '2023-02-18', 'Perito Gonzalez', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (8, 7, 'ADN', 'Muestras de sangre multiple', 'ADN-0021-U, ADN-0022-V', 'Laboratorio Nacional', '2023-02-19', 'Dr. Perez', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (9, 9, 'ADN', 'Muestra en vehiculo de secuestro', 'ADN-0024-X', 'Laboratorio Criminalistica', '2023-08-21', 'Dra. Mora', NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.evidencias (id, id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por, cadena_custodia, fecha_creacion) VALUES (10, 5, 'ADN', 'Muestra biologica escena', 'ADN-0023-W', 'Laboratorio Nacional', '2022-05-15', 'Dr. Gomez', NULL, '2026-04-28 14:43:31.695781');


--
-- Data for Name: flyway_schema_history; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (1, '1', 'esquema usuarios auth', 'SQL', 'V1__esquema_usuarios_auth.sql', -1196346001, 'inteltrack', '2026-04-28 14:43:31.162141', 47, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (2, '2', 'esquema personas objetivos', 'SQL', 'V2__esquema_personas_objetivos.sql', -538424513, 'inteltrack', '2026-04-28 14:43:31.239726', 110, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (3, '3', 'esquema biometria', 'SQL', 'V3__esquema_biometria.sql', -1450707189, 'inteltrack', '2026-04-28 14:43:31.368622', 65, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (4, '4', 'esquema casos investigaciones', 'SQL', 'V4__esquema_casos_investigaciones.sql', -23822149, 'inteltrack', '2026-04-28 14:43:31.445005', 94, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (5, '5', 'esquema relaciones busqueda', 'SQL', 'V5__esquema_relaciones_busqueda.sql', -1487025270, 'inteltrack', '2026-04-28 14:43:31.555692', 70, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (6, '6', 'stored procedures', 'SQL', 'V6__stored_procedures.sql', 1143754857, 'inteltrack', '2026-04-28 14:43:31.648142', 11, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (7, '7', 'datos semilla', 'SQL', 'V7__datos_semilla.sql', 218125604, 'inteltrack', '2026-04-28 14:43:31.675754', 31, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (8, '8', 'esquema modulos avanzados', 'SQL', 'V8__esquema_modulos_avanzados.sql', -979255157, 'inteltrack', '2026-04-28 14:43:31.730128', 122, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (9, '9', 'adaptar investigaciones', 'SQL', 'V9__adaptar_investigaciones.sql', 1769831028, 'inteltrack', '2026-04-28 20:57:32.348358', 35, true);


--
-- Data for Name: historial_busquedas; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: historial_riesgo; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: huellas_dactilares; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (45, 'HUE-LAT-042-01', NULL, 'PULGAR_DERECHO', 'A7F3D2E1B9C4', NULL, 'BUENA', NULL, NULL, NULL, '2026-04-28 22:13:50.676659', NULL, '2026-04-28 22:13:50.676659', '2026-04-28 22:13:50.676659', NULL, 'CASO-2024-0042', NULL, 'Escena del crimen', NULL, 'Huella latente clara. NO pertenece a victima.', 'Mango cuchillo (arma homicida)', true, NULL);
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (46, 'HUE-REG-052-01', 52, 'PULGAR_DERECHO', 'A7F3D2E1B9C4', NULL, 'EXCELENTE', NULL, NULL, NULL, '2026-04-28 22:13:50.676659', NULL, '2026-04-28 22:13:50.676659', '2026-04-28 22:13:50.676659', NULL, NULL, NULL, 'Registro policial 2019', NULL, 'COINCIDE con latente CASO-2024-0042', NULL, false, NULL);
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (47, 'HUE-VIC-042-01', 55, 'PULGAR_DERECHO', 'B8E4C3F2A1D5', NULL, 'EXCELENTE', NULL, NULL, NULL, '2026-04-28 22:13:50.676659', NULL, '2026-04-28 22:13:50.676659', '2026-04-28 22:13:50.676659', NULL, 'CASO-2024-0042', NULL, 'Autopsia', NULL, 'Huella victima - DESCARTADA de arma', NULL, false, NULL);
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (1, 'HD-0001-A', 1, 'PULGAR_DERECHO', 'a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2', NULL, 'BUENA', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Martinez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (2, 'HD-0002-B', 1, 'INDICE_DERECHO', 'b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3', NULL, 'BUENA', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Martinez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (4, 'HD-0004-D', 3, 'PULGAR_DERECHO', 'd4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5', NULL, 'BUENA', 'Optico', 'Proceso judicial', 2, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (5, 'HD-0005-E', 4, 'INDICE_DERECHO', 'e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6', NULL, 'ACEPTABLE', 'Optico', 'Escena del crimen', 1, '2026-04-28 14:43:31.695781', 'Perito Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (7, 'HD-0007-G', 6, 'PULGAR_DERECHO', 'a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2', NULL, 'ACEPTABLE', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Paredes', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (10, 'HD-0010-J', 9, 'PULGAR_DERECHO', 'd4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5', NULL, 'ACEPTABLE', 'Optico', 'Registro voluntario', NULL, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (12, 'HD-0012-L', 11, 'PULGAR_DERECHO', 'f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7', NULL, 'ACEPTABLE', 'Optico', 'Escena del crimen', 1, '2026-04-28 14:43:31.695781', 'Perito Vera', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (14, 'HD-0014-N', 15, 'INDICE_DERECHO', 'h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9', NULL, 'ACEPTABLE', 'Optico', 'Registro voluntario', NULL, '2026-04-28 14:43:31.695781', 'Oficial Martinez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (16, 'HD-0016-P', 18, 'PULGAR_DERECHO', 'j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1', NULL, 'ACEPTABLE', 'Optico', 'Escena del crimen', 3, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (19, 'HD-0019-S', 24, 'PULGAR_DERECHO', 'm3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4', NULL, 'ACEPTABLE', 'Optico', 'Investigacion', 3, '2026-04-28 14:43:31.695781', 'Perito Paredes', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (21, 'HD-0021-U', 28, 'PULGAR_DERECHO', 'o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6', NULL, 'ACEPTABLE', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (23, 'HD-0023-W', 35, 'INDICE_DERECHO', 'q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8', NULL, 'ACEPTABLE', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (25, 'HD-0025-Y', 45, 'PULGAR_DERECHO', 's9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0', NULL, 'ACEPTABLE', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Perito Paredes', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (27, 'HD-0027-A', NULL, 'INDICE_DERECHO', 'y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3', NULL, 'ACEPTABLE', 'Optico', 'Escena del crimen', 1, '2026-04-28 14:43:31.695781', 'Perito Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (29, 'HD-0029-C', NULL, 'PULGAR_IZQUIERDO', 'a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5', NULL, 'ACEPTABLE', 'Optico', 'Escena del crimen', 7, '2026-04-28 14:43:31.695781', 'Perito Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_IZQUIERDO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (26, 'HD-0026-Z', NULL, 'PULGAR_DERECHO', 'x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2', NULL, 'DEFICIENTE', 'Optico', 'Escena del crimen', 1, '2026-04-28 14:43:31.695781', 'Perito Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.285237', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (28, 'HD-0028-B', NULL, 'MEDIO_DERECHO', 'z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4', NULL, 'DEFICIENTE', 'Optico', 'Vehiculo robado', 3, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.285237', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'MEDIO_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (3, 'HD-0003-C', 2, 'PULGAR_DERECHO', 'c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4', NULL, 'EXCELENTE', 'Capacitivo', 'Detencion', 1, '2026-04-28 14:43:31.695781', 'Perito Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:47.546494', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (17, 'HD-0017-Q', 20, 'INDICE_DERECHO', 'k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2', NULL, 'EXCELENTE', 'Capacitivo', 'Sentencia judicial', 14, '2026-04-28 14:43:31.695781', 'Perito Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:47.546494', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (6, 'HD-0006-F', 5, 'PULGAR_DERECHO', 'f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1', NULL, 'BUENA', 'Capacitivo', 'Detencion', 1, '2026-04-28 14:43:31.695781', 'Oficial Vera', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (8, 'HD-0008-H', 7, 'INDICE_DERECHO', 'b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3', NULL, 'BUENA', 'Capacitivo', 'Proceso judicial', 2, '2026-04-28 14:43:31.695781', 'Perito Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (9, 'HD-0009-I', 8, 'PULGAR_DERECHO', 'c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4', NULL, 'BUENA', 'Optico', 'Detencion', 2, '2026-04-28 14:43:31.695781', 'Oficial Martinez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (11, 'HD-0011-K', 10, 'INDICE_DERECHO', 'e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6', NULL, 'BUENA', 'Capacitivo', 'Detencion', NULL, '2026-04-28 14:43:31.695781', 'Oficial Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (13, 'HD-0013-M', 12, 'PULGAR_DERECHO', 'g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8', NULL, 'BUENA', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Paredes', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (15, 'HD-0015-O', 16, 'PULGAR_DERECHO', 'i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0', NULL, 'BUENA', 'Capacitivo', 'Detencion', 6, '2026-04-28 14:43:31.695781', 'Perito Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (18, 'HD-0018-R', 22, 'PULGAR_DERECHO', 'l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3', NULL, 'BUENA', 'Optico', 'Registro policial', NULL, '2026-04-28 14:43:31.695781', 'Oficial Vera', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (20, 'HD-0020-T', 26, 'INDICE_DERECHO', 'n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5', NULL, 'BUENA', 'Optico', 'Registro voluntario', NULL, '2026-04-28 14:43:31.695781', 'Oficial Martinez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (22, 'HD-0022-V', 30, 'PULGAR_DERECHO', 'p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7', NULL, 'BUENA', 'Capacitivo', 'Registro voluntario', NULL, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (24, 'HD-0024-X', 40, 'PULGAR_DERECHO', 'r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9', NULL, 'BUENA', 'Optico', 'Registro voluntario', NULL, '2026-04-28 14:43:31.695781', 'Oficial Vera', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (30, 'HD-0030-D', NULL, 'INDICE_DERECHO', 'b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6', NULL, 'BUENA', 'Capacitivo', 'Escena del crimen', 7, '2026-04-28 14:43:31.695781', 'Perito Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (34, 'HD-0034-H', NULL, 'INDICE_IZQUIERDO', 'f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0', NULL, 'BUENA', 'Optico', 'Escena del crimen', 6, '2026-04-28 14:43:31.695781', 'Perito Paredes', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_IZQUIERDO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (38, 'HD-0038-L', NULL, 'INDICE_DERECHO', 'j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4', NULL, 'BUENA', 'Capacitivo', 'Escena mineria ilegal', 13, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.281895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'INDICE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (31, 'HD-0031-E', NULL, 'PULGAR_DERECHO', 'c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7', NULL, 'ACEPTABLE', 'Optico', 'Escena secuestro', 9, '2026-04-28 14:43:31.695781', 'Perito Vera', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (33, 'HD-0033-G', NULL, 'PULGAR_DERECHO', 'e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9', NULL, 'ACEPTABLE', 'Optico', 'Documento falsificado', 4, '2026-04-28 14:43:31.695781', 'Perito Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (35, 'HD-0035-I', NULL, 'PULGAR_DERECHO', 'g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1', NULL, 'ACEPTABLE', 'Optico', 'Bodega allanada', 1, '2026-04-28 14:43:31.695781', 'Perito Martinez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (37, 'HD-0037-K', NULL, 'PULGAR_DERECHO', 'i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3', NULL, 'ACEPTABLE', 'Optico', 'Vehiculo sospechoso', 12, '2026-04-28 14:43:31.695781', 'Perito Vera', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (39, 'HD-0039-M', NULL, 'PULGAR_IZQUIERDO', 'k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5', NULL, 'ACEPTABLE', 'Optico', 'Frontera norte', 5, '2026-04-28 14:43:31.695781', 'Perito Lopez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.284573', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_IZQUIERDO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (32, 'HD-0032-F', NULL, 'ANULAR_DERECHO', 'd7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8', NULL, 'DEFICIENTE', 'Optico', 'Vehiculo abandonado', 3, '2026-04-28 14:43:31.695781', 'Perito Sanchez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.285237', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'ANULAR_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (36, 'HD-0036-J', NULL, 'MENIQUE_DERECHO', 'h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2', NULL, 'DEFICIENTE', 'Optico', 'Escena del crimen', 5, '2026-04-28 14:43:31.695781', 'Perito Gonzalez', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.285237', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'MENIQUE_DERECHO');
INSERT INTO public.huellas_dactilares (id, codigo_huella, id_persona, dedo, hash_minutiae, plantilla_base64, calidad, tipo_sensor, origen, id_caso_origen, fecha_registro, registrado_por, fecha_creacion, fecha_actualizacion, capturado_por, caso_referencia, fecha_captura, fuente, imagen_url, notas, ubicacion_escena, es_latente, tipo_huella) VALUES (40, 'HD-0040-N', NULL, 'PULGAR_DERECHO', 'l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6', NULL, 'DEFICIENTE', 'Optico', 'Oficina allanada', 10, '2026-04-28 14:43:31.695781', 'Perito Paredes', '2026-04-28 14:43:31.695781', '2026-04-28 21:26:42.285237', NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, 'PULGAR_DERECHO');


--
-- Data for Name: identidades_digitales; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: importaciones; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: investigacion_objetivos; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (1, 1, 'PERSONA', 1, NULL, 'Objetivo principal - Cabecilla', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (2, 1, 'PERSONA', 2, NULL, 'Segundo al mando', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (3, 1, 'PERSONA', 4, NULL, 'Operador zona norte', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (4, 1, 'PERSONA', 5, NULL, 'Logistica', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (5, 1, 'EMPRESA', NULL, 2, 'Empresa de transporte fachada', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (6, 2, 'PERSONA', 7, NULL, 'Cabeza visible empresas', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (7, 2, 'PERSONA', 3, NULL, 'Contador del esquema', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (8, 2, 'PERSONA', 8, NULL, 'Socia de empresas', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (9, 2, 'EMPRESA', NULL, 1, 'Empresa fachada principal', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (10, 2, 'EMPRESA', NULL, 5, 'Constructora investigada', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (11, 3, 'PERSONA', 18, NULL, 'Sospechoso principal', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (12, 3, 'PERSONA', 24, NULL, 'Posible complice', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (13, 4, 'PERSONA', 2, NULL, 'Patron similar a operaciones', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (14, 4, 'PERSONA', 11, NULL, 'Conductor identificado', false, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (15, 5, 'PERSONA', 4, NULL, 'Conexion zona costera', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.investigacion_objetivos (id, id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal, fecha_creacion) VALUES (16, 5, 'EMPRESA', NULL, 4, 'Empresa pesquera sospechosa', false, '2026-04-28 14:43:31.695781');


--
-- Data for Name: investigaciones; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (1, 'EXP-2024-001', 'Analisis Red Villacis-Zambrano', 'Investigacion de la estructura y operaciones de la red criminal liderada por Roberto Villacis y Miguel Zambrano', 'EN_ANALISIS', 3, 1, 'SECRETO', 'La red criminal presenta una estructura jerarquica bien definida con Villacis como cabeza visible y Zambrano como operador principal. Se identifican multiples capas de proteccion mediante empresas fachada y relaciones financieras complejas. Recomendacion: investigar flujos bancarios internacionales.', 92, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781', NULL, 'MEDIO', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (2, 'EXP-2024-002', 'Esquema Lavado Constructora Horizonte', 'Analisis del esquema de lavado de dinero mediante la constructora Horizonte Azul y empresas relacionadas', 'EN_ANALISIS', 3, 2, 'CONFIDENCIAL', 'El esquema utiliza sobrefacturacion de proyectos de construccion para introducir fondos ilicitos al sistema financiero. Se detectan transacciones sospechosas por mas de 5 millones de dolares en los ultimos 2 anos.', 85, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781', NULL, 'MEDIO', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (3, 'EXP-2024-003', 'Identificacion Red Vehiculos Robados', 'Investigacion para identificar a los responsables de la red de robo de vehiculos', 'ABIERTA', 3, 3, 'INTERNO', NULL, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781', NULL, 'MEDIO', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (4, 'EXP-2024-004', 'Perfilacion Victimas Secuestro Express', 'Analisis de patrones y perfilacion de los responsables de secuestros express en Samborondon', 'EN_ANALISIS', 2, 9, 'CONFIDENCIAL', 'Los secuestros siguen un patron claro: victimas de alto poder adquisitivo, horarios nocturnos, vehiculos de alta gama. Se identifican al menos 2 vehiculos recurrentes en vigilancia previa.', 78, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781', NULL, 'MEDIO', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (5, 'EXP-2024-005', 'Trazabilidad Narcotrafico Maritimo', 'Rastreo de rutas y conexiones del narcotrafico via maritima desde Puerto Bolivar', 'ABIERTA', 2, 12, 'SECRETO', NULL, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781', NULL, 'MEDIO', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (6, 'EXP-2024-00001', 'Analisis de Red de Lavado de Activos', 'Investigacion sobre transferencias sospechosas entre multiples cuentas bancarias', 'ABIERTA', 1, NULL, 'CONFIDENCIAL', NULL, NULL, NULL, '2026-04-28 20:57:32.366912', '2026-04-28 20:57:32.366912', 'Cap. Rodriguez', 'ALTO', '2026-03-29 20:57:32.366912', NULL, NULL, 'Se sospecha que la red utiliza empresas fantasma para lavar fondos de origen ilicito', NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (7, 'EXP-2024-00002', 'Seguimiento a Grupo Criminal Organizado', 'Monitoreo de actividades de banda dedicada al narcotrafico', 'EN_ANALISIS', 1, NULL, 'SECRETO', NULL, NULL, NULL, '2026-04-28 20:57:32.366912', '2026-04-28 20:57:32.366912', 'Tte. Martinez', 'CRITICO', '2026-03-14 20:57:32.366912', NULL, NULL, 'El grupo opera desde tres ciudades principales con rutas de distribucion establecidas', NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (8, 'EXP-2024-00003', 'Fraude Empresarial Sector Construccion', 'Investigacion de sobrefacturacion en contratos publicos', 'ABIERTA', 1, NULL, 'INTERNO', NULL, NULL, NULL, '2026-04-28 20:57:32.366912', '2026-04-28 20:57:32.366912', 'Sgt. Lopez', 'MEDIO', '2026-04-13 20:57:32.366912', NULL, NULL, 'Posible coima a funcionarios publicos para adjudicacion de contratos', NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (9, 'EXP-2024-00004', 'Red de Trafico de Personas', 'Operativo internacional contra trata de personas', 'EN_ANALISIS', 1, NULL, 'SECRETO', NULL, NULL, NULL, '2026-04-28 20:57:32.366912', '2026-04-28 20:57:32.366912', 'Mayor Gonzalez', 'CRITICO', '2026-02-27 20:57:32.366912', NULL, NULL, 'La red opera rutas desde paises vecinos con destino a Europa', NULL, NULL, NULL);
INSERT INTO public.investigaciones (id, numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia, recomendaciones_ia, fecha_creacion, fecha_actualizacion, lider_investigacion, prioridad, fecha_inicio, fecha_estimada_cierre, fecha_cierre, hipotesis, conclusiones, observaciones, creado_por) VALUES (10, 'EXP-2024-00005', 'Ciberdelitos Sector Financiero', 'Investigacion de ataques informaticos a entidades bancarias', 'ABIERTA', 1, NULL, 'CONFIDENCIAL', NULL, NULL, NULL, '2026-04-28 20:57:32.366912', '2026-04-28 20:57:32.366912', 'Ing. Perez', 'ALTO', '2026-04-21 20:57:32.366912', NULL, NULL, 'Los atacantes utilizan tecnicas avanzadas de phishing y malware', NULL, NULL, NULL);


--
-- Data for Name: linea_tiempo; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (1, 1, '2021-03-15 08:00:00', 'Inicio de investigacion', 'Se abre investigacion por denuncia anonima', 'HALLAZGO', 'Denuncia', 'ALTA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (2, 1, '2021-04-20 14:30:00', 'Interceptacion telefonica autorizada', 'Juez autoriza interceptacion de 5 lineas telefonicas', 'HALLAZGO', 'Orden judicial', 'CRITICA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (3, 1, '2021-06-10 09:15:00', 'Identificacion de estructura', 'Se identifica jerarquia de la organizacion', 'HALLAZGO', 'Analisis de inteligencia', 'ALTA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (4, 1, '2021-08-05 16:45:00', 'Decomiso de vehiculo', 'Vehiculo con compartimento secreto decomisado', 'INCIDENTE', 'Operativo policial', 'MEDIA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (5, 1, '2022-01-15 11:00:00', 'Detencion de operadores', 'Detenidos 3 operadores de nivel medio', 'INCIDENTE', 'Operativo', 'ALTA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (6, 2, '2021-06-20 10:00:00', 'Denuncia UAF', 'Unidad de Analisis Financiero reporta operaciones sospechosas', 'HALLAZGO', 'UAF', 'CRITICA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (7, 2, '2021-09-15 14:00:00', 'Analisis de flujos', 'Identificados flujos por $2M sin justificacion', 'HALLAZGO', 'Analisis financiero', 'ALTA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (8, 2, '2022-03-10 09:30:00', 'Allanamiento oficinas', 'Allanamiento de oficinas de Constructora Horizonte', 'INCIDENTE', 'Operativo fiscal', 'CRITICA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (9, 2, '2022-06-22 16:00:00', 'Incautacion documentos', 'Incautados 500 documentos y 3 computadoras', 'HALLAZGO', 'Allanamiento', 'ALTA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (10, 4, '2023-06-22 22:30:00', 'Primer secuestro reportado', 'Victima liberada tras pago de $5000', 'INCIDENTE', 'Denuncia victima', 'CRITICA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (11, 4, '2023-07-15 21:00:00', 'Segundo secuestro', 'Patron similar al primero', 'INCIDENTE', 'Denuncia', 'CRITICA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (12, 4, '2023-08-20 23:15:00', 'Tercer secuestro', 'Victima identifica vehiculo negro', 'INCIDENTE', 'Denuncia', 'ALTA', '2026-04-28 14:43:31.695781');
INSERT INTO public.linea_tiempo (id, id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia, fecha_creacion) VALUES (13, 4, '2023-10-05 10:00:00', 'Analisis de camaras', 'Identificado vehiculo en 2 de 3 casos', 'HALLAZGO', 'Camaras de seguridad', 'ALTA', '2026-04-28 14:43:31.695781');


--
-- Data for Name: perfiles_adn; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (2, 'ADN-0002-B', 2, '14,16', '17,19', '22,25', '12,15', '28,31', '15,18', '10,13', '10,13', '9,12', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Proceso judicial', 'Laboratorio Nacional Forense', 'Dr. Perez', 1, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,16;vWA:17,19;FGA:22,25;D8S1179:12,15', NULL, NULL, 'ADN-0002-B', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (3, 'ADN-0003-C', 3, '16,18', '15,17', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Investigacion', 'Laboratorio Criminalistica', 'Dra. Mora', 2, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,18;vWA:15,17;FGA:20,23;D8S1179:14,16', NULL, NULL, 'ADN-0003-C', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (4, 'ADN-0004-D', 4, '15,16', '16,20', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Detencion', 'Laboratorio Nacional Forense', 'Dr. Perez', 1, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,16;vWA:16,20;FGA:23,26;D8S1179:11,13', NULL, NULL, 'ADN-0004-D', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (5, 'ADN-0005-E', 5, '17,19', '14,16', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Criminalistica', 'Dra. Mora', 1, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:17,19;vWA:14,16;FGA:19,22;D8S1179:15,17', NULL, NULL, 'ADN-0005-E', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (6, 'ADN-0006-F', 6, '14,15', '18,20', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Registro policial', 'Laboratorio Nacional Forense', 'Dr. Gomez', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,15;vWA:18,20;FGA:24,27;D8S1179:10,12', NULL, NULL, 'ADN-0006-F', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (7, 'ADN-0007-G', 7, '16,17', '15,18', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Proceso judicial', 'Laboratorio Criminalistica', 'Dra. Mora', 2, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,17;vWA:15,18;FGA:21,24;D8S1179:13,15', NULL, NULL, 'ADN-0007-G', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (8, 'ADN-0008-H', 8, '15,18', '17,19', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', NULL, NULL, NULL, NULL, 'X,X', 'SALIVA', 'Investigacion', 'Laboratorio Nacional Forense', 'Dr. Perez', 2, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,18;vWA:17,19;FGA:22,25;D8S1179:12,14', NULL, NULL, 'ADN-0008-H', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (1, 'ADN-0001-A', 1, '15,17', '16,18', '21,24', '12,13', '29,30', '14,17', '11,12', '11,12', '10,11', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Detencion', 'Laboratorio Nacional Forense', 'Dr. Perez', 1, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:54:50.838101', NULL, NULL, NULL, NULL, 'D3S1358:15,17;vWA:16,18;FGA:21,24;D8S1179:12,13;D21S11:29,30;AMEL:X,Y', NULL, NULL, 'ADN-0001-A', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (9, 'ADN-0009-I', 9, '14,17', '16,18', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Registro voluntario', 'Laboratorio Criminalistica', 'Dr. Gomez', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,17;vWA:16,18;FGA:20,23;D8S1179:14,16', NULL, NULL, 'ADN-0009-I', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (10, 'ADN-0010-J', 10, '16,19', '14,17', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Investigacion', 'Laboratorio Nacional Forense', 'Dra. Mora', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,19;vWA:14,17;FGA:23,26;D8S1179:11,13', NULL, NULL, 'ADN-0010-J', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (11, 'ADN-0011-K', 11, '15,16', '18,20', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Criminalistica', 'Dr. Perez', 1, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,16;vWA:18,20;FGA:19,22;D8S1179:15,17', NULL, NULL, 'ADN-0011-K', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (12, 'ADN-0012-L', 12, '17,18', '15,17', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Registro policial', 'Laboratorio Nacional Forense', 'Dr. Gomez', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:17,18;vWA:15,17;FGA:24,27;D8S1179:10,12', NULL, NULL, 'ADN-0012-L', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (13, 'ADN-0013-M', 15, '14,16', '16,19', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', NULL, NULL, NULL, NULL, 'X,X', 'SANGRE', 'Proceso proteccion', 'Laboratorio Criminalistica', 'Dra. Mora', 5, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,16;vWA:16,19;FGA:21,24;D8S1179:13,15', NULL, NULL, 'ADN-0013-M', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (14, 'ADN-0014-N', 18, '15,17', '17,20', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Escena del crimen', 'Laboratorio Nacional Forense', 'Dr. Perez', 3, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,17;vWA:17,20;FGA:22,25;D8S1179:12,14', NULL, NULL, 'ADN-0014-N', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (15, 'ADN-0015-O', 20, '16,18', '14,16', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Sentencia judicial', 'Laboratorio Criminalistica', 'Dr. Gomez', 14, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,18;vWA:14,16;FGA:20,23;D8S1179:14,16', NULL, NULL, 'ADN-0015-O', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (16, 'ADN-0016-P', 22, '14,15', '18,21', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Testigo', 'Laboratorio Nacional Forense', 'Dra. Mora', 3, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,15;vWA:18,21;FGA:23,26;D8S1179:11,13', NULL, NULL, 'ADN-0016-P', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (17, 'ADN-0017-Q', 26, '17,19', '15,18', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Registro voluntario', 'Laboratorio Criminalistica', 'Dr. Perez', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:17,19;vWA:15,18;FGA:19,22;D8S1179:15,17', NULL, NULL, 'ADN-0017-Q', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (18, 'ADN-0018-R', 30, '15,16', '17,19', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Registro voluntario', 'Laboratorio Nacional Forense', 'Dr. Gomez', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,16;vWA:17,19;FGA:24,27;D8S1179:10,12', NULL, NULL, 'ADN-0018-R', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (21, 'ADN-0021-U', NULL, '15,17', '18,20', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Nacional Forense', 'Dr. Perez', 7, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,17;vWA:18,20;FGA:20,23;D8S1179:14,16', NULL, NULL, 'ADN-0021-U', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (19, 'ADN-0019-S', 35, '16,17', '16,18', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', NULL, NULL, NULL, NULL, 'X,X', 'SANGRE', 'Registro voluntario', 'Laboratorio Criminalistica', 'Dra. Mora', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,17;vWA:16,18;FGA:21,24;D8S1179:13,15', NULL, NULL, 'ADN-0019-S', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (20, 'ADN-0020-T', 40, '14,18', '14,17', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Registro voluntario', 'Laboratorio Nacional Forense', 'Dr. Perez', NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,18;vWA:14,17;FGA:22,25;D8S1179:12,14', NULL, NULL, 'ADN-0020-T', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (22, 'ADN-0022-V', NULL, '16,18', '15,17', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Criminalistica', 'Dra. Mora', 7, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,18;vWA:15,17;FGA:23,26;D8S1179:11,13', NULL, NULL, 'ADN-0022-V', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (23, 'ADN-0023-W', NULL, '14,16', '16,19', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', NULL, NULL, NULL, NULL, 'X,Y', 'SEMEN', 'Escena trata', 'Laboratorio Nacional Forense', 'Dr. Gomez', 5, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,16;vWA:16,19;FGA:19,22;D8S1179:15,17', NULL, NULL, 'ADN-0023-W', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (24, 'ADN-0024-X', NULL, '17,19', '17,20', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Vehiculo secuestro', 'Laboratorio Criminalistica', 'Dr. Perez', 9, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:17,19;vWA:17,20;FGA:24,27;D8S1179:10,12', NULL, NULL, 'ADN-0024-X', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (25, 'ADN-0025-Y', NULL, '15,16', '14,16', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', NULL, NULL, NULL, NULL, 'X,X', 'CABELLO', 'Escena del crimen', 'Laboratorio Nacional Forense', 'Dra. Mora', 6, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,16;vWA:14,16;FGA:21,24;D8S1179:13,15', NULL, NULL, 'ADN-0025-Y', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (26, 'ADN-0026-Z', NULL, '16,17', '18,21', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Embarcacion', 'Laboratorio Criminalistica', 'Dr. Gomez', 12, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,17;vWA:18,21;FGA:22,25;D8S1179:12,14', NULL, NULL, 'ADN-0026-Z', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (27, 'ADN-0027-A', NULL, '14,15', '15,18', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', NULL, NULL, NULL, NULL, 'X,Y', 'TEJIDO', 'Escena mineria', 'Laboratorio Nacional Forense', 'Dr. Perez', 13, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:14,15;vWA:15,18;FGA:20,23;D8S1179:14,16', NULL, NULL, 'ADN-0027-A', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (28, 'ADN-0028-B', NULL, '17,18', '17,19', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Escena corrupcion', 'Laboratorio Criminalistica', 'Dra. Mora', 10, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:17,18;vWA:17,19;FGA:23,26;D8S1179:11,13', NULL, NULL, 'ADN-0028-B', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (29, 'ADN-0029-C', NULL, '15,17', '16,18', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', NULL, NULL, NULL, NULL, 'X,X', 'CABELLO', 'Escena ciberdelito', 'Laboratorio Nacional Forense', 'Dr. Gomez', 11, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:15,17;vWA:16,18;FGA:19,22;D8S1179:15,17', NULL, NULL, 'ADN-0029-C', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (30, 'ADN-0030-D', NULL, '16,18', '14,17', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Contrabando', 'Laboratorio Criminalistica', 'Dr. Perez', 8, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:27:04.389176', NULL, NULL, NULL, NULL, 'D3S1358:16,18;vWA:14,17;FGA:24,27;D8S1179:10,12', NULL, NULL, 'ADN-0030-D', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (31, 'ADN-ESC-001', NULL, '17,19', '14,16', '23,25', '11,14', '28,31', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Escena homicidio bodega', NULL, NULL, 1, NULL, '2026-04-28 21:54:50.83398', '2026-04-28 21:54:50.83398', NULL, NULL, NULL, NULL, 'D3S1358:17,19;vWA:14,16;FGA:23,25;D8S1179:11,14;D21S11:28,31;AMEL:X,Y', NULL, NULL, 'ADN-ESC-001', true, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (32, 'ADN-ESC-002', NULL, '15,17', '16,18', '21,24', '12,13', '29,30', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Colilla cigarro en vehiculo', NULL, NULL, 3, NULL, '2026-04-28 21:54:50.83398', '2026-04-28 21:54:50.83398', NULL, NULL, NULL, NULL, 'D3S1358:15,17;vWA:16,18;FGA:21,24;D8S1179:12,13;D21S11:29,30;AMEL:X,Y', NULL, NULL, 'ADN-ESC-002', true, 'ACEPTABLE');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (33, 'ADN-ESC-003', NULL, '14,18', '15,19', '20,26', '10,15', '27,32', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,X', 'CABELLO', 'Cabello en mascara', NULL, NULL, 2, NULL, '2026-04-28 21:54:50.83398', '2026-04-28 21:54:50.83398', NULL, NULL, NULL, NULL, 'D3S1358:14,18;vWA:15,19;FGA:20,26;D8S1179:10,15;D21S11:27,32;AMEL:X,X', NULL, NULL, 'ADN-ESC-003', true, 'DEFICIENTE');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (34, 'ADN-ESC-004', NULL, '16,20', '17,17', '22,24', '13,14', '30,33', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Mancha en cuchillo', NULL, NULL, 5, NULL, '2026-04-28 21:54:50.83398', '2026-04-28 21:54:50.83398', NULL, NULL, NULL, NULL, 'D3S1358:16,20;vWA:17,17;FGA:22,24;D8S1179:13,14;D21S11:30,33;AMEL:X,Y', NULL, NULL, 'ADN-ESC-004', true, 'EXCELENTE');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (35, 'ADN-ESC-005', NULL, '15,17', '16,18', '21,24', '12,13', '29,30', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'TEJIDO', 'Tejido bajo unas victima', NULL, NULL, 1, NULL, '2026-04-28 21:54:50.83398', '2026-04-28 21:54:50.83398', NULL, NULL, NULL, NULL, 'D3S1358:15,17;vWA:16,18;FGA:21,24;D8S1179:12,13;D21S11:29,30;AMEL:X,Y', NULL, NULL, 'ADN-ESC-005', true, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (36, 'ADN-REG-031', 2, '18,20', '15,17', '24,26', '11,13', '28,30', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Registro policial', NULL, NULL, NULL, NULL, '2026-04-28 21:54:50.839877', '2026-04-28 21:54:50.839877', NULL, NULL, NULL, NULL, 'D3S1358:18,20;vWA:15,17;FGA:24,26;D8S1179:11,13;D21S11:28,30;AMEL:X,Y', NULL, NULL, 'ADN-REG-031', false, 'EXCELENTE');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (37, 'ADN-REG-032', 3, '14,16', '18,20', '22,25', '12,14', '29,31', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Registro voluntario', NULL, NULL, NULL, NULL, '2026-04-28 21:54:50.839877', '2026-04-28 21:54:50.839877', NULL, NULL, NULL, NULL, 'D3S1358:14,16;vWA:18,20;FGA:22,25;D8S1179:12,14;D21S11:29,31;AMEL:X,Y', NULL, NULL, 'ADN-REG-032', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (38, 'ADN-REG-033', 4, '16,20', '17,17', '22,24', '13,14', '30,33', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', 'Registro carcelario', NULL, NULL, NULL, NULL, '2026-04-28 21:54:50.839877', '2026-04-28 21:54:50.839877', NULL, NULL, NULL, NULL, 'D3S1358:16,20;vWA:17,17;FGA:22,24;D8S1179:13,14;D21S11:30,33;AMEL:X,Y', NULL, NULL, 'ADN-REG-033', false, 'EXCELENTE');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (39, 'ADN-REG-034', 5, '17,19', '14,16', '23,25', '11,14', '28,31', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', 'Registro detencion', NULL, NULL, NULL, NULL, '2026-04-28 21:54:50.839877', '2026-04-28 21:54:50.839877', NULL, NULL, NULL, NULL, 'D3S1358:17,19;vWA:14,16;FGA:23,25;D8S1179:11,14;D21S11:28,31;AMEL:X,Y', NULL, NULL, 'ADN-REG-034', false, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (40, 'ADN-VIC-042-01', 55, '15,17', '16,18', '21,24', '12,14', '29,30', '14,16', '11,13', '9,12', '10,11', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', NULL, 'Laboratorio Forense Nacional', NULL, NULL, NULL, '2026-04-28 22:13:00.975917', '2026-04-28 22:13:00.975917', 'CASO-2024-0042', 'Autopsia victima', NULL, NULL, NULL, NULL, NULL, NULL, false, 'EXCELENTE');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (41, 'ADN-ESC-042-01', NULL, '16,18', '14,17', '22,25', '11,13', '28,31', '15,18', '10,12', '8,11', '9,12', NULL, NULL, NULL, NULL, 'X,Y', 'SANGRE', NULL, 'Laboratorio Forense Nacional', NULL, NULL, NULL, '2026-04-28 22:13:00.978741', '2026-04-28 22:13:00.978741', 'CASO-2024-0042', 'Escena del crimen - Bodega 47', NULL, NULL, NULL, NULL, 'Manchas de sangre junto al cuerpo - NO PERTENECE A LA VICTIMA', NULL, true, 'BUENA');
INSERT INTO public.perfiles_adn (id, codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_d16s539, locus_th01, locus_tpox, locus_csf1po, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen, fecha_analisis, fecha_creacion, fecha_actualizacion, caso_referencia, fuente, haplogrupo_mt, haplogrupo_y, loci_str, notas, ubicacion_escena, codigo_muestra, es_muestra_escena, calidad) VALUES (42, 'ADN-REG-052', 52, '16,18', '14,17', '22,25', '11,13', '28,31', '15,18', '10,12', '8,11', '9,12', NULL, NULL, NULL, NULL, 'X,Y', 'SALIVA', NULL, 'Laboratorio Forense Nacional', NULL, NULL, NULL, '2026-04-28 22:13:00.979414', '2026-04-28 22:13:00.979414', NULL, 'Registro por antecedentes penales 2019', NULL, NULL, NULL, NULL, NULL, NULL, false, 'EXCELENTE');


--
-- Data for Name: perfiles_faciales; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: perfiles_riesgo; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: personas; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (1, 'Roberto Carlos', 'Villacis Andrade', 'El Patron, RC', '1701234567', NULL, '1975-03-15', 'Ecuatoriana', 'MASCULINO', 'Av. Amazonas N34-123', 'Quito', 'Ecuador', '0991234567', 'rc_villacis@mail.com', 'Empresario', 'CRITICO', 92, true, true, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (3, 'Pedro Luis', 'Intriago Delgado', 'El Contador', '1312345678', NULL, '1972-11-30', 'Ecuatoriana', 'MASCULINO', 'Calle Rocafuerte 456', 'Manta', 'Ecuador', '0998765432', 'pl_intriago@mail.com', 'Contador', 'CRITICO', 85, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (4, 'Carlos Andres', 'Velez Macias', 'Carlitos', '0812345678', NULL, '1985-04-18', 'Ecuatoriana', 'MASCULINO', 'Av. Principal S/N', 'Esmeraldas', 'Ecuador', '0976543210', NULL, 'Pescador', 'CRITICO', 90, true, true, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (5, 'Fernando Jose', 'Alcivar Bravo', 'El Flaco', '2312345678', NULL, '1978-09-05', 'Ecuatoriana', 'MASCULINO', 'Ciudadela Las Palmas', 'Santo Domingo', 'Ecuador', '0965432109', NULL, 'Transportista', 'CRITICO', 87, true, true, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (6, 'Luis Alberto', 'Cevallos Ponce', 'El Chino', '0712345678', NULL, '1982-01-20', 'Ecuatoriana', 'MASCULINO', 'Barrio Sur', 'Machala', 'Ecuador', '0954321098', 'lcevallos@mail.com', 'Agricultor', 'CRITICO', 83, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (7, 'Jorge Eduardo', 'Murillo Castro', 'El Gordo', '1712345670', NULL, '1970-06-12', 'Ecuatoriana', 'MASCULINO', 'Sector La Y', 'Quito', 'Ecuador', '0943210987', NULL, 'Importador', 'CRITICO', 91, true, true, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (8, 'Diana Patricia', 'Loor Mendoza', 'La Jefa', '1312345670', NULL, '1979-12-08', 'Ecuatoriana', 'FEMENINO', 'Urbanizacion Los Ceibos', 'Guayaquil', 'Ecuador', '0932109876', 'd.loor@mail.com', 'Empresaria', 'CRITICO', 86, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (9, 'Victor Manuel', 'Espinoza Reyes', 'El Doctor', '0912345670', NULL, '1968-02-28', 'Ecuatoriana', 'MASCULINO', 'Av. Francisco de Orellana', 'Guayaquil', 'Ecuador', '0921098765', 'vespinoza@mail.com', 'Medico', 'CRITICO', 79, true, true, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (10, 'Ramon Alberto', 'Quiroz Salazar', 'El Viejo', '0612345678', NULL, '1960-08-14', 'Ecuatoriana', 'MASCULINO', 'Sector Rural', 'Babahoyo', 'Ecuador', '0910987654', NULL, 'Ganadero', 'CRITICO', 84, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (11, 'Marco Antonio', 'Parrales Velez', 'Tony', '1712345671', NULL, '1988-05-25', 'Ecuatoriana', 'MASCULINO', 'Calle 10 de Agosto', 'Quito', 'Ecuador', '0998123456', 'mparrales@mail.com', 'Chofer', 'ALTO', 68, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (12, 'Sandra Lucia', 'Briones Garcia', 'La Negra', '0912345671', NULL, '1990-03-17', 'Ecuatoriana', 'FEMENINO', 'Sauces 8', 'Guayaquil', 'Ecuador', '0987123456', NULL, 'Ama de casa', 'ALTO', 62, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (13, 'Edison Fabricio', 'Tomala Pincay', 'El Ruso', '2412345678', NULL, '1986-09-30', 'Ecuatoriana', 'MASCULINO', 'Barrio Central', 'Santa Elena', 'Ecuador', '0976123456', 'etomala@mail.com', 'Pescador', 'ALTO', 71, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (14, 'Cristian David', 'Moreira Loor', NULL, '1312345671', NULL, '1992-07-08', 'Ecuatoriana', 'MASCULINO', 'Tarqui', 'Manta', 'Ecuador', '0965123456', NULL, 'Estibador', 'ALTO', 58, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (15, 'Ana Maria', 'Cedeno Zambrano', 'Anita', '0812345671', NULL, '1985-11-22', 'Ecuatoriana', 'FEMENINO', 'Av. Kennedy', 'Esmeraldas', 'Ecuador', '0954123456', 'acedeno@mail.com', 'Comerciante', 'ALTO', 65, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (16, 'Julio Cesar', 'Pluas Gonzalez', 'El Negro', '0712345671', NULL, '1983-04-05', 'Ecuatoriana', 'MASCULINO', 'Ciudadela Martha de Roldos', 'Guayaquil', 'Ecuador', '0943123456', NULL, 'Mecanico', 'ALTO', 69, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (17, 'Patricia Elena', 'Vaca Suarez', NULL, '1712345672', NULL, '1991-08-19', 'Ecuatoriana', 'FEMENINO', 'La Gasca', 'Quito', 'Ecuador', '0932123456', 'pvaca@mail.com', 'Secretaria', 'ALTO', 55, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (18, 'Darwin Alejandro', 'Bone Quijije', 'El Mono', '1312345672', NULL, '1989-02-14', 'Ecuatoriana', 'MASCULINO', 'Portoviejo Centro', 'Portoviejo', 'Ecuador', '0921123456', NULL, 'Agricultor', 'ALTO', 72, true, true, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (19, 'Gabriela Fernanda', 'Macias Alava', NULL, '0912345672', NULL, '1994-06-28', 'Ecuatoriana', 'FEMENINO', 'Urdesa', 'Guayaquil', 'Ecuador', '0910123456', 'gmacias@mail.com', 'Contadora', 'ALTO', 52, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (20, 'Ricardo Jose', 'Delgado Vera', 'El Cojo', '2312345671', NULL, '1977-10-03', 'Ecuatoriana', 'MASCULINO', 'Via Quevedo', 'Santo Domingo', 'Ecuador', '0999123456', NULL, 'Transportista', 'ALTO', 74, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (21, 'Mayra Alexandra', 'Chavez Mendoza', NULL, '0612345671', NULL, '1987-12-16', 'Ecuatoriana', 'FEMENINO', 'Centro', 'Babahoyo', 'Ecuador', '0988123456', 'mchavez@mail.com', 'Abogada', 'ALTO', 61, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (22, 'Kleber Antonio', 'Ponce Alcivar', 'El Tuerto', '0512345678', NULL, '1981-01-09', 'Ecuatoriana', 'MASCULINO', 'Sector Norte', 'Quevedo', 'Ecuador', '0977123456', NULL, 'Jornalero', 'ALTO', 67, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (23, 'Veronica Isabel', 'Reyes Moran', NULL, '1712345673', NULL, '1993-05-21', 'Ecuatoriana', 'FEMENINO', 'Cumbaya', 'Quito', 'Ecuador', '0966123456', 'vreyes@mail.com', 'Administradora', 'ALTO', 53, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (24, 'Byron Patricio', 'Saltos Guerrero', 'El Pelado', '0912345673', NULL, '1984-09-07', 'Ecuatoriana', 'MASCULINO', 'Duran', 'Duran', 'Ecuador', '0955123456', NULL, 'Soldador', 'ALTO', 70, true, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (25, 'Carmen Rocio', 'Veliz Carvajal', NULL, '1312345673', NULL, '1986-03-30', 'Ecuatoriana', 'FEMENINO', 'Bahia de Caraquez', 'Sucre', 'Ecuador', '0944123456', 'cveliz@mail.com', 'Profesora', 'ALTO', 56, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (26, 'Andres Felipe', 'Guerrero Lopez', NULL, '1712345674', NULL, '1995-07-14', 'Ecuatoriana', 'MASCULINO', 'La Floresta', 'Quito', 'Ecuador', '0933123456', 'aguerrero@mail.com', 'Ingeniero', 'MEDIO', 38, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (27, 'Lorena Beatriz', 'Santana Pino', NULL, '0912345674', NULL, '1990-11-26', 'Ecuatoriana', 'FEMENINO', 'Samborondon', 'Samborondon', 'Ecuador', '0922123456', 'lsantana@mail.com', 'Arquitecta', 'MEDIO', 32, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (28, 'Jefferson Paul', 'Anchundia Cevallos', NULL, '1312345674', NULL, '1988-04-08', 'Ecuatoriana', 'MASCULINO', 'Jipijapa', 'Jipijapa', 'Ecuador', '0911123456', NULL, 'Comerciante', 'MEDIO', 45, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (29, 'Mariuxi Paola', 'Figueroa Bravo', NULL, '0812345674', NULL, '1992-08-20', 'Ecuatoriana', 'FEMENINO', 'Quininde', 'Quininde', 'Ecuador', '0900123456', 'mfigueroa@mail.com', 'Enfermera', 'MEDIO', 28, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (30, 'Erick Alexander', 'Montalvo Pinos', NULL, '2312345674', NULL, '1987-12-05', 'Ecuatoriana', 'MASCULINO', 'La Concordia', 'La Concordia', 'Ecuador', '0989123456', NULL, 'Mecanico', 'MEDIO', 41, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (31, 'Silvia Margarita', 'Oyague Bermeo', NULL, '0712345674', NULL, '1985-06-18', 'Ecuatoriana', 'FEMENINO', 'Pasaje', 'Pasaje', 'Ecuador', '0978123456', 'soyague@mail.com', 'Comerciante', 'MEDIO', 35, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (32, 'Kevin Josue', 'Palacios Vera', NULL, '1712345675', NULL, '1996-02-28', 'Ecuatoriana', 'MASCULINO', 'Conocoto', 'Quito', 'Ecuador', '0967123456', 'kpalacios@mail.com', 'Estudiante', 'MEDIO', 29, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (33, 'Lissette Andrea', 'Burgos Mero', NULL, '0912345675', NULL, '1991-10-11', 'Ecuatoriana', 'FEMENINO', 'Milagro', 'Milagro', 'Ecuador', '0956123456', NULL, 'Vendedora', 'MEDIO', 42, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (34, 'Christian Mauricio', 'Arroyo Mendez', NULL, '1312345675', NULL, '1989-05-24', 'Ecuatoriana', 'MASCULINO', 'Chone', 'Chone', 'Ecuador', '0945123456', 'carroyo@mail.com', 'Agricultor', 'MEDIO', 37, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (35, 'Jenny Patricia', 'Solorzano Giler', NULL, '0612345674', NULL, '1993-09-06', 'Ecuatoriana', 'FEMENINO', 'Vinces', 'Vinces', 'Ecuador', '0934123456', 'jsolorzano@mail.com', 'Secretaria', 'MEDIO', 31, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (36, 'Oswaldo Enrique', 'Cano Briones', NULL, '0512345674', NULL, '1982-01-19', 'Ecuatoriana', 'MASCULINO', 'Ventanas', 'Ventanas', 'Ecuador', '0923123456', NULL, 'Ganadero', 'MEDIO', 48, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (37, 'Adriana Marcela', 'Villavicencio Cruz', NULL, '2412345674', NULL, '1994-03-07', 'Ecuatoriana', 'FEMENINO', 'Libertad', 'La Libertad', 'Ecuador', '0912223456', 'avillavicencio@mail.com', 'Recepcionista', 'MEDIO', 26, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (38, 'Roberto Stalin', 'Chila Angulo', NULL, '0812345675', NULL, '1986-07-22', 'Ecuatoriana', 'MASCULINO', 'San Lorenzo', 'San Lorenzo', 'Ecuador', '0901123456', NULL, 'Pescador', 'MEDIO', 44, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (39, 'Martha Cecilia', 'Baque Lindao', NULL, '0912345676', NULL, '1988-11-15', 'Ecuatoriana', 'FEMENINO', 'Playas', 'Playas', 'Ecuador', '0890123456', 'mbaque@mail.com', 'Comerciante', 'MEDIO', 33, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (40, 'Luis Fernando', 'Prado Suarez', NULL, '1712345676', NULL, '1990-04-28', 'Ecuatoriana', 'MASCULINO', 'Sangolqui', 'Sangolqui', 'Ecuador', '0989012345', 'lprado@mail.com', 'Tecnico', 'MEDIO', 39, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (41, 'Maria Jose', 'Romero Alvarado', NULL, '1712345677', NULL, '1997-08-10', 'Ecuatoriana', 'FEMENINO', 'Tumbaco', 'Quito', 'Ecuador', '0978012345', 'mjromero@mail.com', 'Estudiante', 'BAJO', 12, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (42, 'Diego Armando', 'Perez Gonzalez', NULL, '0912345677', NULL, '1998-02-22', 'Ecuatoriana', 'MASCULINO', 'Daule', 'Daule', 'Ecuador', '0967012345', 'dperez@mail.com', 'Estudiante', 'BAJO', 8, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (43, 'Estefania Nicole', 'Castro Vega', NULL, '1312345677', NULL, '1996-06-05', 'Ecuatoriana', 'FEMENINO', 'Calceta', 'Calceta', 'Ecuador', '0956012345', 'ecastro@mail.com', 'Diseñadora', 'BAJO', 15, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (44, 'Bryan Steven', 'Moreira Alava', NULL, '0712345677', NULL, '1999-10-18', 'Ecuatoriana', 'MASCULINO', 'Huaquillas', 'Huaquillas', 'Ecuador', '0945012345', NULL, 'Estudiante', 'BAJO', 5, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (45, 'Camila Fernanda', 'Vera Intriago', NULL, '2312345677', NULL, '1997-12-30', 'Ecuatoriana', 'FEMENINO', 'El Carmen', 'El Carmen', 'Ecuador', '0934012345', 'cvera@mail.com', 'Contadora', 'BAJO', 18, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (46, 'Sebastian Andres', 'Navarrete Loor', NULL, '0612345677', NULL, '1995-04-12', 'Ecuatoriana', 'MASCULINO', 'Buena Fe', 'Buena Fe', 'Ecuador', '0923012345', 'snavarrete@mail.com', 'Agronomo', 'BAJO', 10, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (47, 'Valentina Sofia', 'Mendoza Chavez', NULL, '0512345677', NULL, '1998-08-25', 'Ecuatoriana', 'FEMENINO', 'Valencia', 'Valencia', 'Ecuador', '0912012345', 'vmendoza@mail.com', 'Psicologa', 'BAJO', 7, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (48, 'Mateo Nicolas', 'Bravo Ponce', NULL, '2412345677', NULL, '1996-01-07', 'Ecuatoriana', 'MASCULINO', 'Salinas', 'Salinas', 'Ecuador', '0901012345', 'mbravo@mail.com', 'Chef', 'BAJO', 14, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (49, 'Isabella Antonella', 'Loor Velez', NULL, '0812345677', NULL, '1999-05-19', 'Ecuatoriana', 'FEMENINO', 'Atacames', 'Atacames', 'Ecuador', '0890012345', NULL, 'Estudiante', 'BAJO', 3, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (50, 'Martin Alejandro', 'Garcia Palacios', NULL, '1712345678', NULL, '1997-09-01', 'Ecuatoriana', 'MASCULINO', 'Puembo', 'Quito', 'Ecuador', '0989001234', 'mgarcia@mail.com', 'Ingeniero', 'BAJO', 11, false, false, NULL, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (2, 'Miguel Angel', 'Zambrano Moreira', 'El Tigre', '0912345678', NULL, '1980-07-22', 'Ecuatoriana', 'MASCULINO', 'Km 5.5 Via a Daule', 'Guayaquil', 'Ecuador', '0987654321', NULL, 'Comerciante', 'CRITICO', 88, true, true, NULL, 'VICTIMA - Caso CASO-2024-0042. Encontrado sin vida en bodega industrial. Heridas de arma blanca.', '2026-04-28 14:43:31.695781', '2026-04-28 22:10:53.229169');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (52, 'Marco Antonio', 'Villacis Ramos', NULL, '0987654321', NULL, '1990-03-10', 'Ecuatoriana', 'MASCULINO', 'Isla Trinitaria, Coop. 25 de Julio', 'Guayaquil', 'Ecuador', NULL, NULL, 'Sin ocupacion conocida', 'CRITICO', 0, true, false, NULL, 'SOSPECHOSO - Antecedentes por robo agravado y lesiones. Expareja de la esposa de la victima. ADN encontrado en escena.', '2026-04-28 22:10:53.240417', '2026-04-28 22:10:53.240417');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (53, 'Maria Elena', 'Suarez Gomez', NULL, '0923456789', NULL, '1988-11-25', 'Ecuatoriana', 'FEMENINO', 'Cdla. Los Ceibos, Mz 5 Villa 14', 'Guayaquil', 'Ecuador', NULL, NULL, 'Ama de casa', 'BAJO', 0, false, false, NULL, 'TESTIGO - Vecina de la victima. Declaro haber visto al sospechoso discutir con la victima 2 dias antes.', '2026-04-28 22:10:53.241492', '2026-04-28 22:10:53.241492');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (54, 'Carmen Lucia', 'Bravo Andrade', NULL, '0934567890', NULL, '1987-08-15', 'Ecuatoriana', 'FEMENINO', 'Cdla. Los Ceibos, Mz 5 Villa 12', 'Guayaquil', 'Ecuador', NULL, NULL, 'Contadora', 'MEDIO', 0, false, false, NULL, 'PERSONA DE INTERES - Esposa de la victima. Tuvo relacion previa con el sospechoso principal (Marco Villacis). Posible movil: crimen pasional.', '2026-04-28 22:10:53.242123', '2026-04-28 22:10:53.242123');
INSERT INTO public.personas (id, nombres, apellidos, alias, cedula, pasaporte, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, pais, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado, foto_url, notas, fecha_creacion, fecha_actualizacion) VALUES (55, 'Roberto Carlos', 'Mendoza Vera', NULL, '0901234567', NULL, '1985-06-20', 'Ecuatoriana', 'MASCULINO', 'Cdla. Los Ceibos, Mz 5 Villa 12', 'Guayaquil', 'Ecuador', NULL, NULL, 'Comerciante', 'BAJO', 0, false, false, NULL, 'VICTIMA - Caso CASO-2024-0042. Encontrado sin vida en bodega industrial. Multiples heridas de arma blanca.', '2026-04-28 22:11:14.308946', '2026-04-28 22:11:14.308946');


--
-- Data for Name: personas_casos; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (1, 1, 1, 'IMPUTADO', 'Presunto cabecilla de la organizacion', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (2, 1, 2, 'IMPUTADO', 'Segundo al mando, coordina operaciones', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (3, 1, 4, 'SOSPECHOSO', 'Operador logistico en Esmeraldas', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (4, 1, 5, 'SOSPECHOSO', 'Transportista de la organizacion', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (5, 1, 11, 'SOSPECHOSO', 'Conductor de la red', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (6, 2, 3, 'IMPUTADO', 'Contador que maquilla los estados financieros', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (7, 2, 7, 'IMPUTADO', 'Propietario de empresas fachada', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (8, 2, 8, 'IMPUTADO', 'Socia de empresas investigadas', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (9, 2, 9, 'SOSPECHOSO', 'Profesional que facilita transacciones', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (10, 2, 19, 'TESTIGO', 'Empleada con conocimiento de operaciones', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (11, 3, 18, 'SOSPECHOSO', 'Posible vinculo con desmantelamiento', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (12, 3, 24, 'SOSPECHOSO', 'Conocimiento de mecanica automotriz', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (13, 3, 22, 'TESTIGO', 'Vio movimientos sospechosos', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (14, 4, 9, 'SOSPECHOSO', 'Acceso a sistemas bancarios', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (15, 4, 19, 'COLABORADOR', 'Proporciono informacion relevante', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (16, 5, 4, 'IMPUTADO', 'Operador en la frontera', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (17, 5, 12, 'SOSPECHOSO', 'Posible reclutador', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (18, 5, 15, 'TESTIGO', 'Testigo protegido', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (19, 6, 6, 'SOSPECHOSO', 'Reportes de presencia en la zona', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (20, 6, 16, 'SOSPECHOSO', 'Vinculado a cobros', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (21, 7, 10, 'SOSPECHOSO', 'Conflicto comercial con la victima', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (22, 7, 1, 'SOSPECHOSO', 'Posible ordenante', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (23, 9, 2, 'SOSPECHOSO', 'Patrones similares a operaciones previas', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (24, 9, 11, 'SOSPECHOSO', 'Conductor identificado', '2026-04-28 14:43:31.695781');
INSERT INTO public.personas_casos (id, id_caso, id_persona, rol, descripcion, fecha_vinculacion) VALUES (25, 14, 20, 'CONDENADO', 'Sentenciado a 12 anos de prision', '2026-04-28 14:43:31.695781');


--
-- Data for Name: propiedades; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: registros_llamadas; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: relaciones_persona_empresa; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (1, 7, 1, 'Gerente General', 60.00, true, '2018-01-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (2, 8, 1, 'Socia', 40.00, true, '2018-01-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (3, 1, 2, 'Accionista Oculto', 70.00, true, '2019-03-20', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (4, 5, 2, 'Conductor', NULL, true, '2020-06-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (5, 3, 3, 'Contador', NULL, true, '2019-08-10', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (6, 10, 3, 'Propietario registrado', 80.00, true, '2017-05-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (7, 4, 4, 'Gerente de operaciones', 30.00, true, '2020-02-28', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (8, 2, 4, 'Socio oculto', 50.00, true, '2020-02-28', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (9, 1, 5, 'Inversionista', 45.00, true, '2021-01-10', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (10, 7, 5, 'Representante legal', NULL, true, '2021-01-10', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (11, 8, 6, 'Directora', 25.00, true, '2019-11-20', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (12, 9, 7, 'Asesor medico', NULL, false, '2020-03-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (13, 19, 7, 'Asistente administrativa', NULL, true, '2021-06-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (14, 11, 10, 'Conductor', NULL, true, '2022-01-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (15, 12, 10, 'Auxiliar logistico', NULL, true, '2022-03-20', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (16, 26, 16, 'Docente', NULL, true, '2019-08-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (17, 27, 17, 'Cajero', NULL, true, '2021-02-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (18, 31, 18, 'Asistente de credito', NULL, true, '2020-09-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (19, 36, 19, 'Farmaceutico', NULL, true, '2022-04-10', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (20, 41, 20, 'Ejecutiva de atencion', NULL, true, '2021-11-20', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (21, 28, 8, 'Repartidor', NULL, true, '2022-05-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (22, 29, 9, 'Obrero agricola', NULL, true, '2021-03-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (23, 33, 11, 'Recepcionista', NULL, true, '2022-08-10', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (24, 34, 12, 'Taxista', NULL, true, '2020-12-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (25, 37, 13, 'Mesero', NULL, false, '2021-06-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (26, 38, 14, 'Vendedor', NULL, true, '2022-01-20', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (27, 42, 15, 'Enfermera', NULL, true, '2021-09-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (28, 46, 16, 'Profesor adjunto', NULL, true, '2022-02-15', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (29, 47, 17, 'Supervisor de piso', NULL, true, '2020-07-01', NULL, NULL, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_persona_empresa (id, id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio, fecha_fin, notas, fecha_creacion) VALUES (30, 48, 18, 'Analista de riesgos', NULL, true, '2021-04-10', NULL, NULL, '2026-04-28 14:43:31.695781');


--
-- Data for Name: relaciones_personas; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (1, 1, 2, 'SOCIO_NEGOCIO', 'Socios en operaciones ilicitas', 'CONFIRMADO', 'Investigacion policial', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (2, 1, 3, 'SOCIO_NEGOCIO', 'Vinculo financiero', 'CONFIRMADO', 'Registros bancarios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (3, 1, 7, 'SOCIO_NEGOCIO', 'Socios en empresas', 'CONFIRMADO', 'Registro mercantil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (4, 2, 4, 'COMPLICE', 'Coordinacion operativa', 'PROBABLE', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (5, 2, 5, 'COMPLICE', 'Operaciones de transporte', 'CONFIRMADO', 'Interceptaciones', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (6, 4, 5, 'CONTACTO_CONOCIDO', 'Vistos juntos en multiples ocasiones', 'PROBABLE', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (7, 5, 11, 'LABORAL', 'Conductor para operaciones', 'CONFIRMADO', 'Testimonios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (8, 1, 11, 'COMPLICE', 'Bajo ordenes directas', 'PROBABLE', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (9, 3, 7, 'SOCIO_NEGOCIO', 'Contador de empresas', 'CONFIRMADO', 'Documentos', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (10, 3, 8, 'SOCIO_NEGOCIO', 'Manejo conjunto de empresas', 'CONFIRMADO', 'Registro mercantil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (11, 7, 8, 'ROMANTICA', 'Pareja sentimental', 'CONFIRMADO', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (12, 8, 9, 'CONTACTO_CONOCIDO', 'Reuniones frecuentes', 'PROBABLE', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (13, 7, 9, 'SOCIO_NEGOCIO', 'Transacciones medicas', 'SOSPECHOSO', 'Registros bancarios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (14, 6, 1, 'CONTACTO_CONOCIDO', 'Comunicaciones telefónicas', 'PROBABLE', 'Interceptaciones', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (15, 6, 16, 'COMPLICE', 'Operaciones de extorsion', 'PROBABLE', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (16, 10, 1, 'SOCIO_NEGOCIO', 'Negocios ganaderos', 'SOSPECHOSO', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (17, 10, 6, 'FAMILIAR', 'Primos', 'CONFIRMADO', 'Registros civiles', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (18, 18, 24, 'COMPLICE', 'Trabajan juntos en taller', 'PROBABLE', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (19, 18, 16, 'CONTACTO_CONOCIDO', 'Vistos en reuniones', 'SOSPECHOSO', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (20, 26, 27, 'FAMILIAR', 'Hermanos', 'CONFIRMADO', 'Registros civiles', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (21, 41, 42, 'FAMILIAR', 'Madre e hija', 'CONFIRMADO', 'Registros civiles', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (22, 45, 46, 'FAMILIAR', 'Esposos', 'CONFIRMADO', 'Registros civiles', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (23, 19, 8, 'LABORAL', 'Empleada en empresa', 'CONFIRMADO', 'Nomina', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (24, 19, 3, 'LABORAL', 'Trabaja con contador', 'CONFIRMADO', 'Testimonios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (25, 2, 6, 'MISMO_TELEFONO', 'Comparten linea telefonica', 'CONFIRMADO', 'Registros telefonicos', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (26, 4, 12, 'CONTACTO_CONOCIDO', 'Misma zona de operacion', 'PROBABLE', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (27, 5, 12, 'LABORAL', 'Transportistas', 'SOSPECHOSO', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (28, 1, 10, 'TRANSACCION_FINANCIERA', 'Transferencias bancarias', 'CONFIRMADO', 'Registros bancarios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (29, 2, 10, 'CONTACTO_CONOCIDO', 'Reuniones en Babahoyo', 'PROBABLE', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (30, 4, 12, 'COMPLICE', 'Operacion fronteriza', 'PROBABLE', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (31, 2, 11, 'COMPLICE', 'Conductor en secuestros', 'PROBABLE', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (32, 7, 3, 'MISMO_DOMICILIO', 'Oficinas en misma direccion', 'CONFIRMADO', 'Registros', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (33, 9, 7, 'TRANSACCION_FINANCIERA', 'Pagos por servicios', 'CONFIRMADO', 'Bancarios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (34, 20, 15, 'CONTACTO_CONOCIDO', 'Conocidos previo al crimen', 'CONFIRMADO', 'Juicio', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (35, 11, 12, 'CONTACTO_CONOCIDO', 'Trabajan misma ruta', 'PROBABLE', 'Testimonios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (36, 13, 14, 'FAMILIAR', 'Primos', 'CONFIRMADO', 'Civil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (37, 15, 16, 'CONTACTO_CONOCIDO', 'Vecinos', 'CONFIRMADO', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (38, 17, 18, 'LABORAL', 'Misma empresa', 'CONFIRMADO', 'Nomina', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (39, 21, 22, 'FAMILIAR', 'Cunados', 'CONFIRMADO', 'Civil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (40, 23, 24, 'CONTACTO_CONOCIDO', 'Amigos de infancia', 'CONFIRMADO', 'Testimonios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (41, 25, 26, 'LABORAL', 'Colegas de trabajo', 'CONFIRMADO', 'Nomina', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (42, 28, 29, 'FAMILIAR', 'Hermanos', 'CONFIRMADO', 'Civil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (43, 31, 32, 'ROMANTICA', 'Pareja', 'CONFIRMADO', 'Redes sociales', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (44, 33, 34, 'CONTACTO_CONOCIDO', 'Vecinos', 'CONFIRMADO', 'Testimonios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (45, 36, 37, 'LABORAL', 'Companeros universidad', 'CONFIRMADO', 'Registros', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (46, 38, 39, 'FAMILIAR', 'Primos', 'CONFIRMADO', 'Civil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (47, 43, 44, 'CONTACTO_CONOCIDO', 'Amigos', 'CONFIRMADO', 'Redes sociales', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (48, 47, 48, 'LABORAL', 'Misma oficina', 'CONFIRMADO', 'Nomina', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (49, 49, 50, 'FAMILIAR', 'Hermanos', 'CONFIRMADO', 'Civil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (50, 1, 4, 'COMUNICACION', 'Llamadas frecuentes', 'CONFIRMADO', 'Interceptaciones', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (51, 2, 7, 'TRANSACCION_FINANCIERA', 'Transferencias', 'CONFIRMADO', 'Bancarios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (52, 3, 9, 'SOCIO_NEGOCIO', 'Facturacion cruzada', 'PROBABLE', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (53, 6, 10, 'CONTACTO_CONOCIDO', 'Vistos juntos', 'SOSPECHOSO', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (54, 8, 10, 'TRANSACCION_FINANCIERA', 'Inversiones', 'PROBABLE', 'Bancarios', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (55, 1, 8, 'SOCIO_NEGOCIO', 'Participacion empresarial', 'CONFIRMADO', 'Mercantil', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (56, 2, 3, 'COMUNICACION', 'Coordinacion', 'CONFIRMADO', 'Interceptaciones', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (57, 4, 6, 'MISMO_TELEFONO', 'Linea compartida', 'CONFIRMADO', 'Telefonicos', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (58, 5, 6, 'CONTACTO_CONOCIDO', 'Zona comun', 'PROBABLE', 'Vigilancia', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (59, 9, 10, 'SOCIO_NEGOCIO', 'Negocios medicos', 'SOSPECHOSO', 'Investigacion', true, '2026-04-28 14:43:31.695781');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (60, 55, 54, 'FAMILIAR', 'CONYUGUE - Roberto Mendoza esta casado con Carmen Bravo', 'CONFIRMADO', 'Registro Civil', true, '2026-04-28 22:12:37.519303');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (61, 52, 54, 'ROMANTICA', 'EX-PAREJA - Marco Villacis tuvo relacion con Carmen Bravo antes del matrimonio. POSIBLE MOVIL DEL CRIMEN.', 'CONFIRMADO', 'Declaracion de testigos', true, '2026-04-28 22:12:37.523218');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (62, 53, 55, 'MISMO_DOMICILIO', 'VECINA - Maria Suarez vive junto a casa de la victima. Testigo clave.', 'CONFIRMADO', 'Verificacion de campo', true, '2026-04-28 22:12:37.526291');
INSERT INTO public.relaciones_personas (id, id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente, bidireccional, fecha_creacion) VALUES (63, 52, 55, 'CONTACTO_CONOCIDO', 'CONFLICTO - Marco Villacis fue visto discutiendo con Roberto Mendoza 2 dias antes del homicidio.', 'CONFIRMADO', 'Testimonio de vecina Maria Suarez', true, '2026-04-28 22:12:37.527019');


--
-- Data for Name: tokens_refresco; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (1, 1, '9fdf0d07-0c01-4747-bf94-54c858cdbbbc-9a3b547b-c4fd-446c-a4f4-883f0430eb79', '2026-05-05 15:03:56.046911', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:03:56.047007');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (2, 1, 'acf93d70-5f70-4a16-9006-17a08c5b7bd5-7bf6bf1d-ea1d-4cbe-9b51-af99aaedcd0a', '2026-05-05 15:04:28.555085', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:04:28.555111');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (3, 1, '0c1a3e10-3e59-4894-a367-3587e9b62061-61a014b8-6bc9-411f-a072-0ad636522ac9', '2026-05-05 15:04:35.805324', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:04:35.805351');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (4, 1, '3e943d81-96fd-41bc-9112-37cdea6265a8-b7c23086-8025-4a64-a3fd-d9ddcb8a11e7', '2026-05-05 15:04:44.068051', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:04:44.068076');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (5, 1, '24ec2cc9-6a45-4207-b2ce-4d2a2c2b3c6b-b50024e4-b363-49ee-841f-304d74e64cdf', '2026-05-05 15:04:51.271016', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:04:51.271044');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (6, 1, '1cd8a48e-46ff-4786-a152-0591344ec96d-c5804cde-b49c-491e-990f-0a20ad72ad6c', '2026-05-05 15:05:01.536682', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:05:01.536708');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (7, 1, 'b6017b8e-eba1-4b85-b603-f8f1d07cadad-b032d431-6cd0-4498-b482-2ce4a26bf530', '2026-05-05 15:05:16.058097', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:05:16.058123');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (8, 1, 'c7667758-e710-464b-ae72-c6c08fa7e3ab-d77898dc-da39-4fb6-9c25-fc974210ef67', '2026-05-05 15:05:35.884169', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:05:35.884194');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (9, 1, '9cf885c4-9877-4690-9393-eb09805dad7a-e835bad9-ff34-46c4-9241-1740d7000a38', '2026-05-05 15:06:03.431669', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:06:03.431695');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (10, 1, '4501e7ee-6ce1-402c-9336-c880ac30859d-f9b12062-c531-4b4f-8e1a-b66a5993072c', '2026-05-05 15:06:12.650037', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:06:12.650066');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (11, 1, '34a35cb7-3326-4951-9130-730ad07fc377-a3775592-b4e3-49ad-a21e-1a0d55165de5', '2026-05-05 15:06:52.023502', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:06:52.023526');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (12, 1, '3280cf52-3223-4d0e-8b6e-c1c07a0db197-cbe7c3da-4b8a-4254-9502-a0e1fe4aa5d8', '2026-05-05 15:10:25.974188', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:10:25.974274');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (13, 1, '3ea06aa1-20da-4aa5-9b97-fb6c7b6aa031-6bb09d1a-c3f1-4d2c-b6d8-a2a9b8dae0d6', '2026-05-05 15:10:37.307956', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:10:37.307983');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (14, 1, '8b82bb2e-b541-45fd-b5f5-93541f4edc4c-7de61e85-ac8f-49db-90c3-c4fd6cb786a0', '2026-05-05 15:10:44.464829', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:10:44.464855');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (15, 1, 'd9504df8-1f9a-483d-b0a8-f941be67be84-5b20980c-84ce-42fd-87ca-6ddfbff74675', '2026-05-05 15:33:15.080065', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 15:33:15.080149');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (16, 1, 'ccd5bd41-7638-4d8e-afc6-8aad503f37be-fd0ccc74-aa78-4c70-9bf3-036592295988', '2026-05-05 15:36:01.579234', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 15:36:01.579259');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (17, 1, 'bc5418c5-ea9c-4e42-80a8-5f71a67bd221-eceefcaf-3626-4dae-ba1e-8f09c0b304f9', '2026-05-05 18:33:23.876897', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 18:33:23.876983');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (18, 1, 'c1914b9b-6889-47d1-bc34-caa321863328-81136557-12be-428a-9e11-c4815f26f6e9', '2026-05-05 18:37:38.733404', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 18:37:38.73343');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (19, 1, '3cb7f32d-a43b-487f-99c4-35cae8e379d6-6b49c0f9-fa75-449a-959e-32bfec6c0199', '2026-05-05 18:39:34.058577', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 18:39:34.0586');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (20, 1, '83cfc56a-b347-4ee8-b095-d13d8744339c-4147bdd3-5ff9-4c2e-9a44-a842d72274bd', '2026-05-05 18:45:19.114241', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 18:45:19.114322');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (21, 1, '31d668b7-aee1-457e-ae10-bb44e17c306f-b48f40bf-2358-4fe0-966a-f7e55d5de41c', '2026-05-05 18:45:37.376726', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 18:45:37.376753');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (22, 1, '9201808b-1d96-4660-bfe7-169cc035c64d-f7462e89-edfc-4bde-ba74-d6eba5de51ad', '2026-05-05 18:45:43.975367', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 18:45:43.975392');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (23, 1, 'd24863a1-358a-4ab6-8ec0-252934d82636-aa2d66a0-df74-4d33-b87b-d56082617add', '2026-05-05 18:49:16.183091', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 18:49:16.183117');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (24, 1, '57943953-1236-4358-8ccd-efcf5f0fbb8e-2de1adbb-17ea-43b3-af10-6c024d1b68b0', '2026-05-05 20:36:35.309043', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 20:36:35.309128');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (25, 1, '12108270-3970-4c1e-a3a1-a078be3629c2-9df0b39f-e0b7-4a72-81aa-847f80d6f926', '2026-05-05 20:39:14.720704', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 20:39:14.720797');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (26, 1, '94a60e94-6ac8-4508-aa02-92e3be865741-c28333a2-07ac-4782-960e-5568d3308c76', '2026-05-05 21:03:17.887356', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:03:17.887433');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (27, 1, '6d069518-8d7c-47b9-b4ca-096af55eda26-a058853c-f6a3-4d36-b889-cdd90a7880ca', '2026-05-05 21:07:00.623523', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:07:00.623549');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (28, 1, '1cb36edf-a526-426c-981e-c8f0d45f948f-811cf171-061d-4a1a-95b1-236ed26c18ef', '2026-05-05 21:09:03.450899', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:03.450978');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (29, 1, '19f4dc72-e400-4b74-8c0e-e0ccd3646cf6-16b39db2-7525-4d54-a03b-a7147395f9d0', '2026-05-05 21:09:09.701616', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:09.701642');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (30, 1, 'b3230f7a-c2af-4850-a3d3-f87b343a665b-087770a4-d78d-4104-885b-23d39211f5a8', '2026-05-05 21:09:15.820225', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:15.820251');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (31, 1, '1e21bbe2-ef13-4efb-9197-cd804503e010-a33f3537-f399-4d45-bd50-ffe7a09794fe', '2026-05-05 21:09:23.994782', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:23.99481');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (32, 1, 'd49cd362-7953-4a53-b69c-fe1e1aded416-e9f14827-900d-4e2e-bb6a-52ecbb681043', '2026-05-05 21:09:29.107186', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:29.107214');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (33, 1, '9dee2bfd-104f-4e94-aa6a-33d41c34a9ce-54433e41-9a3f-400b-bc88-5f811a639f33', '2026-05-05 21:09:34.72973', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:34.729755');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (34, 1, '8eaae372-8313-4d4d-a44b-5ec1c1764a17-1c43b75b-3bc4-45fe-8566-e56086e0aae4', '2026-05-05 21:09:40.411364', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:09:40.411388');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (35, 1, 'ed5ba408-5077-4888-b723-39c4ee6a691f-3a805b37-7b95-4e36-abdc-76fbe48d5357', '2026-05-05 21:10:41.925505', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:10:41.925596');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (36, 1, '899c941b-8d19-4787-9c3c-32095109fee7-fa183736-176f-4702-8a5e-48fd9b0ad7e7', '2026-05-05 21:10:54.046367', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:10:54.046393');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (37, 1, 'b1330c8e-dc4a-4fa0-aa98-e5048ebed081-7d3945e7-d62b-4eda-9a56-1fc3b424e285', '2026-05-05 21:10:59.584074', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:10:59.584105');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (38, 1, 'a740f32a-fda3-4311-a993-e9d8da1ca510-cc9f09c9-b609-4904-ad1f-580c86ff4239', '2026-05-05 21:11:04.709394', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:11:04.709421');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (39, 1, 'ed5da2e3-82bc-49fd-a6b3-d84c9ef2ecf0-e27169a5-7357-46dd-af21-d2c402d932aa', '2026-05-05 21:13:45.504305', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:13:45.504335');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (40, 1, '958402c0-bef4-409f-9b2e-fc855b53b7fe-2f1f6800-592c-474a-835d-8fae87b368aa', '2026-05-05 21:16:47.035467', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:16:47.035496');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (41, 1, '0468f538-a594-4459-bce8-44ad85cd6bee-75f1bd66-c05b-4a90-9f51-f81d9c72127c', '2026-05-05 21:17:11.121237', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 21:17:11.121262');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (42, 1, '5d78d400-8885-4c4d-b7cb-9280275d46a1-22375924-340b-4523-84f4-f20bd025f522', '2026-05-05 21:22:52.39545', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:22:52.395535');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (43, 1, 'c32d8c22-3a00-423b-acc8-bd2d89e195a0-e6c70bde-3d70-41c7-95dd-48b12238d694', '2026-05-05 21:22:58.201231', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:22:58.201257');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (44, 1, '5985b835-6dc2-4a64-bd60-30d2bc5dc0bd-c3751950-6933-4e46-b9ea-48c1bba8aa55', '2026-05-05 21:25:01.343675', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:25:01.343701');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (45, 1, 'd4d0ba53-923c-44f2-a712-cda392c2ee1f-b90b0847-e251-403b-8dbd-9d0411f4c1b0', '2026-05-05 21:25:06.470049', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:25:06.470075');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (46, 1, 'cdb34253-ced0-44af-ad46-c9db57ad0218-12479352-efac-4bb3-8e44-b574c08cde7a', '2026-05-05 21:27:56.374185', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:27:56.374265');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (47, 1, '91683086-3785-445f-8204-1e559ae61e71-feb151e8-077d-4c24-86e8-a2ba16423004', '2026-05-05 21:43:43.115744', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:43:43.115842');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (48, 1, '53be1d81-9f24-40fc-a11f-6ccd66f248cf-81d414db-05fb-44fa-85bd-10a7524793b0', '2026-05-05 21:44:05.397693', false, '127.0.0.1', 'curl/7.81.0', '2026-04-28 21:44:05.397719');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (49, 1, 'aecb6e36-1365-4e0b-b53f-f0b048d1e544-3c4bf09e-259b-4c9a-8ef0-5f596ee508a6', '2026-05-05 21:44:35.657785', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 21:44:35.657807');
INSERT INTO public.tokens_refresco (id, id_usuario, token, fecha_expiracion, revocado, ip_origen, user_agent, fecha_creacion) VALUES (50, 1, '4efd1a3b-17fd-4002-8ba8-66ff8ab063c5-6636815e-979c-4238-b756-aa15bb03030f', '2026-05-05 22:02:49.61569', false, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36', '2026-04-28 22:02:49.61577');


--
-- Data for Name: ubicaciones_registro; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: usuarios; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.usuarios (id, nombre_usuario, nombre_completo, correo, contrasena_hash, rol, es_activo, ultimo_acceso, fecha_creacion, fecha_actualizacion) VALUES (2, 'supervisor', 'Abel Gomez c', 'supervisor@inteltrack.local', '$2a$10$sLo9CfClGDIe2deryGwne.JZu9aqLen/h9.8p4rG363hJOYv521Ai', 'SUPERVISOR', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:16:40.609927');
INSERT INTO public.usuarios (id, nombre_usuario, nombre_completo, correo, contrasena_hash, rol, es_activo, ultimo_acceso, fecha_creacion, fecha_actualizacion) VALUES (3, 'analista', 'Abel Gomez ', 'analista@inteltrack.local', '$2a$10$PUknfPUX7z9MW4QjH4Ci0OvknEeKNPP3qmHwgj0tpBGRwQyYs64AG', 'ANALISTA', true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 21:16:40.609927');
INSERT INTO public.usuarios (id, nombre_usuario, nombre_completo, correo, contrasena_hash, rol, es_activo, ultimo_acceso, fecha_creacion, fecha_actualizacion) VALUES (1, 'admin', 'Abel Sebastian Gomez', 'admin@inteltrack.local', '$2a$10$jG0OIHe7id4xCyVarrR7Le21H3LRDo.zbDteynGDnYZIoap/Qw/am', 'ADMINISTRADOR', true, '2026-04-28 22:02:49.634835', '2026-04-28 14:43:31.695781', '2026-04-28 22:02:49.491048');


--
-- Data for Name: vehiculos; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (1, 'PBA-1234', 'Toyota', 'Hilux', 2020, 'Blanco', 'Camioneta', 'JTFR1234567890123', 'MTR123456789', 1, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (2, 'GUA-5678', 'Chevrolet', 'D-Max', 2019, 'Negro', 'Camioneta', 'CHEV5678901234567', 'MTR567890123', 2, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (3, 'MNT-9012', 'Nissan', 'Frontier', 2021, 'Gris', 'Camioneta', 'NISS9012345678901', 'MTR901234567', 3, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (4, 'ESM-3456', 'Toyota', 'Land Cruiser', 2022, 'Negro', 'SUV', 'TOYO3456789012345', 'MTR345678901', 4, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (5, 'SDO-7890', 'Ford', 'Ranger', 2020, 'Azul', 'Camioneta', 'FORD7890123456789', 'MTR789012345', 5, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (6, 'MCH-1357', 'Chevrolet', 'Traverse', 2021, 'Blanco', 'SUV', 'CHEV1357924680135', 'MTR135792468', 6, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (7, 'QUI-2468', 'BMW', 'X5', 2022, 'Negro', 'SUV', 'BMWX2468013579246', 'MTR246801357', 7, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (8, 'GYE-3579', 'Mercedes', 'GLE', 2021, 'Plata', 'SUV', 'MERC3579246801357', 'MTR357924680', 8, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (9, 'GYE-4680', 'Audi', 'Q7', 2020, 'Negro', 'SUV', 'AUDI4680135792468', 'MTR468013579', 9, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (10, 'BBH-5791', 'Toyota', 'Prado', 2019, 'Blanco', 'SUV', 'TOYO5791357924680', 'MTR579135792', 10, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (11, 'QUI-6802', 'Hyundai', 'Tucson', 2022, 'Rojo', 'SUV', 'HYUN6802468013579', 'MTR680246801', 11, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (12, 'GYE-7913', 'Kia', 'Sportage', 2021, 'Gris', 'SUV', 'KIAX7913579246801', 'MTR791357924', 12, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (13, 'STE-8024', 'Nissan', 'X-Trail', 2020, 'Azul', 'SUV', 'NISS8024680135792', 'MTR802468013', 13, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (14, 'MNT-9135', 'Chevrolet', 'Aveo', 2019, 'Blanco', 'Sedan', 'CHEV9135792468013', 'MTR913579246', 14, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (15, 'ESM-0246', 'Toyota', 'Corolla', 2021, 'Gris', 'Sedan', 'TOYO0246801357924', 'MTR024680135', 15, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (16, 'QUI-1358', 'Hyundai', 'Accent', 2020, 'Negro', 'Sedan', 'HYUN1358024680135', 'MTR135802468', NULL, 1, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (17, 'GYE-2469', 'Kia', 'Rio', 2022, 'Rojo', 'Sedan', 'KIAX2469135802468', 'MTR246913580', NULL, 1, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (18, 'MCH-3570', 'Chevrolet', 'Spark', 2019, 'Amarillo', 'Hatchback', 'CHEV3570246913580', 'MTR357024691', NULL, 2, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (19, 'SDO-4681', 'Suzuki', 'Swift', 2021, 'Blanco', 'Hatchback', 'SUZU4681357024691', 'MTR468135702', NULL, 3, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (20, 'GYE-5792', 'Mazda', '3', 2020, 'Azul', 'Sedan', 'MAZD5792468135702', 'MTR579246813', 26, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (21, 'ROB-0001', 'Toyota', 'Hilux', 2022, 'Blanco', 'Camioneta', 'ROBO0001234567890', 'ROBO00012345', NULL, NULL, true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (22, 'ROB-0002', 'Chevrolet', 'D-Max', 2021, 'Negro', 'Camioneta', 'ROBO0002345678901', 'ROBO00023456', NULL, NULL, true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (23, 'ROB-0003', 'Ford', 'Ranger', 2020, 'Gris', 'Camioneta', 'ROBO0003456789012', 'ROBO00034567', NULL, NULL, true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (24, 'ROB-0004', 'Nissan', 'Frontier', 2022, 'Blanco', 'Camioneta', 'ROBO0004567890123', 'ROBO00045678', NULL, NULL, true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (25, 'ROB-0005', 'BMW', 'X5', 2021, 'Negro', 'SUV', 'ROBO0005678901234', 'ROBO00056789', NULL, NULL, true, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (26, 'ADD-1111', 'Volkswagen', 'Amarok', 2021, 'Gris', 'Camioneta', 'VOLK1111111111111', 'MTRVK1111111', 27, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (27, 'ADD-2222', 'Mitsubishi', 'L200', 2020, 'Rojo', 'Camioneta', 'MITS2222222222222', 'MTRMIT222222', 28, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (28, 'ADD-3333', 'Great Wall', 'Wingle', 2019, 'Blanco', 'Camioneta', 'GREA3333333333333', 'MTRGW3333333', 29, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (29, 'ADD-4444', 'JAC', 'T6', 2022, 'Negro', 'Camioneta', 'JACX4444444444444', 'MTRJAC444444', 30, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');
INSERT INTO public.vehiculos (id, placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado, notas, fecha_creacion, fecha_actualizacion) VALUES (30, 'ADD-5555', 'Renault', 'Duster', 2021, 'Azul', 'SUV', 'RENA5555555555555', 'MTRREN555555', 31, NULL, false, NULL, '2026-04-28 14:43:31.695781', '2026-04-28 14:43:31.695781');


--
-- Data for Name: zonas_interes; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Name: alertas_riesgo_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.alertas_riesgo_id_seq', 1, false);


--
-- Name: alias_personas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.alias_personas_id_seq', 1, false);


--
-- Name: auditoria_accesos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.auditoria_accesos_id_seq', 61, true);


--
-- Name: busquedas_faciales_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.busquedas_faciales_id_seq', 1, false);


--
-- Name: cache_busquedas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.cache_busquedas_id_seq', 1, false);


--
-- Name: casos_criminales_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.casos_criminales_id_seq', 15, true);


--
-- Name: casos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.casos_id_seq', 6, true);


--
-- Name: comparaciones_biometricas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.comparaciones_biometricas_id_seq', 1, false);


--
-- Name: comparaciones_faciales_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.comparaciones_faciales_id_seq', 1, false);


--
-- Name: empresas_casos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.empresas_casos_id_seq', 7, true);


--
-- Name: empresas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.empresas_id_seq', 20, true);


--
-- Name: eventos_timeline_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.eventos_timeline_id_seq', 1, false);


--
-- Name: evidencias_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.evidencias_id_seq', 10, true);


--
-- Name: historial_busquedas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.historial_busquedas_id_seq', 1, false);


--
-- Name: historial_riesgo_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.historial_riesgo_id_seq', 1, false);


--
-- Name: huellas_dactilares_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.huellas_dactilares_id_seq', 47, true);


--
-- Name: identidades_digitales_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.identidades_digitales_id_seq', 1, false);


--
-- Name: importaciones_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.importaciones_id_seq', 1, false);


--
-- Name: investigacion_objetivos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.investigacion_objetivos_id_seq', 16, true);


--
-- Name: investigaciones_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.investigaciones_id_seq', 10, true);


--
-- Name: linea_tiempo_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.linea_tiempo_id_seq', 13, true);


--
-- Name: perfiles_adn_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.perfiles_adn_id_seq', 42, true);


--
-- Name: perfiles_faciales_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.perfiles_faciales_id_seq', 1, false);


--
-- Name: perfiles_riesgo_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.perfiles_riesgo_id_seq', 1, false);


--
-- Name: personas_casos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.personas_casos_id_seq', 25, true);


--
-- Name: personas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.personas_id_seq', 55, true);


--
-- Name: propiedades_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.propiedades_id_seq', 1, false);


--
-- Name: registros_llamadas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.registros_llamadas_id_seq', 1, false);


--
-- Name: relaciones_persona_empresa_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.relaciones_persona_empresa_id_seq', 30, true);


--
-- Name: relaciones_personas_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.relaciones_personas_id_seq', 63, true);


--
-- Name: tokens_refresco_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tokens_refresco_id_seq', 50, true);


--
-- Name: ubicaciones_registro_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.ubicaciones_registro_id_seq', 1, false);


--
-- Name: usuarios_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.usuarios_id_seq', 4, true);


--
-- Name: vehiculos_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.vehiculos_id_seq', 30, true);


--
-- Name: zonas_interes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.zonas_interes_id_seq', 1, false);


--
-- Name: alertas_riesgo alertas_riesgo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alertas_riesgo
    ADD CONSTRAINT alertas_riesgo_pkey PRIMARY KEY (id);


--
-- Name: alias_personas alias_personas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alias_personas
    ADD CONSTRAINT alias_personas_pkey PRIMARY KEY (id);


--
-- Name: auditoria_accesos auditoria_accesos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.auditoria_accesos
    ADD CONSTRAINT auditoria_accesos_pkey PRIMARY KEY (id);


--
-- Name: busquedas_faciales busquedas_faciales_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.busquedas_faciales
    ADD CONSTRAINT busquedas_faciales_pkey PRIMARY KEY (id);


--
-- Name: cache_busquedas cache_busquedas_clave_cache_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cache_busquedas
    ADD CONSTRAINT cache_busquedas_clave_cache_key UNIQUE (clave_cache);


--
-- Name: cache_busquedas cache_busquedas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cache_busquedas
    ADD CONSTRAINT cache_busquedas_pkey PRIMARY KEY (id);


--
-- Name: casos_criminales casos_criminales_numero_caso_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.casos_criminales
    ADD CONSTRAINT casos_criminales_numero_caso_key UNIQUE (numero_caso);


--
-- Name: casos_criminales casos_criminales_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.casos_criminales
    ADD CONSTRAINT casos_criminales_pkey PRIMARY KEY (id);


--
-- Name: casos casos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.casos
    ADD CONSTRAINT casos_pkey PRIMARY KEY (id);


--
-- Name: comparaciones_biometricas comparaciones_biometricas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comparaciones_biometricas
    ADD CONSTRAINT comparaciones_biometricas_pkey PRIMARY KEY (id);


--
-- Name: comparaciones_faciales comparaciones_faciales_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comparaciones_faciales
    ADD CONSTRAINT comparaciones_faciales_pkey PRIMARY KEY (id);


--
-- Name: empresas_casos empresas_casos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas_casos
    ADD CONSTRAINT empresas_casos_pkey PRIMARY KEY (id);


--
-- Name: empresas empresas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas
    ADD CONSTRAINT empresas_pkey PRIMARY KEY (id);


--
-- Name: empresas empresas_ruc_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas
    ADD CONSTRAINT empresas_ruc_key UNIQUE (ruc);


--
-- Name: eventos_timeline eventos_timeline_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.eventos_timeline
    ADD CONSTRAINT eventos_timeline_pkey PRIMARY KEY (id);


--
-- Name: evidencias evidencias_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.evidencias
    ADD CONSTRAINT evidencias_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: historial_busquedas historial_busquedas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_busquedas
    ADD CONSTRAINT historial_busquedas_pkey PRIMARY KEY (id);


--
-- Name: historial_riesgo historial_riesgo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_riesgo
    ADD CONSTRAINT historial_riesgo_pkey PRIMARY KEY (id);


--
-- Name: huellas_dactilares huellas_dactilares_codigo_huella_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.huellas_dactilares
    ADD CONSTRAINT huellas_dactilares_codigo_huella_key UNIQUE (codigo_huella);


--
-- Name: huellas_dactilares huellas_dactilares_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.huellas_dactilares
    ADD CONSTRAINT huellas_dactilares_pkey PRIMARY KEY (id);


--
-- Name: identidades_digitales identidades_digitales_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.identidades_digitales
    ADD CONSTRAINT identidades_digitales_pkey PRIMARY KEY (id);


--
-- Name: importaciones importaciones_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.importaciones
    ADD CONSTRAINT importaciones_pkey PRIMARY KEY (id);


--
-- Name: investigacion_objetivos investigacion_objetivos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigacion_objetivos
    ADD CONSTRAINT investigacion_objetivos_pkey PRIMARY KEY (id);


--
-- Name: investigaciones investigaciones_numero_expediente_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigaciones
    ADD CONSTRAINT investigaciones_numero_expediente_key UNIQUE (numero_expediente);


--
-- Name: investigaciones investigaciones_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigaciones
    ADD CONSTRAINT investigaciones_pkey PRIMARY KEY (id);


--
-- Name: linea_tiempo linea_tiempo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linea_tiempo
    ADD CONSTRAINT linea_tiempo_pkey PRIMARY KEY (id);


--
-- Name: perfiles_adn perfiles_adn_codigo_adn_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_adn
    ADD CONSTRAINT perfiles_adn_codigo_adn_key UNIQUE (codigo_adn);


--
-- Name: perfiles_adn perfiles_adn_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_adn
    ADD CONSTRAINT perfiles_adn_pkey PRIMARY KEY (id);


--
-- Name: perfiles_faciales perfiles_faciales_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_faciales
    ADD CONSTRAINT perfiles_faciales_pkey PRIMARY KEY (id);


--
-- Name: perfiles_riesgo perfiles_riesgo_id_persona_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_riesgo
    ADD CONSTRAINT perfiles_riesgo_id_persona_key UNIQUE (id_persona);


--
-- Name: perfiles_riesgo perfiles_riesgo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_riesgo
    ADD CONSTRAINT perfiles_riesgo_pkey PRIMARY KEY (id);


--
-- Name: personas_casos personas_casos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas_casos
    ADD CONSTRAINT personas_casos_pkey PRIMARY KEY (id);


--
-- Name: personas personas_cedula_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas
    ADD CONSTRAINT personas_cedula_key UNIQUE (cedula);


--
-- Name: personas personas_pasaporte_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas
    ADD CONSTRAINT personas_pasaporte_key UNIQUE (pasaporte);


--
-- Name: personas personas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas
    ADD CONSTRAINT personas_pkey PRIMARY KEY (id);


--
-- Name: propiedades propiedades_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.propiedades
    ADD CONSTRAINT propiedades_pkey PRIMARY KEY (id);


--
-- Name: registros_llamadas registros_llamadas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.registros_llamadas
    ADD CONSTRAINT registros_llamadas_pkey PRIMARY KEY (id);


--
-- Name: relaciones_persona_empresa relaciones_persona_empresa_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_persona_empresa
    ADD CONSTRAINT relaciones_persona_empresa_pkey PRIMARY KEY (id);


--
-- Name: relaciones_personas relaciones_personas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_personas
    ADD CONSTRAINT relaciones_personas_pkey PRIMARY KEY (id);


--
-- Name: tokens_refresco tokens_refresco_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tokens_refresco
    ADD CONSTRAINT tokens_refresco_pkey PRIMARY KEY (id);


--
-- Name: tokens_refresco tokens_refresco_token_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tokens_refresco
    ADD CONSTRAINT tokens_refresco_token_key UNIQUE (token);


--
-- Name: ubicaciones_registro ubicaciones_registro_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ubicaciones_registro
    ADD CONSTRAINT ubicaciones_registro_pkey PRIMARY KEY (id);


--
-- Name: casos uk_9t9ebgkqac4ywa99c9nudj26r; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.casos
    ADD CONSTRAINT uk_9t9ebgkqac4ywa99c9nudj26r UNIQUE (numero_caso);


--
-- Name: historial_busquedas uk_k10y5uttj7gw0cyhee8tf6y92; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_busquedas
    ADD CONSTRAINT uk_k10y5uttj7gw0cyhee8tf6y92 UNIQUE (id_busqueda);


--
-- Name: personas_casos uq_persona_caso_rol; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas_casos
    ADD CONSTRAINT uq_persona_caso_rol UNIQUE (id_caso, id_persona, rol);


--
-- Name: relaciones_personas uq_relacion; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_personas
    ADD CONSTRAINT uq_relacion UNIQUE (id_persona_a, id_persona_b, tipo_relacion);


--
-- Name: usuarios usuarios_correo_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_correo_key UNIQUE (correo);


--
-- Name: usuarios usuarios_nombre_usuario_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_nombre_usuario_key UNIQUE (nombre_usuario);


--
-- Name: usuarios usuarios_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id);


--
-- Name: vehiculos vehiculos_numero_chasis_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vehiculos
    ADD CONSTRAINT vehiculos_numero_chasis_key UNIQUE (numero_chasis);


--
-- Name: vehiculos vehiculos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vehiculos
    ADD CONSTRAINT vehiculos_pkey PRIMARY KEY (id);


--
-- Name: vehiculos vehiculos_placa_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vehiculos
    ADD CONSTRAINT vehiculos_placa_key UNIQUE (placa);


--
-- Name: zonas_interes zonas_interes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.zonas_interes
    ADD CONSTRAINT zonas_interes_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: idx_adn_amelogenina; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_adn_amelogenina ON public.perfiles_adn USING btree (locus_amelogenina);


--
-- Name: idx_adn_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_adn_caso ON public.perfiles_adn USING btree (id_caso_origen);


--
-- Name: idx_adn_codigo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_adn_codigo ON public.perfiles_adn USING btree (codigo_adn);


--
-- Name: idx_adn_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_adn_persona ON public.perfiles_adn USING btree (id_persona);


--
-- Name: idx_adn_sin_identificar; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_adn_sin_identificar ON public.perfiles_adn USING btree (id_persona) WHERE (id_persona IS NULL);


--
-- Name: idx_alerta_activa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alerta_activa ON public.alertas_riesgo USING btree (activa);


--
-- Name: idx_alerta_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alerta_caso ON public.alertas_riesgo USING btree (id_caso);


--
-- Name: idx_alerta_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alerta_persona ON public.alertas_riesgo USING btree (id_persona);


--
-- Name: idx_alerta_severidad; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alerta_severidad ON public.alertas_riesgo USING btree (severidad);


--
-- Name: idx_alias_alias_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alias_alias_trgm ON public.alias_personas USING gin (alias public.gin_trgm_ops);


--
-- Name: idx_alias_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alias_persona ON public.alias_personas USING btree (id_persona);


--
-- Name: idx_auditoria_accion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_auditoria_accion ON public.auditoria_accesos USING btree (accion);


--
-- Name: idx_auditoria_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_auditoria_fecha ON public.auditoria_accesos USING btree (fecha_creacion);


--
-- Name: idx_auditoria_usuario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_auditoria_usuario ON public.auditoria_accesos USING btree (id_usuario);


--
-- Name: idx_busqueda_facial_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_busqueda_facial_fecha ON public.busquedas_faciales USING btree (fecha_busqueda);


--
-- Name: idx_busqueda_facial_mejor; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_busqueda_facial_mejor ON public.busquedas_faciales USING btree (mejor_coincidencia_id);


--
-- Name: idx_cache_clave; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_cache_clave ON public.cache_busquedas USING btree (clave_cache);


--
-- Name: idx_cache_expiracion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_cache_expiracion ON public.cache_busquedas USING btree (fecha_expiracion);


--
-- Name: idx_cache_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_cache_tipo ON public.cache_busquedas USING btree (tipo_busqueda);


--
-- Name: idx_casos_categoria; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_casos_categoria ON public.casos_criminales USING btree (categoria);


--
-- Name: idx_casos_ciudad; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_casos_ciudad ON public.casos_criminales USING btree (ciudad);


--
-- Name: idx_casos_estado; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_casos_estado ON public.casos_criminales USING btree (estado);


--
-- Name: idx_casos_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_casos_fecha ON public.casos_criminales USING btree (fecha_inicio);


--
-- Name: idx_casos_numero; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_casos_numero ON public.casos_criminales USING btree (numero_caso);


--
-- Name: idx_casos_prioridad; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_casos_prioridad ON public.casos_criminales USING btree (nivel_prioridad);


--
-- Name: idx_comp_facial_coincidencia; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comp_facial_coincidencia ON public.comparaciones_faciales USING btree (es_coincidencia);


--
-- Name: idx_comp_facial_referencia; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comp_facial_referencia ON public.comparaciones_faciales USING btree (id_perfil_referencia);


--
-- Name: idx_comp_facial_similitud; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comp_facial_similitud ON public.comparaciones_faciales USING btree (porcentaje_similitud);


--
-- Name: idx_comparaciones_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comparaciones_fecha ON public.comparaciones_biometricas USING btree (fecha_creacion);


--
-- Name: idx_comparaciones_muestra1; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comparaciones_muestra1 ON public.comparaciones_biometricas USING btree (id_muestra_1);


--
-- Name: idx_comparaciones_muestra2; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comparaciones_muestra2 ON public.comparaciones_biometricas USING btree (id_muestra_2);


--
-- Name: idx_comparaciones_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comparaciones_tipo ON public.comparaciones_biometricas USING btree (tipo_biometria);


--
-- Name: idx_empresas_casos_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_empresas_casos_caso ON public.empresas_casos USING btree (id_caso);


--
-- Name: idx_empresas_casos_empresa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_empresas_casos_empresa ON public.empresas_casos USING btree (id_empresa);


--
-- Name: idx_empresas_fachada; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_empresas_fachada ON public.empresas USING btree (es_empresa_fachada);


--
-- Name: idx_empresas_nivel_riesgo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_empresas_nivel_riesgo ON public.empresas USING btree (nivel_riesgo);


--
-- Name: idx_empresas_razon_social; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_empresas_razon_social ON public.empresas USING btree (razon_social);


--
-- Name: idx_empresas_ruc; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_empresas_ruc ON public.empresas USING btree (ruc);


--
-- Name: idx_evento_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_evento_caso ON public.eventos_timeline USING btree (id_caso);


--
-- Name: idx_evento_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_evento_fecha ON public.eventos_timeline USING btree (fecha_evento);


--
-- Name: idx_evento_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_evento_persona ON public.eventos_timeline USING btree (id_persona);


--
-- Name: idx_evidencias_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_evidencias_caso ON public.evidencias USING btree (id_caso);


--
-- Name: idx_evidencias_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_evidencias_tipo ON public.evidencias USING btree (tipo);


--
-- Name: idx_historial_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historial_fecha ON public.historial_busquedas USING btree (fecha_creacion);


--
-- Name: idx_historial_riesgo_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historial_riesgo_fecha ON public.historial_riesgo USING btree (fecha_calculo);


--
-- Name: idx_historial_riesgo_perfil; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historial_riesgo_perfil ON public.historial_riesgo USING btree (id_perfil_riesgo);


--
-- Name: idx_historial_termino; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historial_termino ON public.historial_busquedas USING btree (termino_busqueda);


--
-- Name: idx_historial_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historial_tipo ON public.historial_busquedas USING btree (tipo_busqueda);


--
-- Name: idx_historial_usuario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historial_usuario ON public.historial_busquedas USING btree (id_usuario);


--
-- Name: idx_huellas_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_huellas_caso ON public.huellas_dactilares USING btree (id_caso_origen);


--
-- Name: idx_huellas_codigo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_huellas_codigo ON public.huellas_dactilares USING btree (codigo_huella);


--
-- Name: idx_huellas_dedo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_huellas_dedo ON public.huellas_dactilares USING btree (dedo);


--
-- Name: idx_huellas_hash; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_huellas_hash ON public.huellas_dactilares USING btree (hash_minutiae);


--
-- Name: idx_huellas_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_huellas_persona ON public.huellas_dactilares USING btree (id_persona);


--
-- Name: idx_huellas_sin_identificar; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_huellas_sin_identificar ON public.huellas_dactilares USING btree (id_persona) WHERE (id_persona IS NULL);


--
-- Name: idx_identidades_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_identidades_persona ON public.identidades_digitales USING btree (id_persona);


--
-- Name: idx_identidades_plataforma; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_identidades_plataforma ON public.identidades_digitales USING btree (plataforma);


--
-- Name: idx_identidades_usuario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_identidades_usuario ON public.identidades_digitales USING btree (nombre_usuario);


--
-- Name: idx_importaciones_estado; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_importaciones_estado ON public.importaciones USING btree (estado);


--
-- Name: idx_importaciones_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_importaciones_fecha ON public.importaciones USING btree (fecha_creacion);


--
-- Name: idx_importaciones_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_importaciones_tipo ON public.importaciones USING btree (tipo_datos);


--
-- Name: idx_importaciones_usuario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_importaciones_usuario ON public.importaciones USING btree (id_usuario);


--
-- Name: idx_inv_objetivos_empresa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inv_objetivos_empresa ON public.investigacion_objetivos USING btree (id_empresa);


--
-- Name: idx_inv_objetivos_investigacion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inv_objetivos_investigacion ON public.investigacion_objetivos USING btree (id_investigacion);


--
-- Name: idx_inv_objetivos_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inv_objetivos_persona ON public.investigacion_objetivos USING btree (id_persona);


--
-- Name: idx_investigaciones_analista; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_investigaciones_analista ON public.investigaciones USING btree (id_analista);


--
-- Name: idx_investigaciones_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_investigaciones_caso ON public.investigaciones USING btree (id_caso_relacionado);


--
-- Name: idx_investigaciones_clasificacion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_investigaciones_clasificacion ON public.investigaciones USING btree (nivel_clasificacion);


--
-- Name: idx_investigaciones_estado; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_investigaciones_estado ON public.investigaciones USING btree (estado);


--
-- Name: idx_investigaciones_lider; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_investigaciones_lider ON public.investigaciones USING btree (lider_investigacion);


--
-- Name: idx_investigaciones_numero; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_investigaciones_numero ON public.investigaciones USING btree (numero_expediente);


--
-- Name: idx_linea_tiempo_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_linea_tiempo_fecha ON public.linea_tiempo USING btree (fecha_evento);


--
-- Name: idx_linea_tiempo_investigacion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_linea_tiempo_investigacion ON public.linea_tiempo USING btree (id_investigacion);


--
-- Name: idx_linea_tiempo_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_linea_tiempo_tipo ON public.linea_tiempo USING btree (tipo);


--
-- Name: idx_llamada_antena; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_antena ON public.registros_llamadas USING btree (antena_origen);


--
-- Name: idx_llamada_destino; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_destino ON public.registros_llamadas USING btree (numero_destino);


--
-- Name: idx_llamada_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_fecha ON public.registros_llamadas USING btree (fecha_llamada);


--
-- Name: idx_llamada_imei; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_imei ON public.registros_llamadas USING btree (imei_origen, imei_destino);


--
-- Name: idx_llamada_origen; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_origen ON public.registros_llamadas USING btree (numero_origen);


--
-- Name: idx_llamada_persona_destino; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_persona_destino ON public.registros_llamadas USING btree (id_persona_destino);


--
-- Name: idx_llamada_persona_origen; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_persona_origen ON public.registros_llamadas USING btree (id_persona_origen);


--
-- Name: idx_llamada_sospechosa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_llamada_sospechosa ON public.registros_llamadas USING btree (es_sospechosa);


--
-- Name: idx_perfil_facial_activo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_perfil_facial_activo ON public.perfiles_faciales USING btree (activo);


--
-- Name: idx_perfil_facial_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_perfil_facial_persona ON public.perfiles_faciales USING btree (id_persona);


--
-- Name: idx_perfil_riesgo_nivel; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_perfil_riesgo_nivel ON public.perfiles_riesgo USING btree (nivel_riesgo);


--
-- Name: idx_perfil_riesgo_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_perfil_riesgo_persona ON public.perfiles_riesgo USING btree (id_persona);


--
-- Name: idx_perfil_riesgo_puntuacion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_perfil_riesgo_puntuacion ON public.perfiles_riesgo USING btree (puntuacion_riesgo);


--
-- Name: idx_personas_alias_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_alias_trgm ON public.personas USING gin (alias public.gin_trgm_ops);


--
-- Name: idx_personas_apellidos_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_apellidos_trgm ON public.personas USING gin (apellidos public.gin_trgm_ops);


--
-- Name: idx_personas_casos_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_casos_caso ON public.personas_casos USING btree (id_caso);


--
-- Name: idx_personas_casos_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_casos_persona ON public.personas_casos USING btree (id_persona);


--
-- Name: idx_personas_casos_rol; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_casos_rol ON public.personas_casos USING btree (rol);


--
-- Name: idx_personas_cedula; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_cedula ON public.personas USING btree (cedula);


--
-- Name: idx_personas_ciudad; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_ciudad ON public.personas USING btree (ciudad);


--
-- Name: idx_personas_es_buscado; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_es_buscado ON public.personas USING btree (es_buscado);


--
-- Name: idx_personas_nivel_riesgo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_nivel_riesgo ON public.personas USING btree (nivel_riesgo);


--
-- Name: idx_personas_nombres; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_nombres ON public.personas USING btree (nombres, apellidos);


--
-- Name: idx_personas_nombres_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_nombres_trgm ON public.personas USING gin (nombres public.gin_trgm_ops);


--
-- Name: idx_personas_pasaporte; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_pasaporte ON public.personas USING btree (pasaporte);


--
-- Name: idx_personas_tiene_antecedentes; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personas_tiene_antecedentes ON public.personas USING btree (tiene_antecedentes);


--
-- Name: idx_propiedades_empresa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_propiedades_empresa ON public.propiedades USING btree (id_empresa);


--
-- Name: idx_propiedades_propietario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_propiedades_propietario ON public.propiedades USING btree (id_propietario);


--
-- Name: idx_rel_pe_actual; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rel_pe_actual ON public.relaciones_persona_empresa USING btree (es_actual);


--
-- Name: idx_rel_pe_empresa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rel_pe_empresa ON public.relaciones_persona_empresa USING btree (id_empresa);


--
-- Name: idx_rel_pe_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rel_pe_persona ON public.relaciones_persona_empresa USING btree (id_persona);


--
-- Name: idx_relaciones_confianza; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_relaciones_confianza ON public.relaciones_personas USING btree (nivel_confianza);


--
-- Name: idx_relaciones_persona_a; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_relaciones_persona_a ON public.relaciones_personas USING btree (id_persona_a);


--
-- Name: idx_relaciones_persona_b; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_relaciones_persona_b ON public.relaciones_personas USING btree (id_persona_b);


--
-- Name: idx_relaciones_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_relaciones_tipo ON public.relaciones_personas USING btree (tipo_relacion);


--
-- Name: idx_timeline_caso; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_timeline_caso ON public.eventos_timeline USING btree (id_caso);


--
-- Name: idx_timeline_coords; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_timeline_coords ON public.eventos_timeline USING btree (latitud, longitud);


--
-- Name: idx_timeline_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_timeline_fecha ON public.eventos_timeline USING btree (fecha_evento);


--
-- Name: idx_timeline_importancia; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_timeline_importancia ON public.eventos_timeline USING btree (importancia);


--
-- Name: idx_timeline_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_timeline_persona ON public.eventos_timeline USING btree (id_persona);


--
-- Name: idx_timeline_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_timeline_tipo ON public.eventos_timeline USING btree (tipo_evento);


--
-- Name: idx_tokens_expiracion; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tokens_expiracion ON public.tokens_refresco USING btree (fecha_expiracion);


--
-- Name: idx_tokens_token; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tokens_token ON public.tokens_refresco USING btree (token);


--
-- Name: idx_tokens_usuario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tokens_usuario ON public.tokens_refresco USING btree (id_usuario);


--
-- Name: idx_ubicacion_coords; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ubicacion_coords ON public.ubicaciones_registro USING btree (latitud, longitud);


--
-- Name: idx_ubicacion_fecha; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ubicacion_fecha ON public.ubicaciones_registro USING btree (fecha_registro);


--
-- Name: idx_ubicacion_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ubicacion_persona ON public.ubicaciones_registro USING btree (id_persona);


--
-- Name: idx_ubicacion_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ubicacion_tipo ON public.ubicaciones_registro USING btree (tipo_registro);


--
-- Name: idx_usuarios_activo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_usuarios_activo ON public.usuarios USING btree (es_activo);


--
-- Name: idx_usuarios_correo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_usuarios_correo ON public.usuarios USING btree (correo);


--
-- Name: idx_usuarios_nombre_usuario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_usuarios_nombre_usuario ON public.usuarios USING btree (nombre_usuario);


--
-- Name: idx_usuarios_rol; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_usuarios_rol ON public.usuarios USING btree (rol);


--
-- Name: idx_vehiculos_chasis; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_vehiculos_chasis ON public.vehiculos USING btree (numero_chasis);


--
-- Name: idx_vehiculos_placa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_vehiculos_placa ON public.vehiculos USING btree (placa);


--
-- Name: idx_vehiculos_propietario; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_vehiculos_propietario ON public.vehiculos USING btree (id_propietario);


--
-- Name: idx_vehiculos_robado; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_vehiculos_robado ON public.vehiculos USING btree (es_robado);


--
-- Name: idx_zona_activa; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_zona_activa ON public.zonas_interes USING btree (activa);


--
-- Name: idx_zona_coords; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_zona_coords ON public.zonas_interes USING btree (latitud_centro, longitud_centro);


--
-- Name: idx_zona_tipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_zona_tipo ON public.zonas_interes USING btree (tipo_zona);


--
-- Name: perfiles_adn trg_adn_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_adn_fecha BEFORE UPDATE ON public.perfiles_adn FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: cache_busquedas trg_cache_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_cache_fecha BEFORE UPDATE ON public.cache_busquedas FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: casos_criminales trg_casos_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_casos_fecha BEFORE UPDATE ON public.casos_criminales FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: empresas trg_empresas_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_empresas_fecha BEFORE UPDATE ON public.empresas FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: huellas_dactilares trg_huellas_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_huellas_fecha BEFORE UPDATE ON public.huellas_dactilares FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: importaciones trg_importaciones_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_importaciones_fecha BEFORE UPDATE ON public.importaciones FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: investigaciones trg_investigaciones_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_investigaciones_fecha BEFORE UPDATE ON public.investigaciones FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: personas trg_personas_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_personas_fecha BEFORE UPDATE ON public.personas FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: propiedades trg_propiedades_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_propiedades_fecha BEFORE UPDATE ON public.propiedades FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: usuarios trg_usuarios_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_usuarios_fecha BEFORE UPDATE ON public.usuarios FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: vehiculos trg_vehiculos_fecha; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_vehiculos_fecha BEFORE UPDATE ON public.vehiculos FOR EACH ROW EXECUTE FUNCTION public.trg_actualizar_fecha();


--
-- Name: alertas_riesgo alertas_riesgo_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alertas_riesgo
    ADD CONSTRAINT alertas_riesgo_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: alias_personas alias_personas_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alias_personas
    ADD CONSTRAINT alias_personas_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id) ON DELETE CASCADE;


--
-- Name: auditoria_accesos auditoria_accesos_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.auditoria_accesos
    ADD CONSTRAINT auditoria_accesos_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id);


--
-- Name: busquedas_faciales busquedas_faciales_mejor_coincidencia_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.busquedas_faciales
    ADD CONSTRAINT busquedas_faciales_mejor_coincidencia_id_fkey FOREIGN KEY (mejor_coincidencia_id) REFERENCES public.perfiles_faciales(id);


--
-- Name: comparaciones_faciales comparaciones_faciales_id_perfil_comparado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comparaciones_faciales
    ADD CONSTRAINT comparaciones_faciales_id_perfil_comparado_fkey FOREIGN KEY (id_perfil_comparado) REFERENCES public.perfiles_faciales(id);


--
-- Name: comparaciones_faciales comparaciones_faciales_id_perfil_referencia_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comparaciones_faciales
    ADD CONSTRAINT comparaciones_faciales_id_perfil_referencia_fkey FOREIGN KEY (id_perfil_referencia) REFERENCES public.perfiles_faciales(id);


--
-- Name: empresas_casos empresas_casos_id_caso_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas_casos
    ADD CONSTRAINT empresas_casos_id_caso_fkey FOREIGN KEY (id_caso) REFERENCES public.casos_criminales(id) ON DELETE CASCADE;


--
-- Name: empresas_casos empresas_casos_id_empresa_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empresas_casos
    ADD CONSTRAINT empresas_casos_id_empresa_fkey FOREIGN KEY (id_empresa) REFERENCES public.empresas(id) ON DELETE CASCADE;


--
-- Name: eventos_timeline eventos_timeline_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.eventos_timeline
    ADD CONSTRAINT eventos_timeline_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: evidencias evidencias_id_caso_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.evidencias
    ADD CONSTRAINT evidencias_id_caso_fkey FOREIGN KEY (id_caso) REFERENCES public.casos_criminales(id) ON DELETE CASCADE;


--
-- Name: perfiles_adn fk_adn_caso; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_adn
    ADD CONSTRAINT fk_adn_caso FOREIGN KEY (id_caso_origen) REFERENCES public.casos_criminales(id);


--
-- Name: huellas_dactilares fk_huellas_caso; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.huellas_dactilares
    ADD CONSTRAINT fk_huellas_caso FOREIGN KEY (id_caso_origen) REFERENCES public.casos_criminales(id);


--
-- Name: caso_etiquetas fkpan3at27pmnm9nng97aej9nkh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.caso_etiquetas
    ADD CONSTRAINT fkpan3at27pmnm9nng97aej9nkh FOREIGN KEY (caso_id) REFERENCES public.casos(id);


--
-- Name: historial_busquedas historial_busquedas_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_busquedas
    ADD CONSTRAINT historial_busquedas_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id);


--
-- Name: historial_riesgo historial_riesgo_id_perfil_riesgo_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historial_riesgo
    ADD CONSTRAINT historial_riesgo_id_perfil_riesgo_fkey FOREIGN KEY (id_perfil_riesgo) REFERENCES public.perfiles_riesgo(id);


--
-- Name: huellas_dactilares huellas_dactilares_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.huellas_dactilares
    ADD CONSTRAINT huellas_dactilares_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: identidades_digitales identidades_digitales_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.identidades_digitales
    ADD CONSTRAINT identidades_digitales_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id) ON DELETE CASCADE;


--
-- Name: importaciones importaciones_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.importaciones
    ADD CONSTRAINT importaciones_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id);


--
-- Name: investigacion_objetivos investigacion_objetivos_id_empresa_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigacion_objetivos
    ADD CONSTRAINT investigacion_objetivos_id_empresa_fkey FOREIGN KEY (id_empresa) REFERENCES public.empresas(id);


--
-- Name: investigacion_objetivos investigacion_objetivos_id_investigacion_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigacion_objetivos
    ADD CONSTRAINT investigacion_objetivos_id_investigacion_fkey FOREIGN KEY (id_investigacion) REFERENCES public.investigaciones(id) ON DELETE CASCADE;


--
-- Name: investigacion_objetivos investigacion_objetivos_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigacion_objetivos
    ADD CONSTRAINT investigacion_objetivos_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: investigaciones investigaciones_id_analista_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigaciones
    ADD CONSTRAINT investigaciones_id_analista_fkey FOREIGN KEY (id_analista) REFERENCES public.usuarios(id);


--
-- Name: investigaciones investigaciones_id_caso_relacionado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.investigaciones
    ADD CONSTRAINT investigaciones_id_caso_relacionado_fkey FOREIGN KEY (id_caso_relacionado) REFERENCES public.casos_criminales(id);


--
-- Name: linea_tiempo linea_tiempo_id_investigacion_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linea_tiempo
    ADD CONSTRAINT linea_tiempo_id_investigacion_fkey FOREIGN KEY (id_investigacion) REFERENCES public.investigaciones(id) ON DELETE CASCADE;


--
-- Name: perfiles_adn perfiles_adn_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_adn
    ADD CONSTRAINT perfiles_adn_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: perfiles_faciales perfiles_faciales_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_faciales
    ADD CONSTRAINT perfiles_faciales_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: perfiles_riesgo perfiles_riesgo_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.perfiles_riesgo
    ADD CONSTRAINT perfiles_riesgo_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: personas_casos personas_casos_id_caso_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas_casos
    ADD CONSTRAINT personas_casos_id_caso_fkey FOREIGN KEY (id_caso) REFERENCES public.casos_criminales(id) ON DELETE CASCADE;


--
-- Name: personas_casos personas_casos_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personas_casos
    ADD CONSTRAINT personas_casos_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id) ON DELETE CASCADE;


--
-- Name: propiedades propiedades_id_empresa_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.propiedades
    ADD CONSTRAINT propiedades_id_empresa_fkey FOREIGN KEY (id_empresa) REFERENCES public.empresas(id);


--
-- Name: propiedades propiedades_id_propietario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.propiedades
    ADD CONSTRAINT propiedades_id_propietario_fkey FOREIGN KEY (id_propietario) REFERENCES public.personas(id);


--
-- Name: relaciones_persona_empresa relaciones_persona_empresa_id_empresa_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_persona_empresa
    ADD CONSTRAINT relaciones_persona_empresa_id_empresa_fkey FOREIGN KEY (id_empresa) REFERENCES public.empresas(id) ON DELETE CASCADE;


--
-- Name: relaciones_persona_empresa relaciones_persona_empresa_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_persona_empresa
    ADD CONSTRAINT relaciones_persona_empresa_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id) ON DELETE CASCADE;


--
-- Name: relaciones_personas relaciones_personas_id_persona_a_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_personas
    ADD CONSTRAINT relaciones_personas_id_persona_a_fkey FOREIGN KEY (id_persona_a) REFERENCES public.personas(id) ON DELETE CASCADE;


--
-- Name: relaciones_personas relaciones_personas_id_persona_b_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.relaciones_personas
    ADD CONSTRAINT relaciones_personas_id_persona_b_fkey FOREIGN KEY (id_persona_b) REFERENCES public.personas(id) ON DELETE CASCADE;


--
-- Name: tokens_refresco tokens_refresco_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tokens_refresco
    ADD CONSTRAINT tokens_refresco_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id) ON DELETE CASCADE;


--
-- Name: ubicaciones_registro ubicaciones_registro_id_persona_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ubicaciones_registro
    ADD CONSTRAINT ubicaciones_registro_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES public.personas(id);


--
-- Name: vehiculos vehiculos_id_empresa_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vehiculos
    ADD CONSTRAINT vehiculos_id_empresa_fkey FOREIGN KEY (id_empresa) REFERENCES public.empresas(id);


--
-- Name: vehiculos vehiculos_id_propietario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vehiculos
    ADD CONSTRAINT vehiculos_id_propietario_fkey FOREIGN KEY (id_propietario) REFERENCES public.personas(id);


--
-- PostgreSQL database dump complete
--

\unrestrict sgFhameFYki5Jde1LISd9ymP6kxfZt0gMEwSYY64lUTK6HlHppuO2V7n1T9l644

