-- =====================================================
-- V2: ESQUEMA DE PERSONAS Y OBJETIVOS
-- Sistema IntelTrack - Plataforma OSINT
-- =====================================================

-- =====================================================
-- TABLA: personas
-- Personas investigadas en el sistema
-- =====================================================
CREATE TABLE personas (
    id                  BIGSERIAL PRIMARY KEY,
    nombres             VARCHAR(100) NOT NULL,
    apellidos           VARCHAR(100) NOT NULL,
    alias               VARCHAR(200),
    cedula              VARCHAR(20) UNIQUE,
    pasaporte           VARCHAR(20) UNIQUE,
    fecha_nacimiento    DATE,
    nacionalidad        VARCHAR(50) DEFAULT 'Ecuatoriana',
    genero              VARCHAR(10) CHECK (genero IN ('MASCULINO', 'FEMENINO', 'OTRO')),
    direccion           TEXT,
    ciudad              VARCHAR(100),
    pais                VARCHAR(100) DEFAULT 'Ecuador',
    telefono            VARCHAR(20),
    correo              VARCHAR(255),
    ocupacion           VARCHAR(100),
    nivel_riesgo        VARCHAR(10) NOT NULL DEFAULT 'BAJO'
                            CHECK (nivel_riesgo IN ('BAJO', 'MEDIO', 'ALTO', 'CRITICO')),
    puntuacion_riesgo   INTEGER NOT NULL DEFAULT 0
                            CHECK (puntuacion_riesgo BETWEEN 0 AND 100),
    tiene_antecedentes  BOOLEAN NOT NULL DEFAULT FALSE,
    es_buscado          BOOLEAN NOT NULL DEFAULT FALSE,
    foto_url            TEXT,
    notas               TEXT,
    -- Vector para busqueda semantica con IA (dimension 384 para nomic-embed-text)
    -- NOTA: Requiere pgvector instalado. Comentado para compatibilidad.
    -- vector_embedding    vector(384),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE personas IS 'Personas investigadas - Datos ficticios para demostracion';
COMMENT ON COLUMN personas.nivel_riesgo IS 'BAJO: 0-25, MEDIO: 26-50, ALTO: 51-75, CRITICO: 76-100';
-- COMMENT ON COLUMN personas.vector_embedding IS 'Embedding para busqueda semantica con IA';

-- =====================================================
-- TABLA: alias_personas
-- Alias adicionales de una persona
-- =====================================================
CREATE TABLE alias_personas (
    id                  BIGSERIAL PRIMARY KEY,
    id_persona          BIGINT NOT NULL REFERENCES personas(id) ON DELETE CASCADE,
    alias               VARCHAR(100) NOT NULL,
    contexto            VARCHAR(100),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE alias_personas IS 'Alias o apodos adicionales de personas';
COMMENT ON COLUMN alias_personas.contexto IS 'Contexto del alias: apodo callejero, nombre falso, etc.';

-- =====================================================
-- TABLA: empresas
-- Empresas investigadas
-- =====================================================
CREATE TABLE empresas (
    id                  BIGSERIAL PRIMARY KEY,
    razon_social        VARCHAR(200) NOT NULL,
    nombre_comercial    VARCHAR(200),
    ruc                 VARCHAR(20) UNIQUE,
    tipo                VARCHAR(50),
    actividad           VARCHAR(200),
    direccion           TEXT,
    ciudad              VARCHAR(100),
    pais                VARCHAR(100) DEFAULT 'Ecuador',
    telefono            VARCHAR(20),
    correo              VARCHAR(255),
    sitio_web           VARCHAR(255),
    nivel_riesgo        VARCHAR(10) NOT NULL DEFAULT 'BAJO'
                            CHECK (nivel_riesgo IN ('BAJO', 'MEDIO', 'ALTO', 'CRITICO')),
    es_empresa_fachada  BOOLEAN NOT NULL DEFAULT FALSE,
    notas               TEXT,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE empresas IS 'Empresas investigadas - Datos ficticios para demostracion';
COMMENT ON COLUMN empresas.tipo IS 'Tipo societario: SRL, SA, Unipersonal, etc.';
COMMENT ON COLUMN empresas.es_empresa_fachada IS 'Indica si es sospechosa de ser empresa fachada';

-- =====================================================
-- TABLA: vehiculos
-- Vehiculos registrados en investigaciones
-- =====================================================
CREATE TABLE vehiculos (
    id                  BIGSERIAL PRIMARY KEY,
    placa               VARCHAR(20) NOT NULL UNIQUE,
    marca               VARCHAR(50),
    modelo              VARCHAR(50),
    anio                INTEGER,
    color               VARCHAR(30),
    tipo                VARCHAR(30),
    numero_chasis       VARCHAR(50) UNIQUE,
    numero_motor        VARCHAR(50),
    id_propietario      BIGINT REFERENCES personas(id),
    id_empresa          BIGINT REFERENCES empresas(id),
    es_robado           BOOLEAN NOT NULL DEFAULT FALSE,
    notas               TEXT,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE vehiculos IS 'Vehiculos registrados - Datos ficticios';
COMMENT ON COLUMN vehiculos.tipo IS 'sedan, camioneta, moto, camion, etc.';

-- =====================================================
-- TABLA: propiedades
-- Propiedades e inmuebles
-- =====================================================
CREATE TABLE propiedades (
    id                  BIGSERIAL PRIMARY KEY,
    direccion           TEXT NOT NULL,
    ciudad              VARCHAR(100),
    pais                VARCHAR(100) DEFAULT 'Ecuador',
    tipo                VARCHAR(50),
    descripcion         TEXT,
    numero_catastral    VARCHAR(50),
    id_propietario      BIGINT REFERENCES personas(id),
    id_empresa          BIGINT REFERENCES empresas(id),
    valor_estimado      DECIMAL(15,2),
    notas               TEXT,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE propiedades IS 'Propiedades e inmuebles - Datos ficticios';
COMMENT ON COLUMN propiedades.tipo IS 'casa, departamento, terreno, bodega, local, etc.';

-- =====================================================
-- TABLA: identidades_digitales
-- Perfiles en redes sociales y plataformas digitales
-- =====================================================
CREATE TABLE identidades_digitales (
    id                  BIGSERIAL PRIMARY KEY,
    id_persona          BIGINT REFERENCES personas(id) ON DELETE CASCADE,
    plataforma          VARCHAR(50) NOT NULL,
    nombre_usuario      VARCHAR(100) NOT NULL,
    url_perfil          VARCHAR(500),
    correo_asociado     VARCHAR(255),
    es_verificado       BOOLEAN NOT NULL DEFAULT FALSE,
    esta_activo         BOOLEAN NOT NULL DEFAULT TRUE,
    notas               TEXT,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE identidades_digitales IS 'Perfiles digitales de personas en redes sociales';
COMMENT ON COLUMN identidades_digitales.plataforma IS 'Twitter, Instagram, Facebook, Telegram, etc.';

-- =====================================================
-- INDICES
-- =====================================================
CREATE INDEX idx_personas_cedula ON personas(cedula);
CREATE INDEX idx_personas_pasaporte ON personas(pasaporte);
CREATE INDEX idx_personas_nombres ON personas(nombres, apellidos);
CREATE INDEX idx_personas_nivel_riesgo ON personas(nivel_riesgo);
CREATE INDEX idx_personas_es_buscado ON personas(es_buscado);
CREATE INDEX idx_personas_tiene_antecedentes ON personas(tiene_antecedentes);
CREATE INDEX idx_personas_ciudad ON personas(ciudad);

-- Indice para busqueda por similitud de texto (pg_trgm)
CREATE INDEX idx_personas_nombres_trgm ON personas USING gin (nombres gin_trgm_ops);
CREATE INDEX idx_personas_apellidos_trgm ON personas USING gin (apellidos gin_trgm_ops);
CREATE INDEX idx_personas_alias_trgm ON personas USING gin (alias gin_trgm_ops);

-- Indice para busqueda semantica con pgvector
-- NOTA: Requiere pgvector instalado. Comentado para compatibilidad.
-- CREATE INDEX idx_personas_embedding ON personas USING ivfflat (vector_embedding vector_cosine_ops)
--     WITH (lists = 100);

CREATE INDEX idx_alias_persona ON alias_personas(id_persona);
CREATE INDEX idx_alias_alias_trgm ON alias_personas USING gin (alias gin_trgm_ops);

CREATE INDEX idx_empresas_ruc ON empresas(ruc);
CREATE INDEX idx_empresas_razon_social ON empresas(razon_social);
CREATE INDEX idx_empresas_nivel_riesgo ON empresas(nivel_riesgo);
CREATE INDEX idx_empresas_fachada ON empresas(es_empresa_fachada);

CREATE INDEX idx_vehiculos_placa ON vehiculos(placa);
CREATE INDEX idx_vehiculos_chasis ON vehiculos(numero_chasis);
CREATE INDEX idx_vehiculos_propietario ON vehiculos(id_propietario);
CREATE INDEX idx_vehiculos_robado ON vehiculos(es_robado);

CREATE INDEX idx_propiedades_propietario ON propiedades(id_propietario);
CREATE INDEX idx_propiedades_empresa ON propiedades(id_empresa);

CREATE INDEX idx_identidades_persona ON identidades_digitales(id_persona);
CREATE INDEX idx_identidades_plataforma ON identidades_digitales(plataforma);
CREATE INDEX idx_identidades_usuario ON identidades_digitales(nombre_usuario);
