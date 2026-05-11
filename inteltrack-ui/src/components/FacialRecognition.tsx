import { useState, useRef, useEffect, useCallback } from 'react'
import * as tf from '@tensorflow/tfjs'
import '@tensorflow/tfjs-backend-cpu'
import * as faceapi from '@vladmandic/face-api'
import {
  HiCamera,
  HiUpload,
  HiRefresh,
  HiSearch,
  HiCheckCircle,
  HiXCircle,
  HiPhotograph,
  HiUserCircle,
} from 'react-icons/hi'
import Button from './ui/Button'
import { Spinner } from './ui/Spinner'

interface FaceMatch {
  personaId: number
  nombre: string
  similitud: number
  fotoUrl?: string
}

interface FacialRecognitionProps {
  onMatch?: (match: FaceMatch) => void
  personasParaComparar?: Array<{
    id: number
    nombre: string
    fotoUrl: string
  }>
  modo?: 'captura' | 'comparacion' | 'busqueda'
}

const MODEL_URL = '/models' // Los modelos deben estar en public/models

export default function FacialRecognition({
  onMatch,
  personasParaComparar = [],
  modo = 'busqueda',
}: FacialRecognitionProps) {
  const [modelsLoaded, setModelsLoaded] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [capturedImage, setCapturedImage] = useState<string | null>(null)
  const [comparing, setComparing] = useState(false)
  const [results, setResults] = useState<FaceMatch[]>([])
  const [cameraActive, setCameraActive] = useState(false)
  const [faceDetected, setFaceDetected] = useState(false)

  const videoRef = useRef<HTMLVideoElement>(null)
  const canvasRef = useRef<HTMLCanvasElement>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)
  const streamRef = useRef<MediaStream | null>(null)

  // Cargar modelos de face-api.js
  useEffect(() => {
    const loadModels = async () => {
      try {
        setLoading(true)
        setError(null)

        // Forzar backend CPU (sin GPU en esta VM)
        await tf.setBackend('cpu')
        await tf.ready()
        console.log('TensorFlow.js backend:', tf.getBackend())

        await Promise.all([
          faceapi.nets.ssdMobilenetv1.loadFromUri(MODEL_URL),
          faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_URL),
          faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_URL),
        ])

        setModelsLoaded(true)
      } catch (err) {
        console.error('Error loading face-api models:', err)
        setError('No se pudieron cargar los modelos de reconocimiento facial. Asegúrate de que los modelos estén en /public/models/')
      } finally {
        setLoading(false)
      }
    }

    loadModels()

    return () => {
      stopCamera()
    }
  }, [])

  // Iniciar cámara
  const startCamera = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'user', width: 640, height: 480 },
      })
      if (videoRef.current) {
        videoRef.current.srcObject = stream
        streamRef.current = stream
        setCameraActive(true)
      }
    } catch (err) {
      console.error('Error accessing camera:', err)
      setError('No se pudo acceder a la cámara. Verifica los permisos del navegador.')
    }
  }

  // Detener cámara
  const stopCamera = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((track) => track.stop())
      streamRef.current = null
    }
    setCameraActive(false)
  }

  // Detectar rostro en video
  const detectFaceInVideo = useCallback(async () => {
    if (!videoRef.current || !canvasRef.current || !modelsLoaded) return

    const video = videoRef.current
    const canvas = canvasRef.current

    const detections = await faceapi
      .detectAllFaces(video, new faceapi.SsdMobilenetv1Options())
      .withFaceLandmarks()

    setFaceDetected(detections.length > 0)

    // Dibujar detecciones
    const displaySize = { width: video.videoWidth, height: video.videoHeight }
    faceapi.matchDimensions(canvas, displaySize)

    const resizedDetections = faceapi.resizeResults(detections, displaySize)
    const ctx = canvas.getContext('2d')
    if (ctx) {
      ctx.clearRect(0, 0, canvas.width, canvas.height)
      faceapi.draw.drawDetections(canvas, resizedDetections)
      faceapi.draw.drawFaceLandmarks(canvas, resizedDetections)
    }
  }, [modelsLoaded])

  // Loop de detección cuando la cámara está activa
  useEffect(() => {
    if (!cameraActive || !modelsLoaded) return

    const interval = setInterval(detectFaceInVideo, 100)
    return () => clearInterval(interval)
  }, [cameraActive, modelsLoaded, detectFaceInVideo])

  // Capturar imagen de la cámara
  const captureFromCamera = async () => {
    if (!videoRef.current || !faceDetected) return

    const canvas = document.createElement('canvas')
    canvas.width = videoRef.current.videoWidth
    canvas.height = videoRef.current.videoHeight
    const ctx = canvas.getContext('2d')
    if (ctx) {
      ctx.drawImage(videoRef.current, 0, 0)
      const dataUrl = canvas.toDataURL('image/jpeg', 0.8)
      setCapturedImage(dataUrl)
      stopCamera()
    }
  }

  // Subir imagen desde archivo
  const handleFileUpload = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    if (!file) return

    const reader = new FileReader()
    reader.onload = (e) => {
      setCapturedImage(e.target?.result as string)
    }
    reader.readAsDataURL(file)
  }

  // Comparar con base de datos
  const compareWithDatabase = async () => {
    if (!capturedImage || !modelsLoaded || personasParaComparar.length === 0) return

    setComparing(true)
    setResults([])

    try {
      // Cargar imagen capturada
      const img = await faceapi.fetchImage(capturedImage)
      const capturedFace = await faceapi
        .detectSingleFace(img, new faceapi.SsdMobilenetv1Options())
        .withFaceLandmarks()
        .withFaceDescriptor()

      if (!capturedFace) {
        setError('No se detectó un rostro en la imagen capturada')
        setComparing(false)
        return
      }

      const matches: FaceMatch[] = []

      // Comparar con cada persona en la base de datos
      for (const persona of personasParaComparar) {
        if (!persona.fotoUrl) continue

        try {
          const dbImg = await faceapi.fetchImage(persona.fotoUrl)
          const dbFace = await faceapi
            .detectSingleFace(dbImg, new faceapi.SsdMobilenetv1Options())
            .withFaceLandmarks()
            .withFaceDescriptor()

          if (dbFace) {
            const distance = faceapi.euclideanDistance(
              capturedFace.descriptor,
              dbFace.descriptor
            )
            const similitud = Math.round((1 - distance) * 100)

            if (similitud > 50) {
              matches.push({
                personaId: persona.id,
                nombre: persona.nombre,
                similitud,
                fotoUrl: persona.fotoUrl,
              })
            }
          }
        } catch (err) {
          console.warn(`Error processing face for ${persona.nombre}:`, err)
        }
      }

      // Ordenar por similitud
      matches.sort((a, b) => b.similitud - a.similitud)
      setResults(matches)

      // Notificar mejor coincidencia
      if (matches.length > 0 && onMatch) {
        onMatch(matches[0])
      }
    } catch (err) {
      console.error('Error comparing faces:', err)
      setError('Error al comparar rostros')
    } finally {
      setComparing(false)
    }
  }

  // Reset
  const reset = () => {
    setCapturedImage(null)
    setResults([])
    setError(null)
    setFaceDetected(false)
  }

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center py-12">
        <Spinner size="lg" />
        <p className="mt-4 text-intel-text-secondary">Cargando modelos de reconocimiento facial...</p>
      </div>
    )
  }

  if (error && !modelsLoaded) {
    return (
      <div className="text-center py-12">
        <HiXCircle className="w-16 h-16 mx-auto text-red-400 mb-4" />
        <p className="text-red-400">{error}</p>
        <p className="text-sm text-intel-text-secondary mt-2">
          Descarga los modelos de{' '}
          <a
            href="https://github.com/justadudewhohacks/face-api.js/tree/master/weights"
            target="_blank"
            rel="noopener noreferrer"
            className="text-intel-accent hover:underline"
          >
            face-api.js
          </a>{' '}
          y colócalos en /public/models/
        </p>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Área de captura/preview */}
      <div className="relative bg-intel-card rounded-lg overflow-hidden">
        {!capturedImage && !cameraActive ? (
          <div className="flex flex-col items-center justify-center py-16 px-4">
            <HiUserCircle className="w-24 h-24 text-intel-text-secondary opacity-30 mb-4" />
            <h3 className="text-lg font-semibold mb-2">Identificar Persona</h3>
            <p className="text-intel-text-secondary mb-6 text-center max-w-md">
              Sube una foto o usa la cámara para buscar coincidencias en la base de datos de personas registradas.
            </p>
            <div className="flex gap-3">
              <Button onClick={startCamera} className="bg-cyan-600 hover:bg-cyan-700">
                <HiCamera className="w-4 h-4 mr-2" />
                📸 Usar Cámara
              </Button>
              <Button variant="secondary" onClick={() => fileInputRef.current?.click()}>
                <HiUpload className="w-4 h-4 mr-2" />
                📁 Subir Foto
              </Button>
              <input
                ref={fileInputRef}
                type="file"
                accept="image/*"
                className="hidden"
                onChange={handleFileUpload}
              />
            </div>
            <p className="text-xs text-intel-text-secondary mt-4 opacity-70">
              Formatos soportados: JPG, PNG, GIF • Se procesa 1 imagen a la vez
            </p>
          </div>
        ) : cameraActive ? (
          <div className="relative aspect-video max-w-lg mx-auto">
            <video
              ref={videoRef}
              autoPlay
              muted
              playsInline
              className="w-full h-full object-cover"
            />
            <canvas
              ref={canvasRef}
              className="absolute inset-0 w-full h-full"
            />
            <div className="absolute bottom-4 left-1/2 transform -translate-x-1/2 flex gap-3">
              <Button
                onClick={captureFromCamera}
                disabled={!faceDetected}
                className={faceDetected ? 'bg-green-600 hover:bg-green-700' : ''}
              >
                <HiCamera className="w-4 h-4 mr-2" />
                {faceDetected ? 'Capturar' : 'Buscando rostro...'}
              </Button>
              <Button variant="secondary" onClick={stopCamera}>
                Cancelar
              </Button>
            </div>
            {faceDetected && (
              <div className="absolute top-4 right-4 flex items-center gap-2 bg-green-500/20 text-green-400 px-3 py-1 rounded-full text-sm">
                <HiCheckCircle className="w-4 h-4" />
                Rostro detectado
              </div>
            )}
          </div>
        ) : (
          <div className="relative aspect-video max-w-lg mx-auto">
            <img
              src={capturedImage}
              alt="Captured"
              className="w-full h-full object-contain"
            />
            <div className="absolute bottom-4 left-1/2 transform -translate-x-1/2 flex gap-3">
              <Button onClick={reset}>
                <HiRefresh className="w-4 h-4 mr-2" />
                Nueva Imagen
              </Button>
              {personasParaComparar.length > 0 && (
                <Button
                  onClick={compareWithDatabase}
                  disabled={comparing}
                  className="bg-purple-600 hover:bg-purple-700"
                >
                  {comparing ? (
                    <>
                      <Spinner size="sm" className="mr-2" />
                      Comparando...
                    </>
                  ) : (
                    <>
                      <HiSearch className="w-4 h-4 mr-2" />
                      Buscar Coincidencias
                    </>
                  )}
                </Button>
              )}
            </div>
          </div>
        )}
      </div>

      {/* Error */}
      {error && modelsLoaded && (
        <div className="bg-red-500/10 border border-red-500/30 rounded-lg p-4 text-red-400">
          {error}
        </div>
      )}

      {/* Resultados */}
      {results.length > 0 && (
        <div className="space-y-4">
          <h3 className="font-semibold flex items-center gap-2">
            <HiCheckCircle className="w-5 h-5 text-green-400" />
            Coincidencias encontradas ({results.length})
          </h3>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {results.map((match) => (
              <div
                key={match.personaId}
                className="bg-intel-card border border-intel-border rounded-lg p-4 flex items-center gap-4 hover:border-intel-accent transition-colors cursor-pointer"
                onClick={() => onMatch?.(match)}
              >
                {match.fotoUrl ? (
                  <img
                    src={match.fotoUrl}
                    alt={match.nombre}
                    className="w-16 h-16 rounded-full object-cover"
                  />
                ) : (
                  <div className="w-16 h-16 rounded-full bg-intel-panel flex items-center justify-center">
                    <HiUserCircle className="w-10 h-10 text-intel-text-secondary" />
                  </div>
                )}
                <div className="flex-1">
                  <p className="font-medium">{match.nombre}</p>
                  <div className="flex items-center gap-2 mt-1">
                    <div className="flex-1 bg-intel-panel rounded-full h-2">
                      <div
                        className={`h-2 rounded-full ${
                          match.similitud >= 80
                            ? 'bg-green-500'
                            : match.similitud >= 60
                            ? 'bg-yellow-500'
                            : 'bg-orange-500'
                        }`}
                        style={{ width: `${match.similitud}%` }}
                      />
                    </div>
                    <span className={`text-sm font-bold ${
                      match.similitud >= 80
                        ? 'text-green-400'
                        : match.similitud >= 60
                        ? 'text-yellow-400'
                        : 'text-orange-400'
                    }`}>
                      {match.similitud}%
                    </span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Sin resultados después de búsqueda */}
      {results.length === 0 && capturedImage && !comparing && personasParaComparar.length > 0 && (
        <div className="text-center py-8 text-intel-text-secondary">
          <HiPhotograph className="w-12 h-12 mx-auto mb-2 opacity-50" />
          <p>No se encontraron coincidencias en la base de datos</p>
        </div>
      )}
    </div>
  )
}
