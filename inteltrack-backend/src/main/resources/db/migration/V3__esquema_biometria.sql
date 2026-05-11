-- =====================================================
-- V3: ESQUEMA DE BIOMETRIA
-- Sistema IntelTrack - Plataforma OSINT
-- Huellas dactilares y perfiles de ADN
-- =====================================================

-- =====================================================
-- TABLA: huellas_dactilares
-- Almacena hash de minutiae (puntos caracteristicos)
-- En sistemas reales no se guarda la imagen por seguridad
-- =====================================================
CREATE TABLE huellas_dactilares (
    id                  BIGSERIAL PRIMARY KEY,
    codigo_huella       VARCHAR(20) NOT NULL UNIQUE,
    id_persona          BIGINT REFERENCES personas(id),
    dedo                VARCHAR(30) NOT NULL
                            CHECK (dedo IN (
                                'PULGAR_DERECHO', 'INDICE_DERECHO', 'MEDIO_DERECHO',
                                'ANULAR_DERECHO', 'MENIQUE_DERECHO',
                                'PULGAR_IZQUIERDO', 'INDICE_IZQUIERDO', 'MEDIO_IZQUIERDO',
                                'ANULAR_IZQUIERDO', 'MENIQUE_IZQUIERDO'
                            )),
    -- Hash de minutiae simulado (en sistemas reales seria el resultado
    -- del algoritmo de extraccion de caracteristicas de la huella)
    hash_minutiae       VARCHAR(128) NOT NULL,
    -- Plantilla completa codificada en base64 (simulada)
    plantilla_base64    TEXT,
    calidad             VARCHAR(10) NOT NULL DEFAULT 'MEDIA'
                            CHECK (calidad IN ('BAJA', 'MEDIA', 'ALTA', 'MUY_ALTA')),
    tipo_sensor         VARCHAR(50),
    origen              VARCHAR(100),
    id_caso_origen      BIGINT,
    fecha_registro      TIMESTAMP NOT NULL DEFAULT NOW(),
    registrado_por      VARCHAR(100),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE huellas_dactilares IS 'Huellas dactilares - Datos ficticios para demostracion';
COMMENT ON COLUMN huellas_dactilares.codigo_huella IS 'Codigo unico formato HD-XXXX-X';
COMMENT ON COLUMN huellas_dactilares.hash_minutiae IS 'Hash hexadecimal 64 chars de puntos caracteristicos';
COMMENT ON COLUMN huellas_dactilares.tipo_sensor IS 'optico, capacitivo, ultrasonico';
COMMENT ON COLUMN huellas_dactilares.origen IS 'Escena del crimen, Registro policial, etc.';

-- =====================================================
-- TABLA: perfiles_adn
-- Almacena perfil STR (Short Tandem Repeat) como en CODIS
-- =====================================================
CREATE TABLE perfiles_adn (
    id                  BIGSERIAL PRIMARY KEY,
    codigo_adn          VARCHAR(20) NOT NULL UNIQUE,
    id_persona          BIGINT REFERENCES personas(id),
    -- Los loci STR estandar del sistema CODIS/ENFSI
    -- Cada locus tiene dos alelos (herencia paterna y materna)
    locus_d3s1358       VARCHAR(10),
    locus_vwa           VARCHAR(10),
    locus_fga           VARCHAR(10),
    locus_d8s1179       VARCHAR(10),
    locus_d21s11        VARCHAR(10),
    locus_d18s51        VARCHAR(10),
    locus_d5s818        VARCHAR(10),
    locus_d13s317       VARCHAR(10),
    locus_d7s820        VARCHAR(10),
    locus_d16s539       VARCHAR(10),
    locus_th01          VARCHAR(10),
    locus_tpox          VARCHAR(10),
    locus_csf1po        VARCHAR(10),
    locus_amelogenina   VARCHAR(5),
    -- Tipo de muestra biologica
    tipo_muestra        VARCHAR(30) NOT NULL
                            CHECK (tipo_muestra IN (
                                'SANGRE', 'SALIVA', 'CABELLO', 'TEJIDO',
                                'SEMEN', 'UNAS', 'HUESO', 'OTRO'
                            )),
    origen              VARCHAR(100),
    laboratorio         VARCHAR(200),
    analista            VARCHAR(100),
    id_caso_origen      BIGINT,
    fecha_analisis      DATE,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE perfiles_adn IS 'Perfiles de ADN STR - Datos ficticios para demostracion';
COMMENT ON COLUMN perfiles_adn.codigo_adn IS 'Codigo unico formato ADN-XXXX-X';
COMMENT ON COLUMN perfiles_adn.locus_amelogenina IS 'X,X para femenino, X,Y para masculino';

-- =====================================================
-- TABLA: comparaciones_biometricas
-- Registro de comparaciones biometricas entre muestras
-- =====================================================
CREATE TABLE comparaciones_biometricas (
    id                      BIGSERIAL PRIMARY KEY,
    tipo_biometria          VARCHAR(20) NOT NULL CHECK (tipo_biometria IN ('HUELLA', 'ADN', 'FACIAL', 'IRIS')),
    id_muestra_1            BIGINT NOT NULL,
    id_muestra_2            BIGINT NOT NULL,
    porcentaje_coincidencia DECIMAL(5,2) NOT NULL,
    es_coincidencia         BOOLEAN NOT NULL DEFAULT FALSE,
    umbral_utilizado        DECIMAL(5,2),
    algoritmo               VARCHAR(100),
    fecha_comparacion       TIMESTAMP NOT NULL DEFAULT NOW(),
    realizado_por           VARCHAR(100),
    tiempo_proceso_ms       INTEGER,
    notas                   TEXT,
    validado                BOOLEAN NOT NULL DEFAULT FALSE,
    validado_por            VARCHAR(100),
    fecha_validacion        TIMESTAMP,
    fecha_creacion          TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion     TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE comparaciones_biometricas IS 'Registro de comparaciones biometricas entre muestras';

-- =====================================================
-- INDICES
-- =====================================================
CREATE INDEX idx_huellas_codigo ON huellas_dactilares(codigo_huella);
CREATE INDEX idx_huellas_persona ON huellas_dactilares(id_persona);
CREATE INDEX idx_huellas_hash ON huellas_dactilares(hash_minutiae);
CREATE INDEX idx_huellas_dedo ON huellas_dactilares(dedo);
CREATE INDEX idx_huellas_caso ON huellas_dactilares(id_caso_origen);
CREATE INDEX idx_huellas_sin_identificar ON huellas_dactilares(id_persona) WHERE id_persona IS NULL;

CREATE INDEX idx_adn_codigo ON perfiles_adn(codigo_adn);
CREATE INDEX idx_adn_persona ON perfiles_adn(id_persona);
CREATE INDEX idx_adn_caso ON perfiles_adn(id_caso_origen);
CREATE INDEX idx_adn_sin_identificar ON perfiles_adn(id_persona) WHERE id_persona IS NULL;
CREATE INDEX idx_adn_amelogenina ON perfiles_adn(locus_amelogenina);

CREATE INDEX idx_comparaciones_tipo ON comparaciones_biometricas(tipo_biometria);
CREATE INDEX idx_comparaciones_fecha ON comparaciones_biometricas(fecha_creacion);
CREATE INDEX idx_comparaciones_muestra1 ON comparaciones_biometricas(id_muestra_1);
CREATE INDEX idx_comparaciones_muestra2 ON comparaciones_biometricas(id_muestra_2);
