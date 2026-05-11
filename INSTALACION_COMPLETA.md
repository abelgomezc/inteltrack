# IntelTrack - Guía de Instalación Completa

## Requisitos del Sistema

### Hardware Mínimo
- CPU: 4 cores
- RAM: 8 GB (16 GB recomendado para Ollama)
- Disco: 20 GB libres

### Software Base
| Software | Versión | Propósito |
|----------|---------|-----------|
| Java | 21 (LTS) | Backend Spring Boot |
| Node.js | 20.x (LTS) | Frontend React |
| PostgreSQL | 16.x | Base de datos |
| Redis | 7.x | Caché y sesiones |
| Ollama | latest | IA local (LLM) |

---

## Instalación en Ubuntu/Debian

### 1. Actualizar Sistema
```bash
sudo apt update && sudo apt upgrade -y
```

### 2. Instalar Java 21
```bash
# Opción 1: OpenJDK
sudo apt install openjdk-21-jdk -y

# Opción 2: Eclipse Temurin (recomendado)
wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo apt-key add -
echo "deb https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt update
sudo apt install temurin-21-jdk -y

# Verificar
java -version
# openjdk version "21.x.x"
```

### 3. Instalar Node.js 20
```bash
# Usando NodeSource
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install nodejs -y

# Verificar
node -v  # v20.x.x
npm -v   # 10.x.x
```

### 4. Instalar PostgreSQL 16 con pgvector
```bash
# Agregar repositorio PostgreSQL
sudo sh -c 'echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" > /etc/apt/sources.list.d/pgdg.list'
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -
sudo apt update

# Instalar PostgreSQL 16
sudo apt install postgresql-16 postgresql-contrib-16 -y

# Instalar pgvector (extensión para embeddings)
sudo apt install postgresql-16-pgvector -y

# Iniciar servicio
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Verificar
psql --version  # psql (PostgreSQL) 16.x
```

### 5. Configurar Base de Datos
```bash
# Acceder como usuario postgres
sudo -u postgres psql

# Ejecutar en psql:
CREATE USER inteltrack WITH PASSWORD 'Intel2024!';
CREATE DATABASE inteltrack_db OWNER inteltrack;
\c inteltrack_db
CREATE EXTENSION IF NOT EXISTS pgvector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
GRANT ALL PRIVILEGES ON DATABASE inteltrack_db TO inteltrack;
\q
```

### 6. Instalar Redis 7
```bash
# Instalar Redis
sudo apt install redis-server -y

# Configurar para producción (opcional)
sudo sed -i 's/supervised no/supervised systemd/' /etc/redis/redis.conf

# Iniciar servicio
sudo systemctl start redis-server
sudo systemctl enable redis-server

# Verificar
redis-cli ping  # PONG
```

### 7. Instalar Ollama (IA Local)
```bash
# Instalar Ollama
curl -fsSL https://ollama.ai/install.sh | sh

# Descargar modelos necesarios
ollama pull llama3              # Modelo principal (~4.7 GB)
ollama pull nomic-embed-text    # Embeddings (~274 MB)

# Verificar instalación
ollama list
# NAME                ID              SIZE
# llama3:latest       ...             4.7 GB
# nomic-embed-text    ...             274 MB

# Verificar API
curl http://localhost:11434/api/tags
```

### 8. Instalar Maven
```bash
sudo apt install maven -y

# Verificar
mvn -version  # Apache Maven 3.x.x
```

---

## Instalación en Windows

### 1. Instalar Chocolatey (Gestor de Paquetes)
```powershell
# Ejecutar PowerShell como Administrador
Set-ExecutionPolicy Bypass -Scope Process -Force
[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072
iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
```

### 2. Instalar Dependencias con Chocolatey
```powershell
# Java 21
choco install temurin21 -y

# Node.js 20
choco install nodejs-lts -y

# PostgreSQL 16
choco install postgresql16 -y

# Redis (Windows port)
choco install redis-64 -y

# Maven
choco install maven -y

# Git (si no está instalado)
choco install git -y
```

### 3. Instalar pgvector en Windows
```powershell
# Descargar pgvector precompilado para Windows
# https://github.com/pgvector/pgvector/releases

# O compilar desde fuente (requiere Visual Studio Build Tools)
git clone https://github.com/pgvector/pgvector.git
cd pgvector
# Seguir instrucciones de compilación para Windows
```

### 4. Instalar Ollama en Windows
```powershell
# Descargar instalador de https://ollama.ai/download/windows
# O usar winget:
winget install Ollama.Ollama

# Después de instalar, abrir terminal y ejecutar:
ollama pull llama3
ollama pull nomic-embed-text
```

### 5. Configurar PostgreSQL
```powershell
# Abrir pgAdmin o psql
psql -U postgres

# Ejecutar:
CREATE USER inteltrack WITH PASSWORD 'Intel2024!';
CREATE DATABASE inteltrack_db OWNER inteltrack;
\c inteltrack_db
CREATE EXTENSION IF NOT EXISTS pgvector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
GRANT ALL PRIVILEGES ON DATABASE inteltrack_db TO inteltrack;
\q
```

---

## Configuración del Proyecto

### 1. Clonar/Copiar Proyecto
```bash
cd /home/usuario/Repositories  # o tu directorio preferido
# Si tienes el proyecto en ZIP, descomprimirlo aquí
```

### 2. Configurar Backend
```bash
cd inteltrack/inteltrack-backend

# Copiar configuración de ejemplo
cp src/main/resources/application.properties.example src/main/resources/application.properties

# Editar application.properties con tus valores:
```

**application.properties:**
```properties
# Server
server.port=8095

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/inteltrack_db
spring.datasource.username=inteltrack
spring.datasource.password=Intel2024!
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Flyway (migraciones)
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Ollama (IA)
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3
spring.ai.ollama.chat.options.temperature=0.7
spring.ai.ollama.embedding.model=nomic-embed-text

# JWT
jwt.secret=TuClaveSecretaMuyLargaYSeguraDeAlMenos256Bits
jwt.expiration=86400000

# Logging
logging.level.com.inteltrack=INFO
```

### 3. Configurar Frontend
```bash
cd inteltrack/inteltrack-ui

# Instalar dependencias
npm install

# Copiar modelos de reconocimiento facial
cp node_modules/@vladmandic/face-api/model/* public/models/
```

---

## Dependencias del Proyecto

### Backend (pom.xml)
```xml
<!-- Versiones principales -->
<properties>
    <java.version>21</java.version>
    <spring-boot.version>3.2.5</spring-boot.version>
    <spring-ai.version>1.0.0-M1</spring-ai.version>
    <postgresql.version>42.7.3</postgresql.version>
    <flyway.version>10.10.0</flyway.version>
</properties>

<!-- Dependencias clave -->
<dependencies>
    <!-- Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- Spring AI + Ollama -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-ollama-spring-boot-starter</artifactId>
    </dependency>

    <!-- PostgreSQL -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <version>${postgresql.version}</version>
    </dependency>

    <!-- pgvector -->
    <dependency>
        <groupId>com.pgvector</groupId>
        <artifactId>pgvector</artifactId>
        <version>0.1.4</version>
    </dependency>

    <!-- Flyway -->
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
    </dependency>

    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.5</version>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

### Frontend (package.json)
```json
{
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.22.3",
    "@tanstack/react-query": "^5.28.4",
    "axios": "^1.6.8",
    "zustand": "^4.5.2",
    "cytoscape": "^3.28.1",
    "cytoscape-cola": "^2.5.1",
    "@vladmandic/face-api": "^1.7.15",
    "@tensorflow/tfjs": "^4.22.0",
    "@tensorflow/tfjs-backend-cpu": "^4.22.0",
    "react-icons": "^5.0.1",
    "tailwindcss": "^3.4.1",
    "typescript": "^5.4.2",
    "vite": "^5.1.6"
  }
}
```

---

## Versiones de Software Probadas

| Componente | Versión | Notas |
|------------|---------|-------|
| Ubuntu | 22.04 / 24.04 | Probado |
| Windows | 10 / 11 | Probado |
| Java | 21.0.2 | Temurin/OpenJDK |
| Node.js | 20.12.0 | LTS |
| npm | 10.5.0 | Incluido con Node |
| PostgreSQL | 16.2 | Con pgvector 0.6.0 |
| Redis | 7.2.4 | Stack incluido |
| Ollama | 0.1.32+ | Con llama3 |
| Maven | 3.9.6 | Para compilar |

### Modelos de IA
| Modelo | Versión | Tamaño | Uso |
|--------|---------|--------|-----|
| llama3 | latest | 4.7 GB | Chat/Análisis |
| nomic-embed-text | latest | 274 MB | Embeddings |

### Modelos de Reconocimiento Facial
| Modelo | Archivo | Tamaño | Uso |
|--------|---------|--------|-----|
| SSD MobileNet v1 | ssd_mobilenetv1_model.bin | 5.6 MB | Detección |
| Face Landmark 68 | face_landmark_68_model.bin | 350 KB | Landmarks |
| Face Recognition | face_recognition_model.bin | 6.4 MB | Descriptores |

---

## Levantar el Proyecto

### Script de Inicio Rápido (Linux/Mac)
```bash
#!/bin/bash
# start-inteltrack.sh

echo "=== Iniciando IntelTrack ==="

# 1. Verificar servicios
echo "Verificando PostgreSQL..."
sudo systemctl start postgresql

echo "Verificando Redis..."
sudo systemctl start redis-server

echo "Verificando Ollama..."
ollama serve &
sleep 3

# 2. Backend
echo "Iniciando Backend..."
cd inteltrack-backend
mvn spring-boot:run &
sleep 10

# 3. Frontend
echo "Iniciando Frontend..."
cd ../inteltrack-ui
npm run dev &

echo "=== IntelTrack iniciado ==="
echo "Frontend: http://localhost:5173"
echo "Backend:  http://localhost:8095"
echo "Ollama:   http://localhost:11434"
```

### Script de Inicio (Windows)
```batch
@echo off
REM start-inteltrack.bat

echo === Iniciando IntelTrack ===

REM 1. Iniciar PostgreSQL (si no está como servicio)
net start postgresql-x64-16

REM 2. Iniciar Redis
start "" redis-server

REM 3. Iniciar Ollama
start "" ollama serve

timeout /t 5

REM 4. Backend
echo Iniciando Backend...
cd inteltrack-backend
start "" mvn spring-boot:run

timeout /t 15

REM 5. Frontend
echo Iniciando Frontend...
cd ..\inteltrack-ui
start "" npm run dev

echo === IntelTrack iniciado ===
echo Frontend: http://localhost:5173
echo Backend:  http://localhost:8095
```

### Comandos Individuales

```bash
# Terminal 1 - PostgreSQL (ya debería estar corriendo como servicio)
sudo systemctl status postgresql

# Terminal 2 - Redis (ya debería estar corriendo como servicio)
sudo systemctl status redis-server

# Terminal 3 - Ollama
ollama serve

# Terminal 4 - Backend
cd inteltrack-backend
mvn spring-boot:run

# Terminal 5 - Frontend
cd inteltrack-ui
npm run dev
```

---

## Verificación de Instalación

### 1. Verificar Servicios
```bash
# PostgreSQL
psql -U inteltrack -d inteltrack_db -c "SELECT version();"
# Debería mostrar: PostgreSQL 16.x

# pgvector
psql -U inteltrack -d inteltrack_db -c "SELECT * FROM pg_extension WHERE extname='vector';"
# Debería mostrar la extensión

# Redis
redis-cli ping
# PONG

# Ollama
curl http://localhost:11434/api/tags
# Debería listar los modelos
```

### 2. Verificar Backend
```bash
# Health check
curl http://localhost:8095/actuator/health
# {"status":"UP"}

# Verificar IA
curl http://localhost:8095/api/v1/ia/verificar-conexion
# {"conectado":true,"mensaje":"Ollama conectado","modelo":"llama3"}
```

### 3. Verificar Frontend
```bash
# Abrir navegador
xdg-open http://localhost:5173  # Linux
start http://localhost:5173     # Windows
```

---

## Solución de Problemas Comunes

### PostgreSQL no inicia
```bash
# Ver logs
sudo journalctl -u postgresql

# Reiniciar
sudo systemctl restart postgresql
```

### Redis no conecta
```bash
# Verificar puerto
netstat -tlnp | grep 6379

# Reiniciar
sudo systemctl restart redis-server
```

### Ollama no responde
```bash
# Verificar proceso
ps aux | grep ollama

# Reiniciar
pkill ollama
ollama serve
```

### Error de CORS en Frontend
Verificar que el backend tenga configurado CORS:
```java
// SecurityConfig.java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:5173"));
    config.setAllowedMethods(List.of("*"));
    config.setAllowedHeaders(List.of("*"));
    // ...
}
```

### Modelos faciales no cargan
```bash
# Verificar que existan
ls -la inteltrack-ui/public/models/

# Si no existen, copiar
cp node_modules/@vladmandic/face-api/model/* public/models/
```

---

## Puertos Utilizados

| Servicio | Puerto | Descripción |
|----------|--------|-------------|
| Frontend (Vite) | 5173 | React dev server |
| Backend (Spring) | 8095 | API REST |
| PostgreSQL | 5432 | Base de datos |
| Redis | 6379 | Cache |
| Ollama | 11434 | API de IA |

---

## Credenciales por Defecto

| Servicio | Usuario | Contraseña |
|----------|---------|------------|
| PostgreSQL | inteltrack | Intel2024! |
| IntelTrack App | admin | Admin123! |
| Redis | - | Sin contraseña |

---

**Última actualización**: 2026-04-29
**Versión del documento**: 1.0
