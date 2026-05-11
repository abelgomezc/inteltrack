-- =====================================================
-- V11: AMPLIAR FOTO_URL EN PERSONAS
-- Permite almacenar fotos en Base64 desde el formulario web.
-- =====================================================

ALTER TABLE personas
    ALTER COLUMN foto_url TYPE TEXT;
