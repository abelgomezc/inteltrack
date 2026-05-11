#!/bin/bash
# Script de configuración de base de datos para IntelTrack
# Ejecutar con: sudo bash setup_database.sh

set -e

echo "=== Configurando Base de Datos IntelTrack ==="

# Crear usuario si no existe
sudo -u postgres psql -c "DO \$\$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'inteltrack') THEN
        CREATE ROLE inteltrack WITH LOGIN PASSWORD 'inteltrack123' CREATEDB;
        RAISE NOTICE 'Usuario inteltrack creado';
    ELSE
        RAISE NOTICE 'Usuario inteltrack ya existe';
    END IF;
END
\$\$;"

# Crear base de datos si no existe
sudo -u postgres psql -c "SELECT 1 FROM pg_database WHERE datname = 'inteltrack'" | grep -q 1 || \
    sudo -u postgres psql -c "CREATE DATABASE inteltrack OWNER inteltrack;"

echo "Base de datos 'inteltrack' lista"

# Crear extensiones necesarias
sudo -u postgres psql -d inteltrack -c "CREATE EXTENSION IF NOT EXISTS pgcrypto;"
sudo -u postgres psql -d inteltrack -c "CREATE EXTENSION IF NOT EXISTS pg_trgm;"

echo ""
echo "=== Configuración completada ==="
echo "Usuario: inteltrack"
echo "Password: inteltrack123"
echo "Base de datos: inteltrack"
echo "Puerto: 5432"
echo ""
echo "Ahora puedes ejecutar: cd /home/uservdi/Repositories/inteltrack/inteltrack-backend && mvn spring-boot:run"
