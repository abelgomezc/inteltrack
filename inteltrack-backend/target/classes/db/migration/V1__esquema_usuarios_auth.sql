-- =====================================================
-- V1: ESQUEMA DE USUARIOS Y AUTENTICACION
-- Sistema IntelTrack - Plataforma OSINT
-- =====================================================

-- Extension para vectores (IA semantica con pgvector)
-- NOTA: pgvector requiere instalacion separada del sistema. Comentado para compatibilidad.
-- Si desea usar busqueda semantica, instale pgvector: https://github.com/pgvector/pgvector
-- CREATE EXTENSION IF NOT EXISTS vector;

-- Extension para busqueda por similitud de texto
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- =====================================================
-- TABLA: usuarios
-- Solo personal autorizado puede acceder al sistema
-- =====================================================
CREATE TABLE usuarios (
    id                  BIGSERIAL PRIMARY KEY,
    nombre_usuario      VARCHAR(50) NOT NULL UNIQUE,
    nombre_completo     VARCHAR(150) NOT NULL,
    correo              VARCHAR(255) NOT NULL UNIQUE,
    contrasena_hash     VARCHAR(255) NOT NULL,
    rol                 VARCHAR(20) NOT NULL DEFAULT 'ANALISTA'
                            CHECK (rol IN ('ADMINISTRADOR', 'ANALISTA', 'SUPERVISOR')),
    es_activo           BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acceso       TIMESTAMP,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE usuarios IS 'Usuarios autorizados del sistema IntelTrack';
COMMENT ON COLUMN usuarios.rol IS 'ADMINISTRADOR: acceso total, SUPERVISOR: lectura+escritura, ANALISTA: lectura+busquedas';

-- =====================================================
-- TABLA: tokens_refresco
-- Tokens JWT de refresco para renovar sesiones
-- =====================================================
CREATE TABLE tokens_refresco (
    id                  BIGSERIAL PRIMARY KEY,
    id_usuario          BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    token               VARCHAR(500) NOT NULL UNIQUE,
    fecha_expiracion    TIMESTAMP NOT NULL,
    revocado            BOOLEAN NOT NULL DEFAULT FALSE,
    ip_origen           VARCHAR(50),
    user_agent          VARCHAR(500),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE tokens_refresco IS 'Tokens de refresco JWT para mantener sesiones activas';

-- =====================================================
-- TABLA: auditoria_accesos
-- Registro de todas las acciones importantes del sistema
-- =====================================================
CREATE TABLE auditoria_accesos (
    id                  BIGSERIAL PRIMARY KEY,
    id_usuario          BIGINT REFERENCES usuarios(id),
    accion              VARCHAR(100) NOT NULL,
    descripcion         TEXT,
    ip_origen           VARCHAR(50),
    user_agent          VARCHAR(500),
    exitoso             BOOLEAN NOT NULL DEFAULT TRUE,
    datos_adicionales   JSONB,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE auditoria_accesos IS 'Auditoria de accesos y acciones del sistema';

-- =====================================================
-- INDICES
-- =====================================================
CREATE INDEX idx_usuarios_nombre_usuario ON usuarios(nombre_usuario);
CREATE INDEX idx_usuarios_correo ON usuarios(correo);
CREATE INDEX idx_usuarios_rol ON usuarios(rol);
CREATE INDEX idx_usuarios_activo ON usuarios(es_activo);

CREATE INDEX idx_tokens_token ON tokens_refresco(token);
CREATE INDEX idx_tokens_usuario ON tokens_refresco(id_usuario);
CREATE INDEX idx_tokens_expiracion ON tokens_refresco(fecha_expiracion);

CREATE INDEX idx_auditoria_usuario ON auditoria_accesos(id_usuario);
CREATE INDEX idx_auditoria_fecha ON auditoria_accesos(fecha_creacion);
CREATE INDEX idx_auditoria_accion ON auditoria_accesos(accion);
