# Configuración de Reconocimiento Facial - IntelTrack

## Resumen
Sistema de reconocimiento facial integrado en la plataforma OSINT IntelTrack, utilizando TensorFlow.js y face-api.js para procesamiento en el navegador (client-side).

---

## Stack Tecnológico

### Dependencias NPM
```json
{
  "@vladmandic/face-api": "^1.7.15",
  "@tensorflow/tfjs": "^4.22.0",
  "@tensorflow/tfjs-backend-cpu": "^4.22.0"
}
```

### Instalación
```bash
cd inteltrack-ui
npm install @vladmandic/face-api @tensorflow/tfjs @tensorflow/tfjs-backend-cpu --save
```

---

## Arquitectura

### Flujo de Procesamiento
```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│  Captura/Upload │───▶│  TensorFlow.js   │───▶│  face-api.js    │
│     Imagen      │    │  Backend: CPU    │    │  Detección      │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                                       │
                                                       ▼
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Resultados    │◀───│   Comparación    │◀───│  Extracción de  │
│   Coincidencias │    │   Euclidiana     │    │  Descriptores   │
└─────────────────┘    └──────────────────┘    └─────────────────┘
```

### Componentes
1. **FacialRecognition.tsx** - Componente React principal
2. **ChatIAPage.tsx** - Integración con comando @rostro
3. **Modelos face-api.js** - Archivos .bin en /public/models/

---

## Modelos de IA

### Ubicación
```
inteltrack-ui/public/models/
├── ssd_mobilenetv1_model.bin                    # 5.6 MB - Detección de rostros
├── ssd_mobilenetv1_model-weights_manifest.json
├── face_landmark_68_model.bin                   # 350 KB - Puntos faciales (68 landmarks)
├── face_landmark_68_model-weights_manifest.json
├── face_recognition_model.bin                   # 6.4 MB - Descriptores faciales (128-d)
├── face_recognition_model-weights_manifest.json
├── age_gender_model.bin                         # (opcional)
├── face_expression_model.bin                    # (opcional)
└── tiny_face_detector_model.bin                 # (opcional - alternativa ligera)
```

### Fuente de Modelos
Los modelos provienen del paquete `@vladmandic/face-api`:
```bash
# Se copian automáticamente desde node_modules
cp node_modules/@vladmandic/face-api/model/* public/models/
```

### Modelos Utilizados
| Modelo | Función | Tamaño | Precisión |
|--------|---------|--------|-----------|
| ssd_mobilenetv1 | Detección de rostros | 5.6 MB | Alta |
| face_landmark_68 | 68 puntos faciales | 350 KB | Alta |
| face_recognition | Descriptor 128-d | 6.4 MB | Alta |

---

## Configuración de TensorFlow.js

### Backend CPU (para VMs sin GPU)
```typescript
import * as tf from '@tensorflow/tfjs'
import '@tensorflow/tfjs-backend-cpu'

// Forzar backend CPU
await tf.setBackend('cpu')
await tf.ready()
console.log('TensorFlow.js backend:', tf.getBackend()) // "cpu"
```

### Por qué CPU y no WebGL
- **Problema**: VMs virtuales (QEMU/KVM) no tienen GPU real
- **Error WebGL**: "WebGL is not supported on this device"
- **Solución**: Usar backend CPU como fallback
- **Rendimiento**: Más lento pero funcional (~2-5 seg por comparación)

---

## Implementación del Componente

### FacialRecognition.tsx
```typescript
// Imports
import * as tf from '@tensorflow/tfjs'
import '@tensorflow/tfjs-backend-cpu'
import * as faceapi from '@vladmandic/face-api'

// Configuración
const MODEL_URL = '/models'

// Cargar modelos
useEffect(() => {
  const loadModels = async () => {
    // 1. Configurar TensorFlow backend
    await tf.setBackend('cpu')
    await tf.ready()

    // 2. Cargar modelos de face-api
    await Promise.all([
      faceapi.nets.ssdMobilenetv1.loadFromUri(MODEL_URL),
      faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_URL),
      faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_URL),
    ])
  }
  loadModels()
}, [])
```

### Detección de Rostros
```typescript
// Detectar rostro en imagen
const detectFace = async (imageElement: HTMLImageElement) => {
  const detection = await faceapi
    .detectSingleFace(imageElement, new faceapi.SsdMobilenetv1Options())
    .withFaceLandmarks()
    .withFaceDescriptor()

  return detection // { descriptor: Float32Array(128), landmarks, ... }
}
```

### Comparación de Rostros
```typescript
// Comparar dos descriptores faciales
const distance = faceapi.euclideanDistance(
  capturedFace.descriptor,  // Float32Array(128)
  databaseFace.descriptor   // Float32Array(128)
)

// Convertir distancia a similitud (%)
const similitud = Math.round((1 - distance) * 100)

// Umbral de coincidencia: >50% se considera match
if (similitud > 50) {
  matches.push({ personaId, nombre, similitud })
}
```

---

## Integración con Chat IA

### Comando @rostro
```typescript
// Detectar comando
function detectarComandoRostro(texto: string): boolean {
  return /^@rostro$/i.test(texto.trim()) || /^@facial$/i.test(texto.trim())
}

// Uso en chat
if (detectarComandoRostro(mensaje)) {
  setMostrarFacial(true) // Abre modal de reconocimiento
}
```

### Flujo de Usuario
1. Usuario escribe `@rostro` en el chat
2. Se abre modal de reconocimiento facial
3. Usuario captura/sube imagen
4. Sistema compara con base de datos
5. Resultados se muestran en el chat
6. Si hay coincidencia >70%, IA analiza la persona

---

## API de Personas

### Endpoint
```
GET /api/v1/personas?size=100
```

### Respuesta Esperada
```json
{
  "content": [
    {
      "id": 1,
      "nombres": "Juan Carlos",
      "apellidos": "Pérez López",
      "fotoUrl": "https://ejemplo.com/fotos/persona1.jpg"
    }
  ]
}
```

### Mapeo en Frontend
```typescript
personas.map((p) => ({
  id: p.id,
  nombre: `${p.nombres} ${p.apellidos}`,
  fotoUrl: p.fotoUrl || ''
}))
```

---

## Problemas Conocidos y Soluciones

### 1. Error: WebGL not supported
```
Error: WebGL is not supported on this device
```
**Solución**: Usar backend CPU
```typescript
await tf.setBackend('cpu')
```

### 2. Error: Tensor shape mismatch
```
Error: Based on the provided shape, [1,1,512,9], the tensor should have 4608 values but has 801
```
**Causa**: Modelos corruptos o incompletos
**Solución**: Reinstalar modelos desde @vladmandic/face-api
```bash
rm -rf public/models/*
cp node_modules/@vladmandic/face-api/model/* public/models/
```

### 3. Error: WASM MIME type
```
Failed to execute 'compile' on 'WebAssembly': Incorrect response MIME type
```
**Causa**: Servidor no sirve .wasm correctamente
**Solución**: Usar backend CPU en lugar de WASM

### 4. Error: Cannot fetch image
```
Error processing face for PersonaX: Failed to fetch image
```
**Causa**: URL de foto inválida o CORS
**Solución**: Verificar que fotoUrl sea accesible y tenga CORS habilitado

---

## Rendimiento

### Tiempos Aproximados (Backend CPU)
| Operación | Tiempo |
|-----------|--------|
| Carga de modelos | 3-5 seg |
| Detección de rostro | 1-2 seg |
| Extracción de descriptor | 1-2 seg |
| Comparación (por persona) | 0.1 seg |

### Optimizaciones Recomendadas
1. Pre-calcular descriptores de personas en BD
2. Limitar comparaciones a personas con foto
3. Usar Web Workers para no bloquear UI
4. Implementar caché de descriptores

---

## Estructura de Archivos

```
inteltrack-ui/
├── public/
│   └── models/                           # Modelos de face-api.js
│       ├── ssd_mobilenetv1_model.bin
│       ├── ssd_mobilenetv1_model-weights_manifest.json
│       ├── face_landmark_68_model.bin
│       ├── face_landmark_68_model-weights_manifest.json
│       ├── face_recognition_model.bin
│       └── face_recognition_model-weights_manifest.json
├── src/
│   ├── components/
│   │   └── FacialRecognition.tsx         # Componente principal
│   └── pages/
│       └── ia/
│           └── ChatIAPage.tsx            # Integración con @rostro
└── package.json                          # Dependencias
```

---

## Versiones Probadas

| Paquete | Versión | Estado |
|---------|---------|--------|
| @vladmandic/face-api | 1.7.15 | ✅ Funciona |
| @tensorflow/tfjs | 4.22.0 | ✅ Funciona |
| @tensorflow/tfjs-backend-cpu | 4.22.0 | ✅ Funciona |
| face-api.js (original) | 0.22.2 | ❌ Problemas con modelos |

---

## Comandos Útiles

```bash
# Instalar dependencias
npm install @vladmandic/face-api @tensorflow/tfjs @tensorflow/tfjs-backend-cpu

# Copiar modelos
cp node_modules/@vladmandic/face-api/model/* public/models/

# Verificar modelos
ls -la public/models/

# Verificar backend en consola del navegador
# (después de cargar la página)
tf.getBackend()  // Debería retornar "cpu"
```

---

## Referencias

- [@vladmandic/face-api](https://github.com/vladmandic/face-api) - Fork mejorado de face-api.js
- [TensorFlow.js](https://www.tensorflow.org/js) - ML en JavaScript
- [face-api.js original](https://github.com/justadudewhohacks/face-api.js) - Librería base

---

**Última actualización**: 2026-04-29
**Autor**: IntelTrack Development Team
