-- ============================================================
-- V8: Esquemas para módulos avanzados
-- - Geolocalización y zonas de interés
-- - Línea de tiempo de eventos
-- - Registros de comunicaciones (CDR)
-- - Predicción de riesgo (ML)
-- - Reconocimiento facial
-- ============================================================

-- ============================================================
-- MÓDULO GEOLOCALIZACIÓN
-- ============================================================

CREATE TABLE IF NOT EXISTS ubicaciones_registro (
    id BIGSERIAL PRIMARY KEY,
    id_persona BIGINT REFERENCES personas(id),
    id_vehiculo BIGINT,
    id_caso BIGINT,
    tipo_registro VARCHAR(30) NOT NULL,
    latitud DOUBLE PRECISION NOT NULL,
    longitud DOUBLE PRECISION NOT NULL,
    precision_metros DOUBLE PRECISION,
    altitud DOUBLE PRECISION,
    velocidad_kmh DOUBLE PRECISION,
    direccion_grados DOUBLE PRECISION,
    fuente_datos VARCHAR(50),
    direccion_legible VARCHAR(500),
    ciudad VARCHAR(100),
    provincia VARCHAR(100),
    pais VARCHAR(100) DEFAULT 'Ecuador',
    fecha_registro TIMESTAMP NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_ubicacion_persona ON ubicaciones_registro(id_persona);
CREATE INDEX idx_ubicacion_fecha ON ubicaciones_registro(fecha_registro);
CREATE INDEX idx_ubicacion_coords ON ubicaciones_registro(latitud, longitud);
CREATE INDEX idx_ubicacion_tipo ON ubicaciones_registro(tipo_registro);

CREATE TABLE IF NOT EXISTS zonas_interes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    tipo_zona VARCHAR(30) NOT NULL,
    nivel_riesgo VARCHAR(20) DEFAULT 'BAJO',
    latitud_centro DOUBLE PRECISION NOT NULL,
    longitud_centro DOUBLE PRECISION NOT NULL,
    radio_metros DOUBLE PRECISION NOT NULL,
    color VARCHAR(20) DEFAULT '#ef4444',
    activa BOOLEAN DEFAULT TRUE,
    id_caso BIGINT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_zona_coords ON zonas_interes(latitud_centro, longitud_centro);
CREATE INDEX idx_zona_tipo ON zonas_interes(tipo_zona);
CREATE INDEX idx_zona_activa ON zonas_interes(activa);

-- ============================================================
-- MÓDULO TIMELINE
-- ============================================================

CREATE TABLE IF NOT EXISTS eventos_timeline (
    id BIGSERIAL PRIMARY KEY,
    tipo_evento VARCHAR(30) NOT NULL,
    titulo VARCHAR(300) NOT NULL,
    descripcion TEXT,
    fecha_evento TIMESTAMP NOT NULL,
    fecha_fin_evento TIMESTAMP,
    id_caso BIGINT,
    id_persona BIGINT REFERENCES personas(id),
    id_empresa BIGINT,
    id_vehiculo BIGINT,
    importancia VARCHAR(20) DEFAULT 'MEDIA',
    ubicacion VARCHAR(500),
    latitud DOUBLE PRECISION,
    longitud DOUBLE PRECISION,
    fuente_informacion VARCHAR(200),
    evidencia_url VARCHAR(500),
    verificado BOOLEAN DEFAULT FALSE,
    verificado_por VARCHAR(100),
    etiquetas VARCHAR(500),
    icono VARCHAR(50),
    color VARCHAR(20),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_timeline_fecha ON eventos_timeline(fecha_evento);
CREATE INDEX idx_timeline_persona ON eventos_timeline(id_persona);
CREATE INDEX idx_timeline_caso ON eventos_timeline(id_caso);
CREATE INDEX idx_timeline_tipo ON eventos_timeline(tipo_evento);
CREATE INDEX idx_timeline_importancia ON eventos_timeline(importancia);
CREATE INDEX idx_timeline_coords ON eventos_timeline(latitud, longitud);

-- ============================================================
-- MÓDULO COMUNICACIONES (CDR)
-- ============================================================

CREATE TABLE IF NOT EXISTS registros_llamadas (
    id BIGSERIAL PRIMARY KEY,
    numero_origen VARCHAR(20) NOT NULL,
    numero_destino VARCHAR(20) NOT NULL,
    fecha_llamada TIMESTAMP NOT NULL,
    duracion_segundos INTEGER NOT NULL DEFAULT 0,
    tipo_llamada VARCHAR(20) NOT NULL,
    estado_llamada VARCHAR(20) NOT NULL,
    id_persona_origen BIGINT,
    id_persona_destino BIGINT,
    imei_origen VARCHAR(20),
    imei_destino VARCHAR(20),
    antena_origen VARCHAR(50),
    antena_destino VARCHAR(50),
    latitud_origen DOUBLE PRECISION,
    longitud_origen DOUBLE PRECISION,
    latitud_destino DOUBLE PRECISION,
    longitud_destino DOUBLE PRECISION,
    operador_origen VARCHAR(50),
    operador_destino VARCHAR(50),
    es_internacional BOOLEAN DEFAULT FALSE,
    es_sospechosa BOOLEAN DEFAULT FALSE,
    notas TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_llamada_fecha ON registros_llamadas(fecha_llamada);
CREATE INDEX idx_llamada_origen ON registros_llamadas(numero_origen);
CREATE INDEX idx_llamada_destino ON registros_llamadas(numero_destino);
CREATE INDEX idx_llamada_persona_origen ON registros_llamadas(id_persona_origen);
CREATE INDEX idx_llamada_persona_destino ON registros_llamadas(id_persona_destino);
CREATE INDEX idx_llamada_imei ON registros_llamadas(imei_origen, imei_destino);
CREATE INDEX idx_llamada_antena ON registros_llamadas(antena_origen);
CREATE INDEX idx_llamada_sospechosa ON registros_llamadas(es_sospechosa);

-- ============================================================
-- MÓDULO PREDICCIÓN DE RIESGO (ML)
-- ============================================================

CREATE TABLE IF NOT EXISTS perfiles_riesgo (
    id BIGSERIAL PRIMARY KEY,
    id_persona BIGINT REFERENCES personas(id) UNIQUE,
    puntuacion_riesgo DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    nivel_riesgo VARCHAR(20) NOT NULL DEFAULT 'BAJO',
    probabilidad_reincidencia DOUBLE PRECISION,
    factores_riesgo TEXT,
    factores_protectores TEXT,
    tendencia VARCHAR(20),
    ultimo_calculo TIMESTAMP,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_perfil_riesgo_persona ON perfiles_riesgo(id_persona);
CREATE INDEX idx_perfil_riesgo_nivel ON perfiles_riesgo(nivel_riesgo);
CREATE INDEX idx_perfil_riesgo_puntuacion ON perfiles_riesgo(puntuacion_riesgo);

CREATE TABLE IF NOT EXISTS historial_riesgo (
    id BIGSERIAL PRIMARY KEY,
    id_perfil_riesgo BIGINT REFERENCES perfiles_riesgo(id),
    puntuacion_anterior DOUBLE PRECISION,
    puntuacion_nueva DOUBLE PRECISION,
    motivo_cambio VARCHAR(500),
    fecha_calculo TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_historial_riesgo_perfil ON historial_riesgo(id_perfil_riesgo);
CREATE INDEX idx_historial_riesgo_fecha ON historial_riesgo(fecha_calculo);

CREATE TABLE IF NOT EXISTS alertas_riesgo (
    id BIGSERIAL PRIMARY KEY,
    id_persona BIGINT REFERENCES personas(id),
    id_caso BIGINT,
    tipo_alerta VARCHAR(50) NOT NULL,
    severidad VARCHAR(20) NOT NULL,
    titulo VARCHAR(300) NOT NULL,
    descripcion TEXT,
    recomendacion TEXT,
    activa BOOLEAN DEFAULT TRUE,
    fecha_generacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_atendida TIMESTAMP,
    atendida_por VARCHAR(100),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_alerta_persona ON alertas_riesgo(id_persona);
CREATE INDEX idx_alerta_caso ON alertas_riesgo(id_caso);
CREATE INDEX idx_alerta_activa ON alertas_riesgo(activa);
CREATE INDEX idx_alerta_severidad ON alertas_riesgo(severidad);

-- ============================================================
-- MÓDULO RECONOCIMIENTO FACIAL
-- ============================================================

CREATE TABLE IF NOT EXISTS perfiles_faciales (
    id BIGSERIAL PRIMARY KEY,
    id_persona BIGINT REFERENCES personas(id),
    url_imagen VARCHAR(500) NOT NULL,
    embedding_facial BYTEA,
    calidad_imagen VARCHAR(20),
    angulo_rostro VARCHAR(20),
    iluminacion VARCHAR(20),
    fecha_captura TIMESTAMP,
    fuente_imagen VARCHAR(100),
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    actualizado_por VARCHAR(100)
);

CREATE INDEX idx_perfil_facial_persona ON perfiles_faciales(id_persona);
CREATE INDEX idx_perfil_facial_activo ON perfiles_faciales(activo);

CREATE TABLE IF NOT EXISTS comparaciones_faciales (
    id BIGSERIAL PRIMARY KEY,
    id_perfil_referencia BIGINT REFERENCES perfiles_faciales(id),
    id_perfil_comparado BIGINT REFERENCES perfiles_faciales(id),
    url_imagen_consulta VARCHAR(500),
    porcentaje_similitud DOUBLE PRECISION NOT NULL,
    es_coincidencia BOOLEAN NOT NULL,
    umbral_utilizado DOUBLE PRECISION,
    tiempo_procesamiento_ms INTEGER,
    algoritmo_utilizado VARCHAR(50),
    metadata_resultado TEXT,
    fecha_comparacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    realizado_por VARCHAR(100)
);

CREATE INDEX idx_comp_facial_referencia ON comparaciones_faciales(id_perfil_referencia);
CREATE INDEX idx_comp_facial_similitud ON comparaciones_faciales(porcentaje_similitud);
CREATE INDEX idx_comp_facial_coincidencia ON comparaciones_faciales(es_coincidencia);

CREATE TABLE IF NOT EXISTS busquedas_faciales (
    id BIGSERIAL PRIMARY KEY,
    url_imagen_consulta VARCHAR(500) NOT NULL,
    total_comparaciones INTEGER,
    coincidencias_encontradas INTEGER,
    mejor_coincidencia_id BIGINT REFERENCES perfiles_faciales(id),
    mejor_similitud DOUBLE PRECISION,
    tiempo_total_ms INTEGER,
    fecha_busqueda TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    realizado_por VARCHAR(100)
);

CREATE INDEX idx_busqueda_facial_fecha ON busquedas_faciales(fecha_busqueda);
CREATE INDEX idx_busqueda_facial_mejor ON busquedas_faciales(mejor_coincidencia_id);

-- ============================================================
-- COMENTARIOS DESCRIPTIVOS
-- ============================================================

COMMENT ON TABLE ubicaciones_registro IS 'Registros de ubicación geográfica de personas y vehículos';
COMMENT ON TABLE zonas_interes IS 'Zonas geográficas de interés para investigación';
COMMENT ON TABLE eventos_timeline IS 'Línea de tiempo de eventos relacionados con casos e investigaciones';
COMMENT ON TABLE registros_llamadas IS 'Registros de llamadas telefónicas (CDR) para análisis de comunicaciones';
COMMENT ON TABLE perfiles_riesgo IS 'Perfiles de riesgo calculados mediante ML para predicción';
COMMENT ON TABLE alertas_riesgo IS 'Alertas generadas por el sistema de predicción de riesgo';
COMMENT ON TABLE perfiles_faciales IS 'Perfiles faciales con embeddings para reconocimiento';
COMMENT ON TABLE comparaciones_faciales IS 'Historial de comparaciones faciales realizadas';
COMMENT ON TABLE busquedas_faciales IS 'Registro de búsquedas faciales en la base de datos';
