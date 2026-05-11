# IntelTrack - GUIA MAESTRA DE INSTALACION Y CONFIGURACION

Documento consolidado con TODAS las instrucciones para instalar, configurar y ejecutar IntelTrack desde cero.

---

## INDICE

1. [Requisitos del Sistema](#1-requisitos-del-sistema)
2. [Versiones Exactas](#2-versiones-exactas)
3. [Orden de Instalacion](#3-orden-de-instalacion)
4. [Instalacion Ubuntu](#4-instalacion-ubuntu)
5. [Instalacion Windows](#5-instalacion-windows)
6. [Configuracion de Base de Datos](#6-configuracion-de-base-de-datos)
7. [Configuracion de Ollama (IA)](#7-configuracion-de-ollama-ia)
8. [Configuracion del Backend](#8-configuracion-del-backend)
9. [Configuracion del Frontend](#9-configuracion-del-frontend)
10. [Reconocimiento Facial](#10-reconocimiento-facial)
11. [Orden de Levantamiento](#11-orden-de-levantamiento)
12. [Verificacion de Funcionamiento](#12-verificacion-de-funcionamiento)
13. [Credenciales](#13-credenciales)
14. [Solucion de Problemas](#14-solucion-de-problemas)

---

## 1. REQUISITOS DEL SISTEMA

### Hardware Minimo
| Recurso | Minimo | Recomendado |
|---------|--------|-------------|
| CPU | 4 nucleos | 8 nucleos |
| RAM | 8 GB | 16 GB |
| Disco | 25 GB libres | 50 GB libres |
| GPU | No requerida | NVIDIA (opcional para IA) |

### Sistemas Operativos Soportados
- Ubuntu 22.04 LTS / 24.04 LTS
- Windows 10 / 11 (64-bit)

---

## 2. VERSIONES EXACTAS

### Backend (Java/Spring)
| Componente | Version | Notas |
|------------|---------|-------|
| Java | **21 LTS** | Temurin recomendado |
| Spring Boot | **3.2.5** | |
| Spring AI | **1.0.0-M6** | Para Ollama |
| Maven | **3.9+** | |
| PostgreSQL | **16.x** | Con extensiones |
| Redis | **7.x** | |
| Flyway | **10.10.0** | Migraciones |
| JJWT | **0.12.5** | Autenticacion |
| pgvector | **0.1.4** | Embeddings |

### Frontend (React)
| Componente | Version |
|------------|---------|
| Node.js | **20.x LTS** |
| npm | **10.x** |
| React | **18.2.0** |
| TypeScript | **5.4.3** |
| Vite | **5.2.7** |
| Tailwind CSS | **3.4.1** |
| Cytoscape.js | **3.28.1** |

### Reconocimiento Facial
| Componente | Version |
|------------|---------|
| @vladmandic/face-api | **1.7.15** |
| @tensorflow/tfjs | **4.22.0** |
| @tensorflow/tfjs-backend-cpu | **4.22.0** |

### IA Local
| Componente | Version | Tamano |
|------------|---------|--------|
| Ollama | **latest** | ~100 MB |
| llama3 | **8B** | ~4.7 GB |
| nomic-embed-text | **137M** | ~274 MB |

---

## 3. ORDEN DE INSTALACION

**IMPORTANTE: Seguir este orden exacto**

```
1. Java 21
2. Node.js 20
3. PostgreSQL 16
4. Extensiones PostgreSQL (pg_trgm, pgcrypto)
5. Crear base de datos y usuario
6. Redis 7
7. Maven
8. Ollama
9. Modelos de Ollama (llama3, nomic-embed-text)
10. Clonar/copiar proyecto
11. Backend: Compilar y ejecutar migraciones
12. Frontend: Instalar dependencias y modelos faciales
```

---

## 4. INSTALACION UBUNTU

### 4.1 Actualizar sistema
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y curl wget gnupg2 software-properties-common
```

### 4.2 Instalar Java 21 (Temurin)
```bash
# Agregar repositorio
wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo apt-key add -
echo "deb https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/adoptium.list

# Instalar
sudo apt update
sudo apt install temurin-21-jdk -y

# Verificar
java -version
# openjdk version "21.x.x"
```

### 4.3 Instalar Node.js 20
```bash
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install nodejs -y

# Verificar
node -v   # v20.x.x
npm -v    # 10.x.x
```

### 4.4 Instalar PostgreSQL 16
```bash
# Agregar repositorio oficial
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -
echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" | sudo tee /etc/apt/sources.list.d/pgdg.list

# Instalar
sudo apt update
sudo apt install postgresql-16 postgresql-contrib-16 -y

# Iniciar servicio
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

### 4.5 Instalar Redis 7
```bash
sudo apt install redis-server -y
sudo systemctl start redis-server
sudo systemctl enable redis-server

# Verificar
redis-cli ping   # PONG
```

### 4.6 Instalar Maven
```bash
sudo apt install maven -y
mvn -version
```

### 4.7 Instalar Ollama
```bash
curl -fsSL https://ollama.ai/install.sh | sh

# Descargar modelos (IMPORTANTE: antes de iniciar el backend)
ollama pull llama3
ollama pull nomic-embed-text

# Verificar
ollama list
```

---

## 5. INSTALACION WINDOWS

### 5.1 Instalar Java 21
1. Descargar de https://adoptium.net/temurin/releases/?version=21
2. Seleccionar: Windows x64 → JDK → .msi
3. Ejecutar instalador
4. **IMPORTANTE:** Marcar "Set JAVA_HOME variable"

```cmd
# Verificar
java -version
echo %JAVA_HOME%
```

### 5.2 Instalar Node.js 20
1. Descargar de https://nodejs.org/ (version LTS)
2. Ejecutar instalador

```cmd
node -v
npm -v
```

### 5.3 Instalar PostgreSQL 16
1. Descargar de https://www.postgresql.org/download/windows/
2. Usar instalador EnterpriseDB
3. Puerto: 5432, Usuario: postgres
4. Agregar al PATH: `C:\Program Files\PostgreSQL\16\bin`

### 5.4 Instalar Redis
1. Descargar de https://github.com/microsoftarchive/redis/releases
2. Instalar con opcion "Add to PATH"

```cmd
redis-server
# En otra terminal:
redis-cli ping   # PONG
```

### 5.5 Instalar Maven
1. Descargar de https://maven.apache.org/download.cgi
2. Extraer en `C:\Program Files\Apache\maven`
3. Agregar al PATH: `C:\Program Files\Apache\maven\bin`

### 5.6 Instalar Ollama
1. Descargar de https://ollama.com/download/windows
2. Ejecutar instalador

```cmd
ollama pull llama3
ollama pull nomic-embed-text
ollama list
```

---

## 6. CONFIGURACION DE BASE DE DATOS

### 6.1 Crear usuario y base de datos

**Ubuntu:**
```bash
sudo -u postgres psql
```

**Windows:**
```cmd
psql -U postgres
```

**Ejecutar en psql:**
```sql
-- Crear usuario
CREATE USER inteltrack WITH PASSWORD 'inteltrack123';

-- Crear base de datos
CREATE DATABASE inteltrack OWNER inteltrack;

-- Conectarse
\c inteltrack

-- Instalar extensiones REQUERIDAS
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Dar permisos
GRANT ALL PRIVILEGES ON DATABASE inteltrack TO inteltrack;
GRANT ALL ON SCHEMA public TO inteltrack;

-- Verificar
\dx
-- Debe mostrar: pg_trgm, pgcrypto

\q
```

### 6.2 Verificar conexion
```bash
psql -U inteltrack -d inteltrack -h localhost -c "SELECT version();"
# Password: inteltrack123
```

---

## 7. CONFIGURACION DE OLLAMA (IA)

### 7.1 Modelos requeridos
```bash
# Modelo de chat (OBLIGATORIO)
ollama pull llama3

# Modelo de embeddings (OBLIGATORIO)
ollama pull nomic-embed-text

# Verificar
ollama list
# NAME                 SIZE
# llama3:latest        4.7 GB
# nomic-embed-text     274 MB
```

### 7.2 Verificar que Ollama esta corriendo
```bash
curl http://localhost:11434/api/tags
```

### 7.3 Iniciar Ollama como servicio (Ubuntu)
```bash
# Si no inicia automaticamente
ollama serve &

# O crear servicio systemd (ver OLLAMA_IA.md)
```

### 7.4 Iniciar Ollama (Windows)
- Ollama se inicia automaticamente al instalar
- Si no: ejecutar `ollama serve` en terminal

---

## 8. CONFIGURACION DEL BACKEND

### 8.1 Ubicacion del proyecto
```
/home/usuario/Repositories/inteltrack/inteltrack-backend/
```

### 8.2 Archivo application.properties
Ubicacion: `src/main/resources/application.properties`

**Valores ACTUALES del proyecto:**
```properties
# Servidor
server.port=8095

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/inteltrack
spring.datasource.username=inteltrack
spring.datasource.password=inteltrack123

# JPA
spring.jpa.hibernate.ddl-auto=none

# Flyway
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3
spring.ai.ollama.embedding.model=nomic-embed-text

# CORS (frontend)
inteltrack.cors.origenes-permitidos=http://localhost:5173
```

### 8.3 Compilar backend
```bash
cd inteltrack-backend

# Limpiar y compilar
mvn clean compile -DskipTests

# Primera vez: descargara dependencias (~5-10 min)
```

### 8.4 Ejecutar migraciones de BD
```bash
mvn flyway:migrate
```

Las migraciones crean:
- V1: Usuarios y autenticacion
- V2: Personas, empresas, vehiculos
- V3: Biometria (huellas, ADN)
- V4: Casos e investigaciones
- V5: Relaciones
- V6: Stored procedures
- V7: Datos de prueba (50 personas, 20 empresas, etc.)

### 8.5 Iniciar backend
```bash
mvn spring-boot:run
```

El backend estara en: **http://localhost:8095**

---

## 9. CONFIGURACION DEL FRONTEND

### 9.1 Ubicacion
```
/home/usuario/Repositories/inteltrack/inteltrack-ui/
```

### 9.2 Instalar dependencias
```bash
cd inteltrack-ui
npm install
```

### 9.3 Configuracion vite.config.ts
```typescript
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8095',
        changeOrigin: true,
      },
    },
  },
})
```

### 9.4 Iniciar frontend
```bash
npm run dev
```

El frontend estara en: **http://localhost:5173**

---

## 10. RECONOCIMIENTO FACIAL

### 10.1 Dependencias (ya en package.json)
```json
{
  "@vladmandic/face-api": "^1.7.15",
  "@tensorflow/tfjs": "^4.22.0",
  "@tensorflow/tfjs-backend-cpu": "^4.22.0"
}
```

### 10.2 Copiar modelos faciales
```bash
cd inteltrack-ui

# Crear carpeta si no existe
mkdir -p public/models

# Copiar modelos desde node_modules
cp node_modules/@vladmandic/face-api/model/* public/models/
```

### 10.3 Verificar modelos
```bash
ls -la public/models/
# Debe mostrar:
# ssd_mobilenetv1_model.bin          (5.6 MB)
# face_landmark_68_model.bin         (350 KB)
# face_recognition_model.bin         (6.4 MB)
# ... y sus archivos .json
```

### 10.4 Uso en la aplicacion
- Escribir `@rostro` en el chat de IA
- Se abre modal de reconocimiento facial
- Capturar/subir imagen
- Sistema compara con personas en BD

---

## 11. ORDEN DE LEVANTAMIENTO

**IMPORTANTE: Seguir este orden exacto**

### Paso 1: PostgreSQL
```bash
# Ubuntu
sudo systemctl start postgresql
sudo systemctl status postgresql

# Windows
net start postgresql-x64-16
```

### Paso 2: Redis
```bash
# Ubuntu
sudo systemctl start redis-server
redis-cli ping   # PONG

# Windows
redis-server
# En otra terminal: redis-cli ping
```

### Paso 3: Ollama
```bash
# Verificar que esta corriendo
curl http://localhost:11434/api/tags

# Si no esta corriendo:
ollama serve &
```

### Paso 4: Backend
```bash
cd inteltrack-backend
mvn spring-boot:run

# Esperar mensaje:
# Started InteltrackApplication in X.XXX seconds
```

### Paso 5: Frontend
```bash
cd inteltrack-ui
npm run dev

# Esperar mensaje:
# VITE ready in XXX ms
# Local: http://localhost:5173/
```

### Paso 6: Abrir navegador
```
http://localhost:5173
```

---

## 12. VERIFICACION DE FUNCIONAMIENTO

### 12.1 PostgreSQL
```bash
psql -U inteltrack -d inteltrack -c "SELECT COUNT(*) FROM personas;"
# Debe mostrar ~50 registros
```

### 12.2 Redis
```bash
redis-cli ping
# PONG
```

### 12.3 Ollama
```bash
curl http://localhost:11434/api/tags
# Debe listar llama3 y nomic-embed-text
```

### 12.4 Backend
```bash
curl http://localhost:8095/actuator/health
# {"status":"UP"}
```

### 12.5 Frontend
```bash
curl -s -o /dev/null -w "%{http_code}" http://localhost:5173
# 200
```

### 12.6 Login de prueba
1. Abrir http://localhost:5173
2. Ingresar: admin / Admin123!
3. Debe mostrar el dashboard

---

## 13. CREDENCIALES

### Base de Datos PostgreSQL
| Campo | Valor |
|-------|-------|
| Host | localhost |
| Puerto | 5432 |
| Base de datos | inteltrack |
| Usuario | inteltrack |
| Contrasena | inteltrack123 |

### Aplicacion IntelTrack
| Usuario | Contrasena | Rol |
|---------|------------|-----|
| admin | Admin123! | ADMINISTRADOR |
| supervisor | Super123! | SUPERVISOR |
| analista | Analista123! | ANALISTA |

### Puertos
| Servicio | Puerto |
|----------|--------|
| Frontend | 5173 |
| Backend | 8095 |
| PostgreSQL | 5432 |
| Redis | 6379 |
| Ollama | 11434 |

---

## 14. SOLUCION DE PROBLEMAS

### Error: Puerto 8095 en uso
```bash
# Ubuntu
sudo lsof -i :8095
sudo kill -9 <PID>

# Windows
netstat -ano | findstr :8095
taskkill /F /PID <PID>
```

### Error: PostgreSQL no conecta
```bash
# Verificar servicio
sudo systemctl status postgresql

# Verificar pg_hba.conf permite conexiones locales
sudo nano /etc/postgresql/16/main/pg_hba.conf
# Cambiar "peer" a "md5" en linea de conexiones locales
sudo systemctl restart postgresql
```

### Error: Ollama no responde
```bash
# Verificar proceso
ps aux | grep ollama

# Reiniciar
pkill ollama
ollama serve &

# Verificar modelos
ollama list
```

### Error: Migraciones fallan
```bash
# Limpiar y re-ejecutar
mvn flyway:clean
mvn flyway:migrate
```

### Error: Modelos faciales no cargan
```bash
# Verificar que existen
ls -la inteltrack-ui/public/models/

# Si no existen, copiar
cd inteltrack-ui
cp node_modules/@vladmandic/face-api/model/* public/models/
```

### Error: Backend no compila
```bash
# Limpiar cache de Maven
mvn clean
rm -rf target

# Recompilar
mvn compile -DskipTests
```

### Error: Frontend no inicia
```bash
# Limpiar y reinstalar
cd inteltrack-ui
rm -rf node_modules .vite
npm cache clean --force
npm install
npm run dev
```

---

## SCRIPTS DE INICIO RAPIDO

### Ubuntu: iniciar-inteltrack.sh
```bash
#!/bin/bash
echo "=== Iniciando IntelTrack ==="

# Servicios
sudo systemctl start postgresql
sudo systemctl start redis-server
ollama serve &
sleep 5

# Backend
cd ~/Repositories/inteltrack/inteltrack-backend
nohup mvn spring-boot:run > /tmp/backend.log 2>&1 &
sleep 15

# Frontend
cd ~/Repositories/inteltrack/inteltrack-ui
nohup npm run dev > /tmp/frontend.log 2>&1 &

echo "Frontend: http://localhost:5173"
echo "Backend: http://localhost:8095"
```

### Windows: iniciar-inteltrack.bat
```batch
@echo off
echo === Iniciando IntelTrack ===

start /min "" redis-server
start /min "" ollama serve
timeout /t 5

cd inteltrack-backend
start "" mvn spring-boot:run
timeout /t 15

cd ..\inteltrack-ui
start "" npm run dev

echo Frontend: http://localhost:5173
echo Backend: http://localhost:8095
```

---

**Ultima actualizacion:** 2026-04-30
**Version:** 2.0
