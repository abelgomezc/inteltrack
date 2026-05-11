-- =====================================================
-- V10: ACTUALIZAR TIPOS DE RELACION
-- Sistema IntelTrack - Plataforma OSINT
-- Ampliar CHECK constraint para todos los tipos de relación
-- =====================================================

-- Eliminar el CHECK constraint existente
ALTER TABLE relaciones_personas DROP CONSTRAINT IF EXISTS relaciones_personas_tipo_relacion_check;

-- Agregar nuevo CHECK constraint con todos los tipos del enum TipoRelacion
ALTER TABLE relaciones_personas ADD CONSTRAINT relaciones_personas_tipo_relacion_check
    CHECK (tipo_relacion IN (
        -- Relaciones familiares específicas
        'PADRE', 'MADRE', 'HIJO', 'HIJA',
        'HERMANO', 'HERMANA',
        'ESPOSO', 'ESPOSA',
        'ABUELO', 'ABUELA', 'NIETO', 'NIETA',
        'TIO', 'TIA', 'PRIMO', 'PRIMA',
        'SUEGRO', 'SUEGRA', 'CUNADO', 'CUNADA',
        'YERNO', 'NUERA',
        'PADRASTRO', 'MADRASTRA', 'HIJASTRO', 'HIJASTRA',
        'FAMILIAR_OTRO', 'FAMILIAR',

        -- Relaciones laborales
        'JEFE', 'EMPLEADO', 'COMPAÑERO_TRABAJO',
        'LABORAL', 'SOCIO_NEGOCIO', 'CLIENTE', 'PROVEEDOR',

        -- Relaciones sociales
        'AMIGO', 'CONOCIDO', 'CONTACTO_CONOCIDO',
        'VECINO', 'COMPAÑERO_ESTUDIO',
        'EX_PAREJA', 'PAREJA', 'ROMANTICA', 'NOVIO', 'NOVIA',

        -- Relaciones criminales
        'COMPLICE', 'LIDER_BANDA', 'SUBORDINADO_BANDA',
        'CONTACTO_ILEGAL', 'SICARIO', 'INTERMEDIARIO', 'TESTAFERRO',

        -- Relaciones por coincidencias técnicas
        'MISMA_IP', 'MISMO_TELEFONO', 'MISMO_DOMICILIO',
        'MISMO_VEHICULO', 'MISMA_CUENTA_BANCARIA', 'MISMO_CORREO',

        -- Relaciones financieras
        'TRANSACCION_FINANCIERA', 'DEUDOR', 'ACREEDOR', 'BENEFICIARIO',

        -- Otras
        'COMUNICACION', 'TESTIGO', 'VICTIMA', 'OTRO'
    ));

COMMENT ON COLUMN relaciones_personas.tipo_relacion IS 'Tipo específico de vínculo entre personas - ampliado para incluir relaciones familiares, laborales, sociales, criminales y técnicas';
