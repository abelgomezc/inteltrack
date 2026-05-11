# IntelTrack - Guia de Instalacion para Ubuntu 22.04/24.04

Guia paso a paso para instalar y ejecutar IntelTrack en Ubuntu/Debian.

---

## Requisitos del Sistema

### Hardware Minimo
- **CPU:** 4 nucleos (8 recomendado para Ollama)
- **RAM:** 8 GB minimo (16 GB recomendado)
- **Disco:** 25 GB libres
- **GPU:** Opcional (NVIDIA para aceleracion de IA)

### Versiones Probadas
| Software | Version |
|----------|---------|
| Ubuntu | 22.04 LTS / 24.04 LTS |
| Java | 21 (Temurin/OpenJDK) |
| Node.js | 20.x LTS |
| PostgreSQL | 16.x |
| Redis | 7.x |
| Ollama | Latest |
| Maven | 3.9.x |

---

## Paso 1: Actualizar Sistema

```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y curl wget gnupg2 software-properties-common apt-transport-https ca-certificates
```

---

## Paso 2: Instalar Java 21

### Opcion A: OpenJDK (Repositorios Ubuntu)
```bash
sudo apt install openjdk-21-jdk -y
```

### Opcion B: Eclipse Temurin (Recomendado)
```bash
# Agregar repositorio Adoptium
wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo apt-key add -
echo "deb https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/adoptium.list

# Instalar
sudo apt update
sudo apt install temurin-21-jdk -y
```

### Verificar Instalacion
```bash
java -version
# openjdk version "21.x.x"

echo $JAVA_HOME
# /usr/lib/jvm/temurin-21-jdk-amd64 (o similar)
```

### Configurar JAVA_HOME (si no esta configurado)
```bash
# Agregar a ~/.bashrc
echo 'export JAVA_HOME=/usr/lib/jvm/temurin-21-jdk-amd64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
source ~/.bashrc
```

---

## Paso 3: Instalar Node.js 20 LTS

```bash
# Agregar repositorio NodeSource
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -

# Instalar Node.js
sudo apt install nodejs -y

# Verificar
node -v   # v20.x.x
npm -v    # 10.x.x
```

---

## Paso 4: Instalar PostgreSQL 16

### Agregar Repositorio Oficial
```bash
# Importar llave GPG
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -

# Agregar repositorio
echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" | sudo tee /etc/apt/sources.list.d/pgdg.list

# Actualizar e instalar
sudo apt update
sudo apt install postgresql-16 postgresql-contrib-16 -y
```

### Instalar Extensiones
```bash
# pgvector (para embeddings)
sudo apt install postgresql-16-pgvector -y
```

### Iniciar Servicio
```bash
sudo systemctl start postgresql
sudo systemctl enable postgresql
sudo systemctl status postgresql
```

### Crear Base de Datos y Usuario
```bash
# Acceder como usuario postgres
sudo -u postgres psql
```

En el prompt de psql:
```sql
-- Crear usuario
CREATE USER inteltrack WITH PASSWORD 'inteltrack123';

-- Crear base de datos
CREATE DATABASE inteltrack OWNER inteltrack;

-- Conectarse a la base de datos
\c inteltrack

-- Instalar extensiones
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS vector;

-- Dar permisos
GRANT ALL PRIVILEGES ON DATABASE inteltrack TO inteltrack;
GRANT ALL ON SCHEMA public TO inteltrack;

-- Verificar
\l
\dx

-- Salir
\q
```

### Verificar Conexion
```bash
psql -U inteltrack -d inteltrack -h localhost -c "SELECT version();"
# Password: inteltrack123
# PostgreSQL 16.x
```

---

## Paso 5: Instalar Redis 7

```bash
# Instalar Redis
sudo apt install redis-server -y

# Configurar para systemd
sudo sed -i 's/supervised no/supervised systemd/' /etc/redis/redis.conf

# Iniciar y habilitar
sudo systemctl restart redis-server
sudo systemctl enable redis-server

# Verificar
redis-cli ping
# PONG
```

---

## Paso 6: Instalar Maven

```bash
sudo apt install maven -y

# Verificar
mvn -version
# Apache Maven 3.x.x
```

---

## Paso 7: Instalar Ollama (IA Local)

### Instalacion
```bash
# Instalar Ollama
curl -fsSL https://ollama.ai/install.sh | sh

# Verificar instalacion
ollama --version
```

### Descargar Modelos
```bash
# Modelo principal para chat/analisis (~4.7 GB)
ollama pull llama3

# Modelo para embeddings (~274 MB)
ollama pull nomic-embed-text

# Verificar modelos
ollama list
```

### Configurar como Servicio (Opcional)
```bash
# Crear archivo de servicio
sudo tee /etc/systemd/system/ollama.service > /dev/null <<EOF
[Unit]
Description=Ollama AI Service
After=network.target

[Service]
Type=simple
User=$USER
ExecStart=/usr/local/bin/ollama serve
Restart=always
RestartSec=3

[Install]
WantedBy=multi-user.target
EOF

# Recargar y habilitar
sudo systemctl daemon-reload
sudo systemctl enable ollama
sudo systemctl start ollama
```

### Verificar API
```bash
curl http://localhost:11434/api/tags
```

---

## Paso 8: Configurar el Proyecto

### Ubicacion del Proyecto
El proyecto debe estar en:
```bash
/home/usuario/Repositories/inteltrack/
```

### Estructura
```
inteltrack/
├── inteltrack-backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/inteltrack/
│   │       └── resources/
│   │           ├── application.properties
│   │           └── db/migration/
│   └── pom.xml
├── inteltrack-ui/
│   ├── src/
│   ├── public/
│   └── package.json
└── README.md
```

### Verificar application.properties
El archivo `inteltrack-backend/src/main/resources/application.properties` debe tener:

```properties
# Servidor
server.port=8095

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/inteltrack
spring.datasource.username=inteltrack
spring.datasource.password=inteltrack123

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3
spring.ai.ollama.embedding.model=nomic-embed-text

# Zona horaria
spring.jpa.properties.hibernate.jdbc.time_zone=America/Guayaquil
```

---

## Paso 9: Compilar y Ejecutar Backend

### Abrir Terminal
```bash
cd /home/usuario/Repositories/inteltrack/inteltrack-backend
```

### Compilar
```bash
mvn clean compile -DskipTests
```

**Nota:** La primera vez descargara dependencias (~5-10 minutos)

### Ejecutar Migraciones
```bash
mvn flyway:migrate
```

### Iniciar Backend
```bash
mvn spring-boot:run
```

El backend estara disponible en: **http://localhost:8095**

### Ejecutar en Background (Opcional)
```bash
# Iniciar en background
nohup mvn spring-boot:run > /tmp/backend.log 2>&1 &

# Ver logs
tail -f /tmp/backend.log
```

### Verificar
```bash
curl http://localhost:8095/actuator/health
# {"status":"UP"}
```

---

## Paso 10: Configurar y Ejecutar Frontend

### Abrir Nueva Terminal
```bash
cd /home/usuario/Repositories/inteltrack/inteltrack-ui
```

### Instalar Dependencias
```bash
npm install
```

### Copiar Modelos de Reconocimiento Facial
```bash
mkdir -p public/models
cp node_modules/@vladmandic/face-api/model/* public/models/
```

### Iniciar Frontend
```bash
npm run dev
```

El frontend estara disponible en: **http://localhost:5173**

### Ejecutar en Background (Opcional)
```bash
nohup npm run dev > /tmp/frontend.log 2>&1 &
```

---

## Paso 11: Acceder al Sistema

### URL de Acceso
Abrir navegador en: **http://localhost:5173**

### Credenciales por Defecto
| Usuario | Contrasena | Rol |
|---------|------------|-----|
| admin | Admin123! | ADMINISTRADOR |
| supervisor | Super123! | SUPERVISOR |
| analista | Analista123! | ANALISTA |

---

## Script de Inicio Rapido

### Crear archivo `iniciar-inteltrack.sh`
```bash
#!/bin/bash
# iniciar-inteltrack.sh

echo "============================================"
echo "   INTELTRACK - Iniciando Servicios"
echo "============================================"

# Directorio del proyecto
PROJECT_DIR="/home/$(whoami)/Repositories/inteltrack"

# 1. Verificar PostgreSQL
echo "[1/5] Verificando PostgreSQL..."
if ! systemctl is-active --quiet postgresql; then
    sudo systemctl start postgresql
fi
echo "      PostgreSQL: OK"

# 2. Verificar Redis
echo "[2/5] Verificando Redis..."
if ! systemctl is-active --quiet redis-server; then
    sudo systemctl start redis-server
fi
echo "      Redis: OK"

# 3. Verificar Ollama
echo "[3/5] Verificando Ollama..."
if ! curl -s http://localhost:11434/api/tags > /dev/null 2>&1; then
    echo "      Iniciando Ollama..."
    ollama serve > /tmp/ollama.log 2>&1 &
    sleep 5
fi
echo "      Ollama: OK"

# 4. Iniciar Backend
echo "[4/5] Iniciando Backend..."
cd "$PROJECT_DIR/inteltrack-backend"
nohup mvn spring-boot:run > /tmp/backend.log 2>&1 &
BACKEND_PID=$!
echo "      Backend PID: $BACKEND_PID"
sleep 15

# 5. Iniciar Frontend
echo "[5/5] Iniciando Frontend..."
cd "$PROJECT_DIR/inteltrack-ui"
nohup npm run dev > /tmp/frontend.log 2>&1 &
FRONTEND_PID=$!
echo "      Frontend PID: $FRONTEND_PID"

# Esperar a que esten listos
sleep 5

echo ""
echo "============================================"
echo "   INTELTRACK INICIADO"
echo "============================================"
echo ""
echo "  Frontend: http://localhost:5173"
echo "  Backend:  http://localhost:8095"
echo "  Ollama:   http://localhost:11434"
echo ""
echo "  Usuario: admin / Admin123!"
echo ""
echo "  Logs:"
echo "    - Backend:  tail -f /tmp/backend.log"
echo "    - Frontend: tail -f /tmp/frontend.log"
echo "    - Ollama:   tail -f /tmp/ollama.log"
echo ""
```

### Dar permisos de ejecucion
```bash
chmod +x iniciar-inteltrack.sh
```

### Crear archivo `detener-inteltrack.sh`
```bash
#!/bin/bash
# detener-inteltrack.sh

echo "Deteniendo IntelTrack..."

# Detener Java (Backend)
pkill -f "spring-boot:run"
echo "Backend detenido."

# Detener Node (Frontend)
pkill -f "vite"
echo "Frontend detenido."

echo ""
echo "Servicios detenidos."
echo "PostgreSQL, Redis y Ollama siguen corriendo."
```

```bash
chmod +x detener-inteltrack.sh
```

---

## Solucion de Problemas

### PostgreSQL no inicia
```bash
# Ver logs
sudo journalctl -u postgresql -f

# Reiniciar
sudo systemctl restart postgresql

# Verificar estado
sudo systemctl status postgresql
```

### Redis no conecta
```bash
# Verificar proceso
ps aux | grep redis

# Verificar puerto
sudo netstat -tlnp | grep 6379

# Reiniciar
sudo systemctl restart redis-server
```

### Ollama no responde
```bash
# Verificar proceso
ps aux | grep ollama

# Reiniciar
pkill ollama
ollama serve &

# Verificar API
curl http://localhost:11434/api/tags
```

### Error "Port 8095 already in use"
```bash
# Ver que usa el puerto
sudo lsof -i :8095

# Matar proceso
sudo kill -9 $(sudo lsof -t -i:8095)
```

### Error de permisos en PostgreSQL
```bash
# Verificar archivo pg_hba.conf
sudo nano /etc/postgresql/16/main/pg_hba.conf

# Cambiar de "peer" a "md5" para conexiones locales:
# local   all   all   md5

# Reiniciar PostgreSQL
sudo systemctl restart postgresql
```

### Migraciones Flyway fallan
```bash
# Limpiar migraciones
mvn flyway:clean

# Re-ejecutar
mvn flyway:migrate
```

### Frontend no compila
```bash
# Limpiar cache
rm -rf node_modules .vite
npm cache clean --force

# Reinstalar
npm install
npm run dev
```

---

## Verificar Servicios

### Script de verificacion
```bash
#!/bin/bash
# verificar-servicios.sh

echo "=== Verificacion de Servicios IntelTrack ==="
echo ""

# PostgreSQL
echo -n "PostgreSQL: "
if systemctl is-active --quiet postgresql; then
    echo "ACTIVO"
else
    echo "INACTIVO"
fi

# Redis
echo -n "Redis: "
if redis-cli ping 2>/dev/null | grep -q "PONG"; then
    echo "ACTIVO"
else
    echo "INACTIVO"
fi

# Ollama
echo -n "Ollama: "
if curl -s http://localhost:11434/api/tags > /dev/null 2>&1; then
    echo "ACTIVO"
else
    echo "INACTIVO"
fi

# Backend
echo -n "Backend (8095): "
if curl -s http://localhost:8095/actuator/health 2>/dev/null | grep -q "UP"; then
    echo "ACTIVO"
else
    echo "INACTIVO"
fi

# Frontend
echo -n "Frontend (5173): "
if curl -s http://localhost:5173 > /dev/null 2>&1; then
    echo "ACTIVO"
else
    echo "INACTIVO"
fi

echo ""
```

---

## Puertos Utilizados

| Servicio | Puerto | Verificar |
|----------|--------|-----------|
| Frontend | 5173 | `curl http://localhost:5173` |
| Backend | 8095 | `curl http://localhost:8095/actuator/health` |
| PostgreSQL | 5432 | `psql -U inteltrack -d inteltrack` |
| Redis | 6379 | `redis-cli ping` |
| Ollama | 11434 | `curl http://localhost:11434/api/tags` |

---

## Comandos Utiles

```bash
# === SERVICIOS ===
sudo systemctl start postgresql
sudo systemctl start redis-server
ollama serve

# === BACKEND ===
cd inteltrack-backend
mvn clean compile -DskipTests    # Compilar
mvn flyway:migrate               # Migraciones
mvn spring-boot:run              # Iniciar

# === FRONTEND ===
cd inteltrack-ui
npm install                      # Instalar dependencias
npm run dev                      # Desarrollo
npm run build                    # Produccion

# === LOGS ===
tail -f /tmp/backend.log
tail -f /tmp/frontend.log
sudo journalctl -u postgresql -f
```

---

## Resumen de Credenciales

| Servicio | Usuario | Contrasena |
|----------|---------|------------|
| PostgreSQL | inteltrack | inteltrack123 |
| IntelTrack App | admin | Admin123! |
| Redis | - | Sin contrasena |

---

**Ultima actualizacion:** 2026-04-30
**Version:** 1.0
