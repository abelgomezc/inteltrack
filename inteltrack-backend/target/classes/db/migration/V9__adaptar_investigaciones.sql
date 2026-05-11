-- =====================================================
-- V9: ADAPTAR TABLA INVESTIGACIONES
-- Agregar columnas faltantes para la nueva entidad
-- =====================================================

-- Agregar columnas faltantes
ALTER TABLE investigaciones
    ADD COLUMN IF NOT EXISTS lider_investigacion VARCHAR(100),
    ADD COLUMN IF NOT EXISTS prioridad VARCHAR(10) DEFAULT 'MEDIO',
    ADD COLUMN IF NOT EXISTS fecha_inicio TIMESTAMP,
    ADD COLUMN IF NOT EXISTS fecha_estimada_cierre TIMESTAMP,
    ADD COLUMN IF NOT EXISTS fecha_cierre TIMESTAMP,
    ADD COLUMN IF NOT EXISTS hipotesis TEXT,
    ADD COLUMN IF NOT EXISTS conclusiones TEXT,
    ADD COLUMN IF NOT EXISTS observaciones TEXT,
    ADD COLUMN IF NOT EXISTS creado_por VARCHAR(50);

-- Hacer id_analista nullable (para permitir crear investigaciones sin analista especifico)
ALTER TABLE investigaciones ALTER COLUMN id_analista DROP NOT NULL;

-- Actualizar estado para aceptar valores del frontend
ALTER TABLE investigaciones DROP CONSTRAINT IF EXISTS investigaciones_estado_check;
ALTER TABLE investigaciones ADD CONSTRAINT investigaciones_estado_check
    CHECK (estado IN ('ABIERTA', 'EN_ANALISIS', 'CERRADA', 'ARCHIVADA', 'ACTIVO', 'EN_INVESTIGACION', 'RESUELTO', 'ARCHIVADO'));

-- Agregar restriccion para prioridad
ALTER TABLE investigaciones ADD CONSTRAINT investigaciones_prioridad_check
    CHECK (prioridad IN ('BAJO', 'MEDIO', 'ALTO', 'CRITICO'));

-- Crear indice para lider_investigacion
CREATE INDEX IF NOT EXISTS idx_investigaciones_lider ON investigaciones(lider_investigacion);

-- Insertar datos de ejemplo para investigaciones
INSERT INTO investigaciones (numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, prioridad, lider_investigacion, fecha_inicio, hipotesis) VALUES
('EXP-2024-00001', 'Analisis de Red de Lavado de Activos', 'Investigacion sobre transferencias sospechosas entre multiples cuentas bancarias', 'ABIERTA', 1, NULL, 'CONFIDENCIAL', 'ALTO', 'Cap. Rodriguez', NOW() - INTERVAL '30 days', 'Se sospecha que la red utiliza empresas fantasma para lavar fondos de origen ilicito'),
('EXP-2024-00002', 'Seguimiento a Grupo Criminal Organizado', 'Monitoreo de actividades de banda dedicada al narcotrafico', 'EN_ANALISIS', 1, NULL, 'SECRETO', 'CRITICO', 'Tte. Martinez', NOW() - INTERVAL '45 days', 'El grupo opera desde tres ciudades principales con rutas de distribucion establecidas'),
('EXP-2024-00003', 'Fraude Empresarial Sector Construccion', 'Investigacion de sobrefacturacion en contratos publicos', 'ABIERTA', 1, NULL, 'INTERNO', 'MEDIO', 'Sgt. Lopez', NOW() - INTERVAL '15 days', 'Posible coima a funcionarios publicos para adjudicacion de contratos'),
('EXP-2024-00004', 'Red de Trafico de Personas', 'Operativo internacional contra trata de personas', 'EN_ANALISIS', 1, NULL, 'SECRETO', 'CRITICO', 'Mayor Gonzalez', NOW() - INTERVAL '60 days', 'La red opera rutas desde paises vecinos con destino a Europa'),
('EXP-2024-00005', 'Ciberdelitos Sector Financiero', 'Investigacion de ataques informaticos a entidades bancarias', 'ABIERTA', 1, NULL, 'CONFIDENCIAL', 'ALTO', 'Ing. Perez', NOW() - INTERVAL '7 days', 'Los atacantes utilizan tecnicas avanzadas de phishing y malware')
ON CONFLICT (numero_expediente) DO NOTHING;
