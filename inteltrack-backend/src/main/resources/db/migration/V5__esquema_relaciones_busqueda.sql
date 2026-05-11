-- =====================================================
-- V5: ESQUEMA DE RELACIONES Y BUSQUEDA
-- Sistema IntelTrack - Plataforma OSINT
-- Red de relaciones y historial de busquedas
-- =====================================================

-- =====================================================
-- TABLA: relaciones_personas
-- Red de relaciones entre personas (grafo)
-- =====================================================
CREATE TABLE relaciones_personas (
    id                  BIGSERIAL PRIMARY KEY,
    id_persona_a        BIGINT NOT NULL REFERENCES personas(id) ON DELETE CASCADE,
    id_persona_b        BIGINT NOT NULL REFERENCES personas(id) ON DELETE CASCADE,
    tipo_relacion       VARCHAR(50) NOT NULL
                            CHECK (tipo_relacion IN (
                                'FAMILIAR', 'SOCIO_NEGOCIO', 'COMPLICE', 'CONTACTO_CONOCIDO',
                                'MISMA_IP', 'MISMO_TELEFONO', 'MISMO_DOMICILIO',
                                'MISMO_VEHICULO', 'TRANSACCION_FINANCIERA', 'COMUNICACION',
                                'LABORAL', 'ROMANTICA', 'OTRO'
                            )),
    descripcion         VARCHAR(300),
    nivel_confianza     VARCHAR(10) NOT NULL DEFAULT 'PROBABLE'
                            CHECK (nivel_confianza IN ('CONFIRMADO', 'PROBABLE', 'SOSPECHOSO')),
    fuente              VARCHAR(100),
    bidireccional       BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_relacion UNIQUE (id_persona_a, id_persona_b, tipo_relacion),
    CONSTRAINT no_auto_relacion CHECK (id_persona_a != id_persona_b)
);

COMMENT ON TABLE relaciones_personas IS 'Red de relaciones entre personas para grafo';
COMMENT ON COLUMN relaciones_personas.tipo_relacion IS 'Tipo de vinculo entre las personas';
COMMENT ON COLUMN relaciones_personas.nivel_confianza IS 'CONFIRMADO: evidencia solida, PROBABLE: indicios, SOSPECHOSO: hipotesis';

-- =====================================================
-- TABLA: relaciones_persona_empresa
-- Relaciones entre personas y empresas
-- =====================================================
CREATE TABLE relaciones_persona_empresa (
    id                          BIGSERIAL PRIMARY KEY,
    id_persona                  BIGINT NOT NULL REFERENCES personas(id) ON DELETE CASCADE,
    id_empresa                  BIGINT NOT NULL REFERENCES empresas(id) ON DELETE CASCADE,
    cargo                       VARCHAR(100),
    porcentaje_participacion    DECIMAL(5,2),
    es_actual                   BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_inicio                DATE,
    fecha_fin                   DATE,
    notas                       VARCHAR(300),
    fecha_creacion              TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE relaciones_persona_empresa IS 'Relaciones laborales/societarias persona-empresa';
COMMENT ON COLUMN relaciones_persona_empresa.cargo IS 'Director, Socio, Representante Legal, Empleado, etc.';

-- =====================================================
-- TABLA: historial_busquedas
-- Registro de busquedas OSINT realizadas
-- =====================================================
CREATE TABLE historial_busquedas (
    id                      BIGSERIAL PRIMARY KEY,
    id_usuario              BIGINT NOT NULL REFERENCES usuarios(id),
    tipo_busqueda           VARCHAR(30) NOT NULL
                                CHECK (tipo_busqueda IN (
                                    'PERSONA', 'EMPRESA', 'HUELLA', 'ADN', 'EMAIL',
                                    'TELEFONO', 'DOMINIO', 'IP', 'VEHICULO', 'DIRECCION',
                                    'REDES_SOCIALES', 'GENERAL'
                                )),
    termino_busqueda        VARCHAR(500) NOT NULL,
    fuentes_consultadas     INTEGER DEFAULT 0,
    resultados_encontrados  INTEGER DEFAULT 0,
    duracion_ms             INTEGER,
    incluyo_fuentes_externas BOOLEAN NOT NULL DEFAULT FALSE,
    ip_origen               VARCHAR(50),
    fecha_creacion          TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE historial_busquedas IS 'Historial de busquedas OSINT realizadas';

-- =====================================================
-- TABLA: importaciones
-- Registro de importaciones de datos masivos
-- =====================================================
CREATE TABLE importaciones (
    id                  BIGSERIAL PRIMARY KEY,
    id_usuario          BIGINT NOT NULL REFERENCES usuarios(id),
    tipo_datos          VARCHAR(50) NOT NULL
                            CHECK (tipo_datos IN (
                                'PERSONAS', 'EMPRESAS', 'CASOS', 'HUELLAS',
                                'ADN', 'RELACIONES', 'VEHICULOS'
                            )),
    nombre_archivo      VARCHAR(255) NOT NULL,
    formato             VARCHAR(10) NOT NULL CHECK (formato IN ('CSV', 'JSON')),
    tamano_bytes        BIGINT,
    total_registros     INTEGER NOT NULL DEFAULT 0,
    exitosos            INTEGER NOT NULL DEFAULT 0,
    fallidos            INTEGER NOT NULL DEFAULT 0,
    errores_detalle     JSONB,
    estado              VARCHAR(30) NOT NULL DEFAULT 'PROCESANDO'
                            CHECK (estado IN ('PROCESANDO', 'COMPLETADO', 'COMPLETADO_CON_ERRORES', 'FALLIDO')),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE importaciones IS 'Registro de importaciones de datos al sistema';
COMMENT ON COLUMN importaciones.errores_detalle IS 'JSON con detalle de errores por fila';

-- =====================================================
-- TABLA: cache_busquedas
-- Cache de resultados de busquedas frecuentes
-- =====================================================
CREATE TABLE cache_busquedas (
    id                  BIGSERIAL PRIMARY KEY,
    clave_cache         VARCHAR(255) NOT NULL UNIQUE,
    tipo_busqueda       VARCHAR(30) NOT NULL,
    termino_normalizado VARCHAR(500) NOT NULL,
    resultado_json      JSONB NOT NULL,
    hits                INTEGER NOT NULL DEFAULT 1,
    fecha_expiracion    TIMESTAMP NOT NULL,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE cache_busquedas IS 'Cache de resultados de busquedas para optimizar rendimiento';

-- =====================================================
-- INDICES
-- =====================================================
CREATE INDEX idx_relaciones_persona_a ON relaciones_personas(id_persona_a);
CREATE INDEX idx_relaciones_persona_b ON relaciones_personas(id_persona_b);
CREATE INDEX idx_relaciones_tipo ON relaciones_personas(tipo_relacion);
CREATE INDEX idx_relaciones_confianza ON relaciones_personas(nivel_confianza);

CREATE INDEX idx_rel_pe_persona ON relaciones_persona_empresa(id_persona);
CREATE INDEX idx_rel_pe_empresa ON relaciones_persona_empresa(id_empresa);
CREATE INDEX idx_rel_pe_actual ON relaciones_persona_empresa(es_actual);

CREATE INDEX idx_historial_usuario ON historial_busquedas(id_usuario);
CREATE INDEX idx_historial_tipo ON historial_busquedas(tipo_busqueda);
CREATE INDEX idx_historial_fecha ON historial_busquedas(fecha_creacion);
CREATE INDEX idx_historial_termino ON historial_busquedas(termino_busqueda);

CREATE INDEX idx_importaciones_usuario ON importaciones(id_usuario);
CREATE INDEX idx_importaciones_tipo ON importaciones(tipo_datos);
CREATE INDEX idx_importaciones_estado ON importaciones(estado);
CREATE INDEX idx_importaciones_fecha ON importaciones(fecha_creacion);

CREATE INDEX idx_cache_clave ON cache_busquedas(clave_cache);
CREATE INDEX idx_cache_expiracion ON cache_busquedas(fecha_expiracion);
CREATE INDEX idx_cache_tipo ON cache_busquedas(tipo_busqueda);

-- Actualizar huellas y ADN para referenciar casos
ALTER TABLE huellas_dactilares
    ADD CONSTRAINT fk_huellas_caso
    FOREIGN KEY (id_caso_origen) REFERENCES casos_criminales(id);

ALTER TABLE perfiles_adn
    ADD CONSTRAINT fk_adn_caso
    FOREIGN KEY (id_caso_origen) REFERENCES casos_criminales(id);

-- FK removido porque comparaciones_biometricas ya no tiene id_investigacion
