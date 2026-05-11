-- =====================================================
-- V4: ESQUEMA DE CASOS E INVESTIGACIONES
-- Sistema IntelTrack - Plataforma OSINT
-- =====================================================

-- =====================================================
-- TABLA: casos_criminales
-- Casos criminales registrados
-- =====================================================
CREATE TABLE casos_criminales (
    id                  BIGSERIAL PRIMARY KEY,
    numero_caso         VARCHAR(30) NOT NULL UNIQUE,
    titulo              VARCHAR(200) NOT NULL,
    descripcion         TEXT,
    tipo_delito         VARCHAR(100) NOT NULL,
    categoria           VARCHAR(50) NOT NULL
                            CHECK (categoria IN (
                                'NARCOTRAFICO', 'LAVADO_ACTIVOS', 'ROBO', 'FRAUDE',
                                'TRATA_PERSONAS', 'HOMICIDIO', 'EXTORSION', 'SECUESTRO',
                                'CORRUPCION', 'CIBERDELITO', 'OTRO'
                            )),
    estado              VARCHAR(20) NOT NULL DEFAULT 'ABIERTO'
                            CHECK (estado IN ('ABIERTO', 'EN_INVESTIGACION', 'CERRADO', 'ARCHIVADO')),
    nivel_prioridad     VARCHAR(10) NOT NULL DEFAULT 'NORMAL'
                            CHECK (nivel_prioridad IN ('BAJA', 'NORMAL', 'ALTA', 'CRITICA')),
    fecha_inicio        DATE,
    fecha_cierre        DATE,
    ciudad              VARCHAR(100),
    pais                VARCHAR(100) DEFAULT 'Ecuador',
    fiscal_asignado     VARCHAR(150),
    notas               TEXT,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE casos_criminales IS 'Casos criminales - Datos ficticios para demostracion';
COMMENT ON COLUMN casos_criminales.numero_caso IS 'Formato CASO-YYYY-NNN';

-- =====================================================
-- TABLA: personas_casos
-- Vinculacion de personas a casos
-- =====================================================
CREATE TABLE personas_casos (
    id                  BIGSERIAL PRIMARY KEY,
    id_caso             BIGINT NOT NULL REFERENCES casos_criminales(id) ON DELETE CASCADE,
    id_persona          BIGINT NOT NULL REFERENCES personas(id) ON DELETE CASCADE,
    rol                 VARCHAR(30) NOT NULL
                            CHECK (rol IN ('SOSPECHOSO', 'IMPUTADO', 'CONDENADO',
                                           'VICTIMA', 'TESTIGO', 'COLABORADOR')),
    descripcion         VARCHAR(500),
    fecha_vinculacion   TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_persona_caso_rol UNIQUE (id_caso, id_persona, rol)
);

COMMENT ON TABLE personas_casos IS 'Relacion entre personas y casos criminales';

-- =====================================================
-- TABLA: empresas_casos
-- Vinculacion de empresas a casos
-- =====================================================
CREATE TABLE empresas_casos (
    id                  BIGSERIAL PRIMARY KEY,
    id_caso             BIGINT NOT NULL REFERENCES casos_criminales(id) ON DELETE CASCADE,
    id_empresa          BIGINT NOT NULL REFERENCES empresas(id) ON DELETE CASCADE,
    rol                 VARCHAR(100),
    descripcion         VARCHAR(500),
    fecha_vinculacion   TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE empresas_casos IS 'Relacion entre empresas y casos criminales';

-- =====================================================
-- TABLA: evidencias
-- Evidencias asociadas a casos
-- =====================================================
CREATE TABLE evidencias (
    id                  BIGSERIAL PRIMARY KEY,
    id_caso             BIGINT NOT NULL REFERENCES casos_criminales(id) ON DELETE CASCADE,
    tipo                VARCHAR(50) NOT NULL
                            CHECK (tipo IN ('DOCUMENTO', 'HUELLA', 'ADN', 'FOTO',
                                           'VIDEO', 'AUDIO', 'DIGITAL', 'OTRO')),
    descripcion         TEXT NOT NULL,
    referencia          VARCHAR(200),
    ubicacion           VARCHAR(200),
    fecha_recoleccion   DATE,
    recolectado_por     VARCHAR(150),
    cadena_custodia     TEXT,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE evidencias IS 'Evidencias de casos criminales - Datos ficticios';
COMMENT ON COLUMN evidencias.referencia IS 'Codigo de huella/ADN o descripcion del elemento';

-- =====================================================
-- TABLA: investigaciones
-- Expedientes de investigacion de los analistas
-- =====================================================
CREATE TABLE investigaciones (
    id                      BIGSERIAL PRIMARY KEY,
    numero_expediente       VARCHAR(30) NOT NULL UNIQUE,
    titulo                  VARCHAR(200) NOT NULL,
    descripcion             TEXT,
    estado                  VARCHAR(20) NOT NULL DEFAULT 'ABIERTA'
                                CHECK (estado IN ('ABIERTA', 'EN_ANALISIS', 'CERRADA', 'ARCHIVADA')),
    id_analista             BIGINT NOT NULL REFERENCES usuarios(id),
    id_caso_relacionado     BIGINT REFERENCES casos_criminales(id),
    nivel_clasificacion     VARCHAR(20) NOT NULL DEFAULT 'INTERNO'
                                CHECK (nivel_clasificacion IN ('PUBLICO', 'INTERNO', 'CONFIDENCIAL', 'SECRETO')),
    -- Analisis generado por IA
    analisis_ia             TEXT,
    -- Puntuacion de riesgo calculada por IA (0-100)
    puntuacion_riesgo_ia    INTEGER CHECK (puntuacion_riesgo_ia BETWEEN 0 AND 100),
    recomendaciones_ia      TEXT,
    fecha_creacion          TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion     TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE investigaciones IS 'Expedientes de investigacion de analistas';
COMMENT ON COLUMN investigaciones.numero_expediente IS 'Formato EXP-YYYY-NNN';
COMMENT ON COLUMN investigaciones.analisis_ia IS 'Narrativa de inteligencia generada por IA';

-- =====================================================
-- TABLA: investigacion_objetivos
-- Objetivos de una investigacion
-- =====================================================
CREATE TABLE investigacion_objetivos (
    id                  BIGSERIAL PRIMARY KEY,
    id_investigacion    BIGINT NOT NULL REFERENCES investigaciones(id) ON DELETE CASCADE,
    tipo_objetivo       VARCHAR(10) NOT NULL CHECK (tipo_objetivo IN ('PERSONA', 'EMPRESA')),
    id_persona          BIGINT REFERENCES personas(id),
    id_empresa          BIGINT REFERENCES empresas(id),
    notas               VARCHAR(500),
    es_principal        BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_objetivo CHECK (
        (tipo_objetivo = 'PERSONA' AND id_persona IS NOT NULL AND id_empresa IS NULL) OR
        (tipo_objetivo = 'EMPRESA' AND id_empresa IS NOT NULL AND id_persona IS NULL)
    )
);

COMMENT ON TABLE investigacion_objetivos IS 'Objetivos (personas o empresas) de una investigacion';

-- =====================================================
-- TABLA: linea_tiempo
-- Eventos en la linea de tiempo de investigaciones
-- =====================================================
CREATE TABLE linea_tiempo (
    id                  BIGSERIAL PRIMARY KEY,
    id_investigacion    BIGINT NOT NULL REFERENCES investigaciones(id) ON DELETE CASCADE,
    fecha_evento        TIMESTAMP NOT NULL,
    titulo_evento       VARCHAR(200) NOT NULL,
    descripcion         TEXT,
    tipo                VARCHAR(30)
                            CHECK (tipo IN ('HALLAZGO', 'MOVIMIENTO', 'CONTACTO',
                                           'INCIDENTE', 'TRANSACCION', 'COMUNICACION', 'OTRO')),
    fuente              VARCHAR(100),
    importancia         VARCHAR(10) DEFAULT 'MEDIA'
                            CHECK (importancia IN ('BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE linea_tiempo IS 'Linea de tiempo de eventos en investigaciones';

-- =====================================================
-- INDICES
-- =====================================================
CREATE INDEX idx_casos_numero ON casos_criminales(numero_caso);
CREATE INDEX idx_casos_estado ON casos_criminales(estado);
CREATE INDEX idx_casos_categoria ON casos_criminales(categoria);
CREATE INDEX idx_casos_prioridad ON casos_criminales(nivel_prioridad);
CREATE INDEX idx_casos_fecha ON casos_criminales(fecha_inicio);
CREATE INDEX idx_casos_ciudad ON casos_criminales(ciudad);

CREATE INDEX idx_personas_casos_persona ON personas_casos(id_persona);
CREATE INDEX idx_personas_casos_caso ON personas_casos(id_caso);
CREATE INDEX idx_personas_casos_rol ON personas_casos(rol);

CREATE INDEX idx_empresas_casos_empresa ON empresas_casos(id_empresa);
CREATE INDEX idx_empresas_casos_caso ON empresas_casos(id_caso);

CREATE INDEX idx_evidencias_caso ON evidencias(id_caso);
CREATE INDEX idx_evidencias_tipo ON evidencias(tipo);

CREATE INDEX idx_investigaciones_numero ON investigaciones(numero_expediente);
CREATE INDEX idx_investigaciones_analista ON investigaciones(id_analista);
CREATE INDEX idx_investigaciones_estado ON investigaciones(estado);
CREATE INDEX idx_investigaciones_caso ON investigaciones(id_caso_relacionado);
CREATE INDEX idx_investigaciones_clasificacion ON investigaciones(nivel_clasificacion);

CREATE INDEX idx_inv_objetivos_investigacion ON investigacion_objetivos(id_investigacion);
CREATE INDEX idx_inv_objetivos_persona ON investigacion_objetivos(id_persona);
CREATE INDEX idx_inv_objetivos_empresa ON investigacion_objetivos(id_empresa);

CREATE INDEX idx_linea_tiempo_investigacion ON linea_tiempo(id_investigacion);
CREATE INDEX idx_linea_tiempo_fecha ON linea_tiempo(fecha_evento);
CREATE INDEX idx_linea_tiempo_tipo ON linea_tiempo(tipo);
