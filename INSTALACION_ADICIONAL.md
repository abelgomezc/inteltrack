# IntelTrack - Guía de Instalación Adicional

Este documento describe cómo instalar los componentes opcionales que mejoran las funcionalidades de IntelTrack.

## 1. Ollama (IA Local)

Ollama permite ejecutar modelos de lenguaje de forma local, sin enviar datos a servicios externos.

### Instalación en Ubuntu/Debian

```bash
# Método 1: Script oficial
curl -fsSL https://ollama.ai/install.sh | sh

# Método 2: Descarga directa del binario
wget https://github.com/ollama/ollama/releases/latest/download/ollama-linux-amd64
chmod +x ollama-linux-amd64
sudo mv ollama-linux-amd64 /usr/local/bin/ollama
```

### Descargar modelos requeridos

```bash
# Modelo principal para análisis de texto
ollama pull llama3

# Modelo para embeddings (búsqueda semántica)
ollama pull nomic-embed-text
```

### Verificar instalación

```bash
# Verificar que Ollama está corriendo
curl http://localhost:11434/api/tags

# Probar el modelo
ollama run llama3 "Hola, soy un asistente de inteligencia."
```

### Iniciar Ollama como servicio

```bash
# Crear servicio systemd
sudo tee /etc/systemd/system/ollama.service > /dev/null << 'EOF'
[Unit]
Description=Ollama AI Server
After=network-online.target

[Service]
ExecStart=/usr/local/bin/ollama serve
User=root
Restart=always
RestartSec=3

[Install]
WantedBy=default.target
EOF

# Habilitar e iniciar
sudo systemctl daemon-reload
sudo systemctl enable ollama
sudo systemctl start ollama
```

### Habilitar en IntelTrack

Editar `application.properties`:

```properties
inteltrack.ia.enabled=true
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3
```

---

## 2. pgvector (Búsqueda Semántica en PostgreSQL)

pgvector permite almacenar y buscar embeddings vectoriales directamente en PostgreSQL.

### Instalación en Ubuntu 22.04 con PostgreSQL 14

```bash
# Instalar dependencias de compilación
sudo apt-get update
sudo apt-get install -y postgresql-server-dev-14 build-essential git

# Clonar y compilar pgvector
cd /tmp
git clone --branch v0.7.0 https://github.com/pgvector/pgvector.git
cd pgvector
make
sudo make install

# Verificar instalación
sudo -u postgres psql -c "CREATE EXTENSION IF NOT EXISTS vector;"
```

### Si apt tiene problemas de red (proxy/SSL)

```bash
# Descargar manualmente el release
wget https://github.com/pgvector/pgvector/archive/refs/tags/v0.7.0.tar.gz
tar xzf v0.7.0.tar.gz
cd pgvector-0.7.0
make
sudo make install
```

### Habilitar en la base de datos IntelTrack

```sql
-- Conectar a PostgreSQL
psql -h localhost -U inteltrack -d inteltrack

-- Crear extensión
CREATE EXTENSION IF NOT EXISTS vector;

-- Verificar
SELECT * FROM pg_extension WHERE extname = 'vector';
```

### Habilitar en migraciones Flyway

Editar `V1__esquema_usuarios_auth.sql` y descomentar:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Agregar columnas de embedding donde sea necesario:

```sql
ALTER TABLE personas ADD COLUMN IF NOT EXISTS vector_embedding vector(384);
CREATE INDEX IF NOT EXISTS idx_personas_embedding ON personas
    USING ivfflat (vector_embedding vector_cosine_ops) WITH (lists = 100);
```

---

## 3. Verificación del Sistema Completo

```bash
# Backend
curl http://localhost:8095/actuator/health

# PostgreSQL con pgvector
PGPASSWORD=inteltrack123 psql -h localhost -U inteltrack -d inteltrack \
    -c "SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';"

# Ollama
curl http://localhost:11434/api/tags

# Frontend
curl http://localhost:5173  # o el puerto donde esté corriendo
```

---

## 4. Solución de Problemas

### Ollama no inicia
```bash
# Ver logs
journalctl -u ollama -f

# Verificar puerto
netstat -tlnp | grep 11434
```

### pgvector no se encuentra
```bash
# Verificar que pg_config está disponible
pg_config --version

# Verificar paths de PostgreSQL
pg_config --sharedir
```

### Error de conexión desde el backend
1. Verificar que el servicio está ejecutándose
2. Verificar que los puertos están abiertos
3. Revisar logs: `tail -f logs/inteltrack.log`

---

## 5. Recursos Adicionales

- [Documentación Ollama](https://ollama.ai/docs)
- [Documentación pgvector](https://github.com/pgvector/pgvector)
- [Spring AI con Ollama](https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html)
