# IntelTrack - Configuracion de Ollama e IA Local

Guia completa para configurar la inteligencia artificial local con Ollama en IntelTrack.

---

## Resumen

IntelTrack utiliza **Ollama** como motor de IA local, lo que significa:
- Todos los datos se procesan localmente
- No se envia informacion a servidores externos
- Funciona sin conexion a internet (despues de descargar modelos)
- Control total sobre los modelos utilizados

---

## Stack de IA

| Componente | Version | Funcion |
|------------|---------|---------|
| Ollama | Latest | Runtime de modelos LLM |
| Spring AI | 1.0.0-M6 | Integracion con Spring Boot |
| llama3 | 8B | Modelo principal para chat y analisis |
| nomic-embed-text | 137M | Embeddings para busqueda semantica |

---

## Instalacion de Ollama

### Ubuntu/Linux

```bash
# Instalar Ollama
curl -fsSL https://ollama.ai/install.sh | sh

# Verificar instalacion
ollama --version
# ollama version 0.1.x

# El servicio se inicia automaticamente
# Verificar que esta corriendo
curl http://localhost:11434/api/tags
```

### Windows

**Opcion A: Instalador Grafico**
1. Descargar de https://ollama.com/download/windows
2. Ejecutar el instalador
3. Ollama se inicia automaticamente

**Opcion B: Usando winget**
```powershell
winget install Ollama.Ollama
```

**Verificar instalacion:**
```cmd
ollama --version
curl http://localhost:11434/api/tags
```

### macOS

```bash
# Usando Homebrew
brew install ollama

# O descargar de https://ollama.com/download/mac
```

---

## Descarga de Modelos

### Modelos Requeridos

```bash
# 1. Modelo principal para chat y analisis (~4.7 GB)
ollama pull llama3

# 2. Modelo de embeddings para busqueda semantica (~274 MB)
ollama pull nomic-embed-text
```

### Verificar Modelos Instalados

```bash
ollama list

# Salida esperada:
# NAME                    ID              SIZE      MODIFIED
# llama3:latest           365c0bd3c000    4.7 GB    X hours ago
# nomic-embed-text:latest 0a109f422b47    274 MB    X hours ago
```

### Modelos Alternativos (Opcional)

```bash
# Modelo mas pequeno (si tienes poca RAM)
ollama pull llama3.2:3b     # 2.0 GB - Menos preciso pero mas rapido

# Modelo mas grande (si tienes GPU potente)
ollama pull llama3:70b      # 40 GB - Mas preciso

# Modelo en espanol
ollama pull llama3.1        # Mejor soporte multilenguaje
```

---

## Configuracion en Spring Boot

### application.properties

```properties
# =====================================================
# Spring AI - Ollama (IA Local)
# =====================================================

# URL del servidor Ollama (puerto por defecto: 11434)
spring.ai.ollama.base-url=http://localhost:11434

# Modelo para chat y analisis
spring.ai.ollama.chat.model=llama3

# Parametros del modelo
spring.ai.ollama.chat.options.temperature=0.7
spring.ai.ollama.chat.options.num-predict=2048
spring.ai.ollama.chat.options.top-k=40
spring.ai.ollama.chat.options.top-p=0.9

# Modelo para embeddings (busqueda semantica)
spring.ai.ollama.embedding.model=nomic-embed-text

# =====================================================
# Configuracion IntelTrack IA
# =====================================================

# Habilitar funcionalidades de IA
inteltrack.ia.enabled=true

# Timeout para respuestas de IA (segundos)
inteltrack.ia.timeout-seconds=120

# Maximo de tokens en respuesta
inteltrack.ia.max-tokens=4096

# Cachear respuestas de IA
inteltrack.ia.cache-respuestas=true
```

### Dependencias Maven (pom.xml)

```xml
<!-- Spring AI BOM -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>1.0.0-M6</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<!-- Spring AI Ollama Starter -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-ollama-spring-boot-starter</artifactId>
</dependency>

<!-- pgvector para embeddings en PostgreSQL -->
<dependency>
    <groupId>com.pgvector</groupId>
    <artifactId>pgvector</artifactId>
    <version>0.1.4</version>
</dependency>
```

---

## Arquitectura de IA

### Flujo de Procesamiento

```
┌─────────────────┐     ┌──────────────────┐     ┌─────────────────┐
│   Frontend      │────▶│   Backend        │────▶│   Ollama        │
│   React         │     │   Spring Boot    │     │   localhost     │
│                 │     │   Spring AI      │     │   :11434        │
└─────────────────┘     └──────────────────┘     └─────────────────┘
                               │
                               ▼
                        ┌──────────────────┐
                        │   PostgreSQL     │
                        │   + pgvector     │
                        │   (embeddings)   │
                        └──────────────────┘
```

### Componentes del Backend

```
com/inteltrack/ia/
├── config/
│   └── OllamaConfig.java         # Configuracion del cliente Ollama
├── service/
│   ├── IaAnalisisService.java    # Interface del servicio
│   └── IaAnalisisServiceImpl.java # Implementacion
├── dto/
│   ├── AnalisisRequest.java      # Request para analisis
│   └── AnalisisResponse.java     # Response con resultado
├── controller/
│   └── IaController.java         # Endpoints REST
└── PromptBuilder.java            # Constructor de prompts
```

---

## Funcionalidades de IA

### 1. Analisis de Perfil de Persona

```java
// Endpoint
POST /api/v1/ia/analizar-persona/{id}

// Respuesta
{
  "analisis": "Basado en el perfil de Juan Pérez...",
  "nivelRiesgoSugerido": "ALTO",
  "patrones": ["Conexiones con organizaciones criminales", "..."],
  "recomendaciones": ["Vigilancia activa", "..."]
}
```

### 2. Analisis de Caso Criminal

```java
// Endpoint
POST /api/v1/ia/analizar-caso/{id}

// Respuesta
{
  "resumen": "Caso de homicidio con evidencia biométrica...",
  "hipotesis": ["El sospechoso principal es...", "..."],
  "proximosPasos": ["Analizar registros telefónicos", "..."]
}
```

### 3. Busqueda Semantica

```java
// Endpoint
POST /api/v1/ia/buscar-semantica
{
  "consulta": "personas relacionadas con lavado de dinero en Guayaquil"
}

// Respuesta
{
  "resultados": [
    { "tipo": "PERSONA", "id": 42, "relevancia": 0.89, ... },
    { "tipo": "EMPRESA", "id": 15, "relevancia": 0.76, ... }
  ]
}
```

### 4. Chat Interactivo

```java
// Endpoint (SSE - Server-Sent Events)
GET /api/v1/ia/chat?mensaje=Analiza las conexiones de la persona ID 42

// Respuesta streaming
data: {"fragmento": "Analizando..."}
data: {"fragmento": " la persona Juan Pérez tiene..."}
data: {"fragmento": " 5 conexiones directas con..."}
data: {"finalizado": true}
```

---

## Prompts del Sistema

### Prompt Base

```java
public class PromptBuilder {

    private static final String SYSTEM_PROMPT = """
        Eres un analista de inteligencia especializado en OSINT.
        Tu trabajo es analizar información de personas, empresas y casos
        para detectar patrones, conexiones y riesgos.

        Reglas:
        1. Sé objetivo y basate en los datos proporcionados
        2. Indica claramente cuando algo es una hipótesis vs un hecho
        3. Responde en español
        4. Sé conciso pero completo
        5. Destaca información crítica o de alto riesgo
        """;

    public String buildPersonaPrompt(Persona persona) {
        return SYSTEM_PROMPT + "\n\nAnaliza el siguiente perfil:\n" +
               formatearPersona(persona);
    }
}
```

---

## Embeddings y Busqueda Semantica

### Configuracion de pgvector

```sql
-- Extension pgvector (ya incluida en migraciones)
CREATE EXTENSION IF NOT EXISTS vector;

-- Tabla para embeddings de personas
CREATE TABLE persona_embeddings (
    id BIGSERIAL PRIMARY KEY,
    persona_id BIGINT REFERENCES personas(id),
    embedding vector(768),  -- nomic-embed-text produce 768 dimensiones
    texto_fuente TEXT,
    fecha_generacion TIMESTAMP DEFAULT NOW()
);

-- Indice para busqueda por similitud
CREATE INDEX ON persona_embeddings
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);
```

### Generar Embeddings

```java
@Service
public class EmbeddingService {

    @Autowired
    private EmbeddingClient embeddingClient;

    public float[] generarEmbedding(String texto) {
        EmbeddingResponse response = embeddingClient.embed(texto);
        return response.getResult().getOutput();
    }

    public List<PersonaMatch> buscarSimilares(String consulta, int limit) {
        float[] queryEmbedding = generarEmbedding(consulta);
        return personaEmbeddingRepository.findSimilares(queryEmbedding, limit);
    }
}
```

---

## Iniciar Ollama como Servicio

### Ubuntu/Linux (systemd)

```bash
# Crear archivo de servicio
sudo nano /etc/systemd/system/ollama.service
```

Contenido:
```ini
[Unit]
Description=Ollama AI Service
After=network.target

[Service]
Type=simple
User=ollama
Group=ollama
ExecStart=/usr/local/bin/ollama serve
Restart=always
RestartSec=3
Environment="HOME=/var/lib/ollama"

[Install]
WantedBy=multi-user.target
```

```bash
# Crear usuario ollama
sudo useradd -r -s /bin/false -d /var/lib/ollama ollama
sudo mkdir -p /var/lib/ollama
sudo chown ollama:ollama /var/lib/ollama

# Habilitar servicio
sudo systemctl daemon-reload
sudo systemctl enable ollama
sudo systemctl start ollama
sudo systemctl status ollama
```

### Windows (Servicio)

```powershell
# Ollama se instala como servicio automaticamente
# Verificar en Servicios de Windows (services.msc)

# O usando NSSM para control manual
nssm install OllamaService "C:\Users\Usuario\AppData\Local\Programs\Ollama\ollama.exe" serve
nssm start OllamaService
```

---

## Verificacion de Funcionamiento

### 1. Verificar Ollama

```bash
# API funcionando
curl http://localhost:11434/api/tags

# Test rapido de chat
curl http://localhost:11434/api/generate -d '{
  "model": "llama3",
  "prompt": "Hola, responde brevemente",
  "stream": false
}'
```

### 2. Verificar desde Backend

```bash
# Endpoint de verificacion
curl http://localhost:8095/api/v1/ia/verificar-conexion

# Respuesta esperada
{
  "conectado": true,
  "mensaje": "Ollama conectado correctamente",
  "modelos": ["llama3", "nomic-embed-text"],
  "version": "0.1.x"
}
```

### 3. Test de Analisis

```bash
# Con autenticacion JWT
TOKEN="tu-jwt-token"

curl -X POST http://localhost:8095/api/v1/ia/analizar-persona/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json"
```

---

## Solucion de Problemas

### Error: "connection refused" a localhost:11434

**Causa:** Ollama no esta corriendo

**Solucion:**
```bash
# Linux
sudo systemctl start ollama
# o
ollama serve

# Windows
# Iniciar desde menu inicio o
ollama serve
```

### Error: "model not found"

**Causa:** Modelo no descargado

**Solucion:**
```bash
ollama pull llama3
ollama pull nomic-embed-text
ollama list  # Verificar
```

### Error: "out of memory"

**Causa:** RAM insuficiente para el modelo

**Solucion:**
```bash
# Usar modelo mas pequeno
ollama pull llama3.2:3b  # 2 GB vs 4.7 GB

# Actualizar application.properties
spring.ai.ollama.chat.model=llama3.2:3b
```

### Error: Respuestas muy lentas

**Causa:** CPU lento o modelo grande

**Solucion:**
```properties
# Reducir tokens maximos
spring.ai.ollama.chat.options.num-predict=1024

# Reducir timeout
inteltrack.ia.timeout-seconds=60
```

### Error: "CUDA out of memory" (GPU)

**Causa:** GPU sin suficiente VRAM

**Solucion:**
```bash
# Forzar uso de CPU
OLLAMA_HOST=0.0.0.0 CUDA_VISIBLE_DEVICES="" ollama serve
```

---

## Requisitos de Hardware

### Minimos (CPU)
| Recurso | Minimo | Recomendado |
|---------|--------|-------------|
| RAM | 8 GB | 16 GB |
| CPU | 4 cores | 8 cores |
| Disco | 10 GB | 20 GB |

### Con GPU (Opcional)
| GPU | VRAM | Modelos Soportados |
|-----|------|--------------------|
| RTX 3060 | 12 GB | llama3 (8B) |
| RTX 4080 | 16 GB | llama3 (8B), mistral |
| RTX 4090 | 24 GB | llama3 (70B parcial) |

---

## Monitoreo y Logs

### Ver logs de Ollama

```bash
# Linux
journalctl -u ollama -f

# Windows
# Ver en Event Viewer o archivo de log en AppData

# Alternativa: iniciar manualmente para ver logs
ollama serve 2>&1 | tee /tmp/ollama.log
```

### Metricas

```bash
# Ver uso de recursos
ollama ps

# Ver estadisticas del modelo
curl http://localhost:11434/api/show -d '{"name":"llama3"}'
```

---

## Actualizacion de Ollama

### Ubuntu/Linux

```bash
# Actualizar Ollama
curl -fsSL https://ollama.ai/install.sh | sh

# Actualizar modelos
ollama pull llama3
ollama pull nomic-embed-text
```

### Windows

```powershell
# Descargar nueva version de https://ollama.com/download/windows
# O usar winget
winget upgrade Ollama.Ollama
```

---

## Referencias

- [Ollama Documentation](https://ollama.ai/docs)
- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [pgvector GitHub](https://github.com/pgvector/pgvector)
- [Llama 3 Model Card](https://ollama.ai/library/llama3)

---

**Ultima actualizacion:** 2026-04-30
**Version:** 1.0
