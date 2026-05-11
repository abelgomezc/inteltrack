# IntelTrack - Guía de Instalación Completa

## Requisitos Previos

| Componente | Versión | Descripción |
|------------|---------|-------------|
| Java | 21+ | JDK con soporte para Virtual Threads |
| Node.js | 18+ | Para el frontend React |
| PostgreSQL | 16+ | Base de datos principal |
| Redis | 7+ | Cache y sesiones |
| Maven | 3.9+ | Build del backend |
| Git | 2.x | Control de versiones |

---

## 1. PostgreSQL + pgvector

### Linux (Ubuntu/Debian)

```bash
# Instalar PostgreSQL 16
sudo apt update
sudo apt install postgresql-16 postgresql-contrib-16

# Iniciar servicio
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Crear usuario y base de datos
sudo -u postgres psql
```

```sql
-- En psql:
CREATE USER inteltrack WITH PASSWORD 'inteltrack123';
CREATE DATABASE inteltrack OWNER inteltrack;
GRANT ALL PRIVILEGES ON DATABASE inteltrack TO inteltrack;
\q
```

#### Instalar pgvector

**Opción A: Desde repositorio (si hay acceso a internet)**
```bash
sudo apt install postgresql-16-pgvector
```

**Opción B: Compilar manualmente**
```bash
# Descargar pgvector-0.7.0.tar.gz desde https://github.com/pgvector/pgvector/releases
cd /tmp
tar xzf pgvector-0.7.0.tar.gz
cd pgvector-0.7.0

# Compilar
sudo apt install build-essential postgresql-server-dev-16
make
sudo make install
```

**Habilitar extensión:**
```bash
sudo -u postgres psql -d inteltrack -c "CREATE EXTENSION IF NOT EXISTS vector;"
```

**Verificar:**
```bash
sudo -u postgres psql -d inteltrack -c "SELECT '[1,2,3]'::vector <-> '[4,5,6]'::vector AS distancia;"
```

### Windows

1. Descargar PostgreSQL 16 desde: https://www.postgresql.org/download/windows/
2. Ejecutar instalador, crear usuario `inteltrack` con contraseña `inteltrack123`
3. Crear base de datos `inteltrack`

**pgvector en Windows:**
- Descargar binario precompilado desde: https://github.com/pgvector/pgvector/releases
- Copiar `vector.dll` a `C:\Program Files\PostgreSQL\16\lib`
- Copiar `vector.control` y `vector--*.sql` a `C:\Program Files\PostgreSQL\16\share\extension`

```sql
-- En pgAdmin o psql:
CREATE EXTENSION IF NOT EXISTS vector;
```

---

## 2. Redis

### Linux
```bash
sudo apt install redis-server
sudo systemctl start redis
sudo systemctl enable redis

# Verificar
redis-cli ping
# Respuesta: PONG
```

### Windows
1. Descargar desde: https://github.com/microsoftarchive/redis/releases
2. O usar WSL2 con Redis de Linux
3. Ejecutar `redis-server.exe`

---

## 3. Ollama + Modelo Llama 3

### Linux

**Opción A: Instalación online (si hay acceso a internet)**
```bash
curl -fsSL https://ollama.com/install.sh | sh
ollama pull llama3
```

**Opción B: Instalación offline (red corporativa/proxy)**

1. Descargar `ollama-linux-amd64.tar.zst` desde otra red
   - URL: https://github.com/ollama/ollama/releases

2. Instalar:
```bash
# Instalar zstd si no está
sudo apt install zstd

# Descomprimir
cd /tmp
zstd -d ollama-linux-amd64.tar.zst -o ollama-linux-amd64.tar
tar xf ollama-linux-amd64.tar

# Instalar binario
sudo cp bin/ollama /usr/local/bin/
sudo chmod +x /usr/local/bin/ollama
sudo mkdir -p /usr/local/lib/ollama
sudo cp -r lib/ollama/* /usr/local/lib/ollama/

# Verificar
ollama --version
```

3. Descargar modelo GGUF manualmente:
   - URL: https://huggingface.co/lmstudio-community/Meta-Llama-3-8B-Instruct-GGUF
   - Archivo: `Meta-Llama-3-8B-Instruct-Q4_K_M.gguf` (~4.6 GB)

4. Importar modelo a Ollama:
```bash
# Crear Modelfile
cat > /tmp/Modelfile << 'EOF'
FROM /ruta/a/Meta-Llama-3-8B-Instruct-Q4_K_M.gguf

TEMPLATE """{{ if .System }}<|start_header_id|>system<|end_header_id|>

{{ .System }}<|eot_id|>{{ end }}{{ if .Prompt }}<|start_header_id|>user<|end_header_id|}

{{ .Prompt }}<|eot_id|>{{ end }}<|start_header_id|>assistant<|end_header_id|>

{{ .Response }}<|eot_id|>"""

PARAMETER stop "<|start_header_id|>"
PARAMETER stop "<|end_header_id|>"
PARAMETER stop "<|eot_id|>"

SYSTEM "Eres un asistente de análisis de inteligencia criminal. Respondes en español de forma precisa y profesional."
EOF

# Iniciar Ollama
ollama serve &

# Importar modelo (cambiar ruta al archivo .gguf)
ollama create llama3 -f /tmp/Modelfile

# Verificar
ollama list
```

5. Probar modelo:
```bash
ollama run llama3 "Hola, ¿qué es OSINT?"
```

### Windows

1. Descargar `OllamaSetup.exe` desde: https://ollama.com/download/windows
2. Ejecutar instalador
3. Ollama se inicia automáticamente como servicio

**Importar modelo offline:**
```powershell
# En PowerShell como Administrador

# Crear Modelfile
@"
FROM C:\Users\TuUsuario\Downloads\Meta-Llama-3-8B-Instruct-Q4_K_M.gguf

TEMPLATE """{{ if .System }}<|start_header_id|>system<|end_header_id|>

{{ .System }}<|eot_id|>{{ end }}{{ if .Prompt }}<|start_header_id|>user<|end_header_id|}

{{ .Prompt }}<|eot_id|>{{ end }}<|start_header_id|>assistant<|end_header_id|>

{{ .Response }}<|eot_id|>"""

PARAMETER stop "<|start_header_id|>"
PARAMETER stop "<|end_header_id|>"
PARAMETER stop "<|eot_id|>"

SYSTEM "Eres un asistente de análisis de inteligencia criminal. Respondes en español de forma precisa y profesional."
"@ | Out-File -FilePath C:\temp\Modelfile -Encoding UTF8

# Importar
ollama create llama3 -f C:\temp\Modelfile
```

---

## 4. Backend (Spring Boot)

### Configuración

Archivo: `inteltrack-backend/src/main/resources/application.properties`

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/inteltrack
spring.datasource.username=inteltrack
spring.datasource.password=inteltrack123

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Ollama (IA)
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3
inteltrack.ia.enabled=true

# Puerto del servidor
server.port=8095
```

### Ejecutar

```bash
cd inteltrack-backend

# Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run

# O con Maven instalado
mvn spring-boot:run
```

**Verificar:**
```bash
curl http://localhost:8095/actuator/health
```

---

## 5. Frontend (React + Vite)

### Instalar dependencias

```bash
cd inteltrack-ui
npm install
```

### Ejecutar

```bash
npm run dev
```

El frontend estará en: http://localhost:5173

---

## 6. Credenciales de Prueba

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| admin | Admin123 | ADMINISTRADOR |
| supervisor | Super123 | SUPERVISOR |
| analista | Anal123 | ANALISTA |

---

## 7. Verificación Final

### Checklist de servicios

| Servicio | Puerto | Comando de verificación |
|----------|--------|------------------------|
| PostgreSQL | 5432 | `psql -h localhost -U inteltrack -d inteltrack -c "SELECT 1"` |
| Redis | 6379 | `redis-cli ping` |
| Ollama | 11434 | `curl http://localhost:11434/api/tags` |
| Backend | 8095 | `curl http://localhost:8095/actuator/health` |
| Frontend | 5173 | Abrir en navegador |

### Verificar IA

```bash
# Login
TOKEN=$(curl -s -X POST "http://localhost:8095/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"nombreUsuario":"admin","contrasena":"Admin123"}' | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

# Verificar conexión IA
curl -s "http://localhost:8095/api/v1/ia/verificar-conexion" \
  -H "Authorization: Bearer $TOKEN"
```

Respuesta esperada:
```json
{"conectado":true,"mensaje":"Ollama está funcionando correctamente"}
```

---

## 8. Solución de Problemas

### Proxy corporativo bloqueando descargas

Si estás detrás de un proxy que intercepta SSL (como Fortinet):

1. Extraer certificado del proxy:
```bash
openssl s_client -connect registry.ollama.ai:443 -showcerts </dev/null 2>/dev/null > /tmp/certs.txt
```

2. Agregar al sistema:
```bash
# Extraer el certificado CA (el segundo en la cadena)
# Guardarlo como /usr/local/share/ca-certificates/proxy-ca.crt
sudo update-ca-certificates
```

### Puerto ya en uso

```bash
# Ver qué proceso usa el puerto
lsof -i :8095

# Matar proceso
fuser -k 8095/tcp
```

### Ollama no inicia

```bash
# Ver logs
cat /tmp/ollama.log

# Reiniciar
pkill ollama
ollama serve &
```

---

## 9. Comandos para Iniciar y Detener Servicios

### Linux (Ubuntu/Debian)

#### Iniciar Todo (en orden)

```bash
# 1. PostgreSQL (servicio del sistema - ya debería estar corriendo)
sudo systemctl start postgresql

# 2. Redis (servicio del sistema)
sudo systemctl start redis

# 3. Ollama (en background)
nohup ollama serve > /tmp/ollama.log 2>&1 &

# 4. Backend Spring Boot (en background)
cd /ruta/a/inteltrack/inteltrack-backend
nohup mvn spring-boot:run > /tmp/backend.log 2>&1 &

# 5. Frontend React (en background)
cd /ruta/a/inteltrack/inteltrack-ui
nohup npm run dev > /tmp/frontend.log 2>&1 &
```

#### Detener Todo

```bash
# Detener Frontend (puerto 5173)
fuser -k 5173/tcp

# Detener Backend (puerto 8095)
fuser -k 8095/tcp

# Detener Ollama
pkill -f "ollama serve"

# PostgreSQL y Redis (servicios del sistema - opcional, normalmente se dejan corriendo)
sudo systemctl stop redis
sudo systemctl stop postgresql
```

#### Verificar Estado

```bash
# Ver qué está corriendo
echo "PostgreSQL:"; pgrep -f postgres > /dev/null && echo "  ACTIVO" || echo "  DETENIDO"
echo "Redis:"; pgrep -f redis-server > /dev/null && echo "  ACTIVO" || echo "  DETENIDO"
echo "Ollama:"; pgrep -f "ollama serve" > /dev/null && echo "  ACTIVO" || echo "  DETENIDO"
echo "Backend:"; ss -tlnp | grep -q 8095 && echo "  ACTIVO (puerto 8095)" || echo "  DETENIDO"
echo "Frontend:"; ss -tlnp | grep -q 5173 && echo "  ACTIVO (puerto 5173)" || echo "  DETENIDO"
```

#### Script de Inicio Rápido (Linux)

Crear archivo `iniciar-inteltrack.sh`:
```bash
#!/bin/bash
echo "Iniciando IntelTrack..."

# Verificar PostgreSQL
sudo systemctl start postgresql 2>/dev/null
echo "✓ PostgreSQL"

# Verificar Redis
sudo systemctl start redis 2>/dev/null
echo "✓ Redis"

# Iniciar Ollama
pkill -f "ollama serve" 2>/dev/null
nohup ollama serve > /tmp/ollama.log 2>&1 &
sleep 3
echo "✓ Ollama"

# Iniciar Backend
cd /home/uservdi/Repositories/inteltrack/inteltrack-backend
pkill -f "spring-boot:run" 2>/dev/null
nohup mvn spring-boot:run > /tmp/backend.log 2>&1 &
sleep 30
echo "✓ Backend (esperando 30 segundos...)"

# Iniciar Frontend
cd /home/uservdi/Repositories/inteltrack/inteltrack-ui
nohup npm run dev > /tmp/frontend.log 2>&1 &
sleep 5
echo "✓ Frontend"

echo ""
echo "IntelTrack listo en: http://localhost:5173"
echo "Usuario: admin / Contraseña: Admin123"
```

#### Script de Parada (Linux)

Crear archivo `detener-inteltrack.sh`:
```bash
#!/bin/bash
echo "Deteniendo IntelTrack..."

fuser -k 5173/tcp 2>/dev/null
echo "✓ Frontend detenido"

fuser -k 8095/tcp 2>/dev/null
echo "✓ Backend detenido"

pkill -f "ollama serve" 2>/dev/null
echo "✓ Ollama detenido"

echo ""
echo "IntelTrack detenido. PostgreSQL y Redis siguen corriendo."
```

---

### Windows

#### Iniciar Todo (en orden)

```powershell
# 1. PostgreSQL (se inicia automáticamente como servicio)
net start postgresql-x64-16

# 2. Redis (si está instalado como servicio)
net start Redis
# O ejecutar manualmente:
Start-Process -FilePath "C:\Program Files\Redis\redis-server.exe" -WindowStyle Hidden

# 3. Ollama (se inicia automáticamente, o manualmente)
Start-Process -FilePath "ollama" -ArgumentList "serve" -WindowStyle Hidden

# 4. Backend Spring Boot
cd C:\ruta\a\inteltrack\inteltrack-backend
Start-Process -FilePath "cmd" -ArgumentList "/c mvn spring-boot:run" -WindowStyle Minimized

# 5. Frontend React
cd C:\ruta\a\inteltrack\inteltrack-ui
Start-Process -FilePath "cmd" -ArgumentList "/c npm run dev" -WindowStyle Minimized
```

#### Detener Todo

```powershell
# Detener Frontend y Backend (buscar por puerto)
$frontendPid = (Get-NetTCPConnection -LocalPort 5173 -ErrorAction SilentlyContinue).OwningProcess
if ($frontendPid) { Stop-Process -Id $frontendPid -Force }

$backendPid = (Get-NetTCPConnection -LocalPort 8095 -ErrorAction SilentlyContinue).OwningProcess
if ($backendPid) { Stop-Process -Id $backendPid -Force }

# Detener Ollama
Stop-Process -Name "ollama" -Force -ErrorAction SilentlyContinue

# Detener Redis (si no es servicio)
Stop-Process -Name "redis-server" -Force -ErrorAction SilentlyContinue

Write-Host "IntelTrack detenido"
```

#### Script de Inicio Rápido (Windows)

Crear archivo `iniciar-inteltrack.bat`:
```batch
@echo off
echo Iniciando IntelTrack...

echo Verificando PostgreSQL...
net start postgresql-x64-16 2>nul

echo Iniciando Ollama...
start /B ollama serve

echo Esperando 5 segundos...
timeout /t 5 /nobreak >nul

echo Iniciando Backend...
cd /d C:\ruta\a\inteltrack\inteltrack-backend
start /MIN cmd /c "mvn spring-boot:run"

echo Esperando 30 segundos para que inicie el backend...
timeout /t 30 /nobreak >nul

echo Iniciando Frontend...
cd /d C:\ruta\a\inteltrack\inteltrack-ui
start /MIN cmd /c "npm run dev"

echo.
echo IntelTrack listo en: http://localhost:5173
echo Usuario: admin / Contrasena: Admin123
pause
```

#### Script de Parada (Windows)

Crear archivo `detener-inteltrack.bat`:
```batch
@echo off
echo Deteniendo IntelTrack...

echo Buscando procesos en puertos...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :5173 ^| findstr LISTENING') do taskkill /PID %%a /F 2>nul
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8095 ^| findstr LISTENING') do taskkill /PID %%a /F 2>nul

echo Deteniendo Ollama...
taskkill /IM ollama.exe /F 2>nul

echo.
echo IntelTrack detenido.
pause
```

#### Verificar Estado (Windows)

```powershell
Write-Host "=== Estado de Servicios IntelTrack ===" -ForegroundColor Cyan

# PostgreSQL
$pg = Get-Service -Name "postgresql*" -ErrorAction SilentlyContinue
if ($pg.Status -eq "Running") { Write-Host "PostgreSQL: ACTIVO" -ForegroundColor Green }
else { Write-Host "PostgreSQL: DETENIDO" -ForegroundColor Red }

# Ollama
$ollama = Get-Process -Name "ollama" -ErrorAction SilentlyContinue
if ($ollama) { Write-Host "Ollama: ACTIVO" -ForegroundColor Green }
else { Write-Host "Ollama: DETENIDO" -ForegroundColor Red }

# Backend (puerto 8095)
$backend = Get-NetTCPConnection -LocalPort 8095 -ErrorAction SilentlyContinue
if ($backend) { Write-Host "Backend: ACTIVO (puerto 8095)" -ForegroundColor Green }
else { Write-Host "Backend: DETENIDO" -ForegroundColor Red }

# Frontend (puerto 5173)
$frontend = Get-NetTCPConnection -LocalPort 5173 -ErrorAction SilentlyContinue
if ($frontend) { Write-Host "Frontend: ACTIVO (puerto 5173)" -ForegroundColor Green }
else { Write-Host "Frontend: DETENIDO" -ForegroundColor Red }
```

---

## 10. Arquitectura del Sistema

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Frontend      │────▶│   Backend       │────▶│  PostgreSQL     │
│   React/Vite    │     │  Spring Boot    │     │  + pgvector     │
│   :5173         │     │  :8095          │     │  :5432          │
└─────────────────┘     └────────┬────────┘     └─────────────────┘
                                 │
                    ┌────────────┼────────────┐
                    ▼            ▼            ▼
            ┌───────────┐ ┌───────────┐ ┌───────────┐
            │   Redis   │ │  Ollama   │ │  Archivos │
            │   :6379   │ │  :11434   │ │  Subidos  │
            └───────────┘ └───────────┘ └───────────┘
```

---

## 11. Archivos Necesarios para Instalación Offline

Guardar estos archivos para instalación sin internet:

| Archivo | Tamaño | URL |
|---------|--------|-----|
| `ollama-linux-amd64.tar.zst` | ~2 GB | https://github.com/ollama/ollama/releases |
| `OllamaSetup.exe` (Windows) | ~100 MB | https://ollama.com/download/windows |
| `Meta-Llama-3-8B-Instruct-Q4_K_M.gguf` | ~4.6 GB | https://huggingface.co/lmstudio-community/Meta-Llama-3-8B-Instruct-GGUF |
| `pgvector-0.7.0.tar.gz` | ~50 KB | https://github.com/pgvector/pgvector/releases |

---

## Autor

Generado automáticamente para el proyecto IntelTrack.
Última actualización: Abril 2026
