-- Crear usuario y base de datos para IntelTrack
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'inteltrack') THEN
        CREATE ROLE inteltrack WITH LOGIN PASSWORD 'inteltrack123';
    END IF;
END
$$;

SELECT 'CREATE DATABASE inteltrack OWNER inteltrack'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'inteltrack')\gexec

GRANT ALL PRIVILEGES ON DATABASE inteltrack TO inteltrack;
\c inteltrack
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
