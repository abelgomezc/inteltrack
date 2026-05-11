# IntelTrack - Plataforma de Investigacion Criminal OSINT

Sistema de investigacion criminal que integra analisis biometrico (ADN/Huellas), grafos de relaciones y busqueda OSINT.

> **AVISO LEGAL:** Este sistema fue desarrollado con fines academicos y de demostracion tecnica. Todos los datos son completamente ficticios.

---

## Arquitectura del Sistema

```
┌─────────────────────────────────────────────────────────────────────┐
│                         INTELTRACK                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────┐         ┌─────────────────┐                  │
│   │   FRONTEND      │   API   │    BACKEND      │                  │
│   │                 │ ──────► │                 │                  │
│   │  React 18       │  REST   │  Spring Boot    │                  │
│   │  TypeScript     │  JWT    │  Java 21        │                  │
│   │  Tailwind CSS   │         │                 │                  │
│   │  Vite           │         │                 │                  │
│   │  Cytoscape.js   │         │                 │                  │
│   └─────────────────┘         └────────┬────────┘                  │
│                                        │                            │
│                               ┌────────▼────────┐                  │
│                               │   PostgreSQL    │                  │
│                               │   + pgvector    │                  │
│                               │   + pg_trgm     │                  │
│                               └─────────────────┘                  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Stack Tecnologico

| Componente | Tecnologia | Version |
|------------|------------|---------|
| Backend | Spring Boot | 3.2.5 |
| Java | OpenJDK | 21 |
| Frontend | React | 18 |
| Build Tool | Vite | 5.x |
| Estilos | Tailwind CSS | 3.x |
| Base de Datos | PostgreSQL | 16 |
| Grafos | Cytoscape.js | 3.x |
| Autenticacion | JWT | - |

---

## Instalacion

### Requisitos Previos

- Java 21+
- Node.js 18+
- PostgreSQL 16+
- Maven 3.9+

### 1. Base de Datos

```bash
# Crear base de datos
sudo -u postgres psql -c "CREATE DATABASE inteltrack;"
sudo -u postgres psql -c "CREATE USER inteltrack WITH PASSWORD 'inteltrack123';"
sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE inteltrack TO inteltrack;"

# Extensiones necesarias
sudo -u postgres psql -d inteltrack -c "CREATE EXTENSION IF NOT EXISTS pg_trgm;"
sudo -u postgres psql -d inteltrack -c "CREATE EXTENSION IF NOT EXISTS pgcrypto;"
```

### 2. Backend

```bash
cd inteltrack-backend

# Compilar
mvn clean compile

# Ejecutar migraciones Flyway
mvn flyway:migrate

# Iniciar servidor (puerto 8095)
mvn spring-boot:run
```

### 3. Frontend

```bash
cd inteltrack-ui

# Instalar dependencias
npm install

# Iniciar servidor de desarrollo (puerto 5173)
npm run dev
```

### 4. Acceso

- **Frontend:** http://localhost:5173
- **Backend API:** http://localhost:8095/api/v1

**Credenciales de prueba:**
| Usuario | Contrasena | Rol |
|---------|------------|-----|
| admin | Admin123! | ADMINISTRADOR |
| supervisor | Super123! | SUPERVISOR |
| analista | Analista123! | ANALISTA |

---

## Modulos del Sistema

### 1. Busqueda OSINT
Motor de busqueda que consulta multiples fuentes:
- Base de datos de personas
- Casos criminales
- Biometria (ADN y huellas)
- Fuentes externas (en desarrollo)

### 2. Gestion de Personas
Perfiles completos con:
- Datos personales
- Nivel de riesgo (BAJO, MEDIO, ALTO, CRITICO)
- Antecedentes
- Relaciones con otras personas

### 3. Casos Criminales
Expedientes de investigacion con:
- Tipo de delito (HOMICIDIO, ROBO, FRAUDE, etc.)
- Estado (ABIERTO, EN_INVESTIGACION, RESUELTO, etc.)
- Prioridad (BAJA, MEDIA, ALTA, URGENTE, CRITICA)
- Evidencias asociadas

### 4. Biometria

#### Huellas Dactilares
- Registro de huellas por persona
- Huellas latentes de escenas del crimen
- Comparacion por hash de minutiae

#### Perfiles de ADN
- Loci STR estandar (D3S1358, vWA, FGA, D8S1179, D21S11, etc.)
- Muestras de escena vs registros conocidos
- Comparador de ADN con porcentaje de coincidencia

### 5. Grafo de Relaciones
Visualizacion de conexiones entre personas:
- Tipos: FAMILIAR, ROMANTICA, SOCIO_NEGOCIO, COMPLICE, etc.
- Nivel de confianza: CONFIRMADO, PROBABLE, SOSPECHOSO

---

## Flujo de Investigacion Criminal

```
┌─────────────────────────────────────────────────────────────────────┐
│                    FLUJO DE INVESTIGACION                           │
└─────────────────────────────────────────────────────────────────────┘

  1. ESCENA DEL CRIMEN
     │
     ├──► Recoleccion de evidencia
     │    - Muestras de sangre/saliva (ADN)
     │    - Huellas dactilares latentes
     │    - Fibras, objetos
     │
     ▼
  2. LABORATORIO FORENSE
     │
     ├──► Analisis de ADN (extraccion loci STR)
     ├──► Analisis de huellas (hash minutiae)
     │
     ▼
  3. SISTEMA INTELTRACK
     │
     ├──► Biometria → Comparar ADN
     │    Ingresa loci STR de la muestra
     │    Sistema busca coincidencias en BD
     │
     ├──► Resultado: Lista de posibles coincidencias
     │    con porcentaje (100% = IDENTIDAD)
     │
     ▼
  4. IDENTIFICACION DE SOSPECHOSO
     │
     ├──► Ver perfil del sospechoso
     ├──► Consultar antecedentes
     ├──► Ver grafo de relaciones
     │    (descubrir conexiones con victima)
     │
     ▼
  5. VINCULACION AL CASO
     │
     ├──► Asignar evidencia biometrica a persona
     ├──► Documentar en el caso
     └──► Generar reporte
```

---

## API Endpoints Principales

### Autenticacion
```
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
```

### Personas
```
GET    /api/v1/personas              # Listar
GET    /api/v1/personas/{id}         # Detalle
GET    /api/v1/personas/buscar?q=    # Buscar
POST   /api/v1/personas              # Crear
PUT    /api/v1/personas/{id}         # Actualizar
```

### Casos
```
GET    /api/v1/casos                 # Listar
GET    /api/v1/casos/{id}            # Detalle
POST   /api/v1/casos                 # Crear
PUT    /api/v1/casos/{id}            # Actualizar
```

### Biometria - ADN
```
GET    /api/v1/biometria/adn                    # Listar
GET    /api/v1/biometria/adn/{id}               # Detalle
GET    /api/v1/biometria/adn/buscar?q=          # Buscar
POST   /api/v1/biometria/adn                    # Crear
POST   /api/v1/biometria/adn/comparar           # Comparar loci STR
PUT    /api/v1/biometria/adn/{id}/asignar/{pid} # Asignar a persona
GET    /api/v1/biometria/adn/estadisticas       # Stats
```

### Biometria - Huellas
```
GET    /api/v1/biometria/huellas                # Listar
GET    /api/v1/biometria/huellas/{id}           # Detalle
GET    /api/v1/biometria/huellas/buscar?q=      # Buscar
POST   /api/v1/biometria/huellas                # Crear
POST   /api/v1/biometria/huellas/comparar       # Comparar hash
GET    /api/v1/biometria/huellas/estadisticas   # Stats
```

### Grafo
```
GET    /api/v1/grafo/persona/{id}?profundidad=2  # Grafo de relaciones
```

---

## Comparador de ADN - Guia de Uso

### Loci STR Soportados

| Loci | Descripcion | Ejemplo |
|------|-------------|---------|
| D3S1358 | Cromosoma 3 | 15,17 |
| vWA | Factor von Willebrand | 16,18 |
| FGA | Fibrinogeno alfa | 21,24 |
| D8S1179 | Cromosoma 8 | 12,14 |
| D21S11 | Cromosoma 21 | 29,30 |
| D18S51 | Cromosoma 18 | 14,16 |
| D5S818 | Cromosoma 5 | 11,13 |
| D13S317 | Cromosoma 13 | 9,12 |
| D7S820 | Cromosoma 7 | 10,11 |
| Amelogenina | Sexo | X,Y (masc) / X,X (fem) |

### Interpretacion de Resultados

| Nivel | Porcentaje | Significado |
|-------|------------|-------------|
| IDENTIDAD | 100% | Misma persona |
| MUY ALTA | 90-99% | Probable coincidencia |
| ALTA | 70-89% | Requiere verificacion |
| MODERADA | 50-69% | Posible parentesco |
| BAJA | 30-49% | Parentesco lejano |
| SIN COINCIDENCIA | <30% | No relacionado |

### Ejemplo de Uso

```json
POST /api/v1/biometria/adn/comparar
{
  "d3s1358": "16,18",
  "vwa": "14,17",
  "fga": "22,25",
  "d8s1179": "11,13",
  "d21s11": "28,31",
  "amelogenina": "X,Y"
}
```

---

## Caso de Ejemplo: CASO-2024-0042

### Resumen
Homicidio en bodega industrial. Victima con multiples heridas de arma blanca.

### Personas Involucradas

| Rol | Nombre | Nivel Riesgo |
|-----|--------|--------------|
| VICTIMA | Roberto Carlos Mendoza Vera | BAJO |
| SOSPECHOSO | Marco Antonio Villacis Ramos | CRITICO |
| TESTIGO | Maria Elena Suarez Gomez | BAJO |
| PERSONA INTERES | Carmen Lucia Bravo Andrade | MEDIO |

### Triangulo de Relaciones (MOVIL)

```
        Carmen Bravo ◄─── EX-PAREJA ───► Marco Villacis
        (Esposa)                         (SOSPECHOSO)
             │                                │
          CASADA                          CONFLICTO
             │                                │
             ▼                                ▼
        Roberto Mendoza ◄────── ASESINO? ─────
        (VICTIMA)
```

### Evidencia Biometrica

**ADN:**
- `ADN-VIC-042-01`: Victima (referencia autopsia)
- `ADN-ESC-042-01`: Sangre en escena - SIN IDENTIFICAR
- `ADN-REG-052`: Sospechoso (registro antecedentes)

**Coincidencia:** ADN de escena = ADN del sospechoso (100%)

**Huellas:**
- `HUE-LAT-042-01`: Latente en arma - SIN IDENTIFICAR
- `HUE-REG-052-01`: Sospechoso (registro antecedentes)
- `HUE-VIC-042-01`: Victima (descarte)

**Coincidencia:** Huella latente = Huella del sospechoso (mismo hash)

### Conclusion
Marco Villacis es el sospechoso principal:
- ADN coincide con sangre en escena
- Huella coincide con arma homicida
- Ex-pareja de la esposa de la victima (MOVIL)
- Visto discutiendo con victima dias antes (TESTIGO)

---

## Restaurar Base de Datos

Si necesitas restaurar el backup:

```bash
# Restaurar desde backup
PGPASSWORD=inteltrack123 psql -h localhost -U inteltrack -d inteltrack < inteltrack_backup.sql
```

---

## Estructura del Proyecto

```
inteltrack/
├── inteltrack-backend/          # Backend Spring Boot
│   ├── src/main/java/com/inteltrack/
│   │   ├── auth/                # Autenticacion JWT
│   │   ├── biometria/           # ADN y Huellas
│   │   ├── busqueda/            # Motor OSINT
│   │   ├── caso/                # Casos criminales
│   │   ├── config/              # Configuracion
│   │   ├── grafo/               # Grafos de relaciones
│   │   └── objetivo/            # Personas, empresas
│   └── src/main/resources/
│       ├── application.properties
│       └── db/migration/        # Migraciones Flyway
│
├── inteltrack-ui/               # Frontend React
│   ├── src/
│   │   ├── api/                 # Cliente Axios
│   │   ├── components/          # Componentes UI
│   │   ├── pages/               # Paginas
│   │   ├── store/               # Estado (Zustand)
│   │   └── types/               # TypeScript types
│   └── package.json
│
├── inteltrack_backup.sql        # Backup de BD
└── README.md                    # Este archivo
```

---

## Desarrollo

### Compilar Backend
```bash
cd inteltrack-backend
mvn clean package -DskipTests
```

### Build Frontend
```bash
cd inteltrack-ui
npm run build
```

### Logs
```bash
# Backend logs
tail -f /tmp/backend.log

# O directamente
cd inteltrack-backend && mvn spring-boot:run
```

---

## Licencia

Proyecto academico - Solo para fines educativos y de demostracion.

---

*Desarrollado con Spring Boot, React y PostgreSQL*
# inteltrack
