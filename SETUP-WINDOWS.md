# IntelTrack - Guia de Instalacion para Windows 10/11

Guia paso a paso para instalar y ejecutar IntelTrack en Windows.

---

## Requisitos del Sistema

### Hardware Minimo
- **CPU:** 4 nucleos (8 recomendado para Ollama)
- **RAM:** 8 GB minimo (16 GB recomendado)
- **Disco:** 25 GB libres
- **GPU:** Opcional (NVIDIA para aceleracion de IA)

### Software a Instalar
| Software | Version | Descarga |
|----------|---------|----------|
| Java 21 | Temurin 21 LTS | https://adoptium.net/temurin/releases/?version=21 |
| Node.js | 20 LTS | https://nodejs.org/ |
| PostgreSQL | 16.x | https://www.postgresql.org/download/windows/ |
| Redis | 7.x | https://github.com/microsoftarchive/redis/releases |
| Maven | 3.9+ | https://maven.apache.org/download.cgi |
| Ollama | Latest | https://ollama.com/download/windows |

---

## Paso 1: Instalar Java 21 (Temurin)

### Opcion A: Instalador Grafico
1. Descargar de https://adoptium.net/temurin/releases/?version=21
2. Seleccionar: **Windows x64** → **JDK** → **.msi**
3. Ejecutar el instalador
4. **IMPORTANTE:** Marcar la opcion "Set JAVA_HOME variable"

### Opcion B: Usando Chocolatey
```powershell
# Ejecutar PowerShell como Administrador
choco install temurin21 -y
```

### Verificar Instalacion
```cmd
java -version
# Debe mostrar: openjdk version "21.x.x"

echo %JAVA_HOME%
# Debe mostrar: C:\Program Files\Eclipse Adoptium\jdk-21.x.x
```

---

## Paso 2: Instalar Node.js 20 LTS

### Opcion A: Instalador Grafico
1. Descargar de https://nodejs.org/
2. Seleccionar version **20.x.x LTS**
3. Ejecutar instalador con opciones por defecto

### Opcion B: Usando Chocolatey
```powershell
choco install nodejs-lts -y
```

### Verificar Instalacion
```cmd
node -v
# v20.x.x

npm -v
# 10.x.x
```

---

## Paso 3: Instalar PostgreSQL 16

### Descarga e Instalacion
1. Descargar de https://www.postgresql.org/download/windows/
2. Usar instalador de **EnterpriseDB**
3. Durante instalacion:
   - Puerto: **5432** (por defecto)
   - Usuario superuser: **postgres**
   - Contrasena: (elegir una segura, ej: `postgres123`)
   - Locale: Spanish, Ecuador (o tu preferencia)
4. Al finalizar, desmarcar "Launch Stack Builder"

### Configurar Variable de Entorno
Agregar PostgreSQL al PATH:
1. Buscar "Variables de entorno" en Windows
2. Editar "Path" del sistema
3. Agregar: `C:\Program Files\PostgreSQL\16\bin`

### Crear Base de Datos y Usuario
Abrir **SQL Shell (psql)** desde el menu inicio:
```sql
-- Conectarse como postgres
-- Cuando pida password, usar la que pusiste en la instalacion

-- Crear usuario
CREATE USER inteltrack WITH PASSWORD 'inteltrack123';

-- Crear base de datos
CREATE DATABASE inteltrack OWNER inteltrack;

-- Conectarse a la base de datos
\c inteltrack

-- Instalar extensiones
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Dar permisos
GRANT ALL PRIVILEGES ON DATABASE inteltrack TO inteltrack;
GRANT ALL ON SCHEMA public TO inteltrack;

-- Verificar
\l
-- Debe mostrar la base de datos 'inteltrack'

\q
```

### Verificar Conexion
```cmd
psql -U inteltrack -d inteltrack -c "SELECT version();"
# Pedira password: inteltrack123
# Debe mostrar: PostgreSQL 16.x
```

---

## Paso 4: Instalar Redis

### Opcion A: Descargar Release
1. Ir a https://github.com/microsoftarchive/redis/releases
2. Descargar **Redis-x64-3.0.504.msi** (o version mas reciente)
3. Ejecutar instalador
4. Marcar "Add Redis to PATH"

### Opcion B: Usando Chocolatey
```powershell
choco install redis-64 -y
```

### Iniciar Redis
```cmd
# Iniciar servidor
redis-server

# En otra terminal, verificar
redis-cli ping
# PONG
```

### Configurar como Servicio (Opcional)
```cmd
# Instalar como servicio de Windows
redis-server --service-install

# Iniciar servicio
redis-server --service-start
```
sudo service redis-server start
 redis-cli ping
---

## Paso 5: Instalar Maven

### Opcion A: Manual
1. Descargar de https://maven.apache.org/download.cgi
2. Descargar **apache-maven-3.9.x-bin.zip**
3. Extraer en `C:\Program Files\Apache\maven`
4. Agregar al PATH: `C:\Program Files\Apache\maven\bin`
5. Crear variable MAVEN_HOME: `C:\Program Files\Apache\maven`

### Opcion B: Usando Chocolatey
```powershell
choco install maven -y
```

### Verificar Instalacion
```cmd
mvn -version
# Apache Maven 3.9.x
```

---

## Paso 6: Instalar Ollama (IA Local)

### Instalacion
1. Descargar de https://ollama.com/download/windows
2. Ejecutar instalador
3. Ollama se instalara y ejecutara automaticamente

### Descargar Modelos
Abrir terminal (CMD o PowerShell):
```cmd
# Modelo principal para chat/analisis (~4.7 GB)
ollama pull llama3

# Modelo para embeddings (~274 MB)
ollama pull nomic-embed-text

# Verificar modelos instalados
ollama list
 ollama run llama3.2
/bye

```

### Verificar API
```cmd
curl http://localhost:11434/api/tags
```

---

## Paso 7: Configurar el Proyecto

### Copiar Proyecto
Copiar la carpeta `inteltrack` a tu directorio preferido:
```
C:\Users\TuUsuario\Repositories\inteltrack\
```

### Verificar application.properties
Abrir `inteltrack-backend\src\main\resources\application.properties` y verificar:

```properties
# ==============================================
# CONFIGURACION PARA WINDOWS
# ==============================================

# Servidor
server.port=8095

# PostgreSQL - Verificar que coincida con tu instalacion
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

# JWT (ya configurado)
# No modificar a menos que sea necesario

# CORS - Frontend
inteltrack.cors.origenes-permitidos=http://localhost:5173,http://localhost:5174
```

---

## Paso 8: Compilar y Ejecutar Backend

### Abrir Terminal en la Carpeta del Backend
```cmd
cd C:\Users\TuUsuario\Repositories\inteltrack\inteltrack-backend
```

### Compilar
```cmd
mvn clean compile -DskipTests
```

**Nota:** La primera vez descargara dependencias (~5-10 minutos)

### Ejecutar Migraciones de Base de Datos
```cmd
mvn flyway:migrate
```

### Iniciar Backend
```cmd
mvn spring-boot:run
```

El backend estara disponible en: **http://localhost:8095**

### Verificar
```cmd
# En otra terminal
curl http://localhost:8095/actuator/health
# {"status":"UP"}
```

---

## Paso 9: Configurar y Ejecutar Frontend

### Abrir Nueva Terminal
```cmd
cd C:\Users\TuUsuario\Repositories\inteltrack\inteltrack-ui
```

### Instalar Dependencias
```cmd
npm install
```

### Copiar Modelos de Reconocimiento Facial
```cmd
xcopy node_modules\@vladmandic\face-api\model\*.* public\models\ /E /I
```

### Iniciar Frontend
```cmd
npm run dev
```

El frontend estara disponible en: **http://localhost:5173**

---

## Paso 10: Acceder al Sistema

### URL de Acceso
Abrir navegador en: **http://localhost:5173**

### Credenciales por Defecto
| Usuario | Contrasena | Rol |
|---------|------------|-----|
| admin | Admin123! | ADMINISTRADOR |
| supervisor | Super123! | SUPERVISOR |
| analista | Analista123! | ANALISTA |

---

## Scripts de Inicio Rapido

### Crear archivo `iniciar-inteltrack.bat`
Crear este archivo en la carpeta raiz del proyecto:

```batch
@echo off
title IntelTrack - Iniciando Servicios
color 0A

echo ============================================
echo    INTELTRACK - Sistema de Investigacion
echo ============================================
echo.

REM Verificar que Redis este corriendo
echo [1/4] Verificando Redis...
redis-cli ping >nul 2>&1
if errorlevel 1 (
    echo      Iniciando Redis...
    start /min "" redis-server
    timeout /t 3 /nobreak >nul
) else (
    echo      Redis ya esta corriendo
)

REM Verificar Ollama
echo [2/4] Verificando Ollama...
curl -s http://localhost:11434/api/tags >nul 2>&1
if errorlevel 1 (
    echo      Iniciando Ollama...
    start /min "" ollama serve
    timeout /t 5 /nobreak >nul
) else (
    echo      Ollama ya esta corriendo
)

REM Iniciar Backend
echo [3/4] Iniciando Backend (Spring Boot)...
cd /d "%~dp0inteltrack-backend"
start "IntelTrack Backend" cmd /c "mvn spring-boot:run"
timeout /t 15 /nobreak >nul

REM Iniciar Frontend
echo [4/4] Iniciando Frontend (React)...
cd /d "%~dp0inteltrack-ui"
start "IntelTrack Frontend" cmd /c "npm run dev"

echo.
echo ============================================
echo    INTELTRACK INICIADO CORRECTAMENTE
echo ============================================
echo.
echo  Frontend: http://localhost:5173
echo  Backend:  http://localhost:8095
echo  Ollama:   http://localhost:11434
echo.
echo  Usuario: admin / Admin123!
echo.
echo  Presiona cualquier tecla para abrir el navegador...
pause >nul

start http://localhost:5173
```

### Crear archivo `detener-inteltrack.bat`
```batch
@echo off
title IntelTrack - Deteniendo Servicios

echo Deteniendo servicios de IntelTrack...

REM Detener procesos Java (Backend)
taskkill /F /IM java.exe /T 2>nul
echo Backend detenido.

REM Detener Node (Frontend)
taskkill /F /IM node.exe /T 2>nul
echo Frontend detenido.

echo.
echo Servicios detenidos. Redis y Ollama siguen corriendo.
pause
```

---

## Solucion de Problemas

### Error: "JAVA_HOME no definido"
```cmd
# Verificar JAVA_HOME
echo %JAVA_HOME%

# Si esta vacio, configurar manualmente:
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21.0.2.13-hotspot"
# Reiniciar terminal
```

### Error: "mvn no reconocido"
```cmd
# Agregar Maven al PATH
setx PATH "%PATH%;C:\Program Files\Apache\maven\bin"
# Reiniciar terminal
```

### Error de conexion a PostgreSQL
```cmd
# Verificar que PostgreSQL este corriendo
sc query postgresql-x64-16

# Si no esta corriendo:
net start postgresql-x64-16

# Verificar conexion
psql -U inteltrack -d inteltrack -c "SELECT 1;"
```

### Error: Puerto 8095 en uso
```cmd
# Ver que proceso usa el puerto
netstat -ano | findstr :8095

# Matar proceso (reemplazar PID)
taskkill /F /PID <PID>
```

### Redis no conecta
```cmd
# Verificar proceso
tasklist | findstr redis

# Si no esta corriendo
redis-server

# Verificar
redis-cli ping
```

### Ollama no responde
```cmd
# Verificar proceso
tasklist | findstr ollama

# Reiniciar
taskkill /F /IM ollama.exe
ollama serve

# Verificar API
curl http://localhost:11434/api/tags
```

### Frontend no carga
```cmd
cd inteltrack-ui

# Limpiar cache
rd /s /q node_modules
rd /s /q .vite

# Reinstalar
npm install
npm run dev
```

---

## Puertos Utilizados

| Servicio | Puerto | Verificar |
|----------|--------|-----------|
| Frontend | 5173 | http://localhost:5173 |
| Backend | 8095 | http://localhost:8095/actuator/health |
| PostgreSQL | 5432 | `psql -U inteltrack -d inteltrack` |
| Redis | 6379 | `redis-cli ping` |
| Ollama | 11434 | http://localhost:11434/api/tags |

---

## Configuracion del Firewall

Si necesitas acceder desde otras maquinas:

```powershell
# Ejecutar como Administrador

# Frontend
netsh advfirewall firewall add rule name="IntelTrack Frontend" dir=in action=allow protocol=TCP localport=5173

# Backend
netsh advfirewall firewall add rule name="IntelTrack Backend" dir=in action=allow protocol=TCP localport=8095
```

---

## Estructura de Carpetas en Windows

```
C:\Users\TuUsuario\Repositories\
└── inteltrack\
    ├── inteltrack-backend\
    │   ├── src\
    │   │   ├── main\
    │   │   │   ├── java\com\inteltrack\
    │   │   │   └── resources\
    │   │   │       ├── application.properties  ← Configuracion
    │   │   │       └── db\migration\           ← Migraciones SQL
    │   │   └── test\
    │   ├── target\                             ← Compilados (generado)
    │   └── pom.xml
    │
    ├── inteltrack-ui\
    │   ├── src\
    │   ├── public\
    │   │   └── models\                         ← Modelos faciales
    │   ├── node_modules\                       ← Dependencias (generado)
    │   └── package.json
    │
    ├── iniciar-inteltrack.bat                  ← Script de inicio
    ├── detener-inteltrack.bat                  ← Script de parada
    ├── README.md
    ├── SETUP-WINDOWS.md                        ← Esta guia
    └── SETUP-UBUNTU.md
```

---

## Resumen de Comandos

```cmd
# === BACKEND ===
cd inteltrack-backend
mvn clean compile -DskipTests    # Compilar
mvn flyway:migrate               # Ejecutar migraciones
mvn spring-boot:run              # Iniciar

# === FRONTEND ===
cd inteltrack-ui
npm install                      # Instalar dependencias
npm run dev                      # Iniciar desarrollo
npm run build                    # Compilar produccion

# === SERVICIOS ===
redis-server                     # Iniciar Redis
redis-cli ping                   # Verificar Redis
ollama serve                     # Iniciar Ollama
ollama list                      # Ver modelos
```

---

**Ultima actualizacion:** 2026-05-01
**Version:** 1.1

---

## Notas Importantes

### Sobre los espacios en credenciales
El sistema aplica `trim()` automaticamente a los campos de usuario y contrasena durante el login, por lo que espacios accidentales al inicio o final no causaran problemas.

### Verificacion rapida de servicios
```cmd
REM Verificar todos los servicios
curl http://localhost:8095/actuator/health
curl http://localhost:11434/api/tags
redis-cli ping
psql -U inteltrack -d inteltrack -c "SELECT 1;"
```


![alt text](image.png)