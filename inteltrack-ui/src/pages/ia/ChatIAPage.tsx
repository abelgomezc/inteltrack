import { useState, useRef, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useMutation, useQuery } from '@tanstack/react-query'
import {
  HiPaperAirplane,
  HiDocumentText,
  HiUserGroup,
  HiShieldExclamation,
  HiRefresh,
  HiChip,
  HiBeaker,
  HiCamera,
  HiX,
} from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Spinner from '@/components/ui/Spinner'
import FacialRecognition from '@/components/FacialRecognition'

interface FaceMatch {
  personaId: number
  nombre: string
  similitud: number
  fotoUrl?: string
}

interface Message {
  id: string
  role: 'user' | 'assistant'
  content: string
  timestamp: Date
  tipo?: string
  resultadosAdn?: ResultadoAdn[]
  secuenciaAdn?: string
  resultadosFacial?: FaceMatch[]
}

interface ResultadoAdn {
  idMuestra: number
  codigoMuestra: string
  idPersona?: number
  nombrePersona?: string
  lociCoincidentes: number
  totalLoci: number
  porcentajeCoincidencia: number
  nivelCoincidencia: string
}

interface ComparacionAdnRequest {
  d3s1358?: string
  vwa?: string
  fga?: string
  d8s1179?: string
  d21s11?: string
  d18s51?: string
  d5s818?: string
  d13s317?: string
  d7s820?: string
  amelogenina?: string
}

interface AnalisisResponse {
  tipoAnalisis: string
  contenido: string
  fechaAnalisis: string
  tiempoProcesamiento: number
  modeloUtilizado: string
}

const sugerencias = [
  { icon: HiUserGroup, texto: '¿Quiénes son las personas más buscadas?', tipo: 'consulta' },
  { icon: HiShieldExclamation, texto: 'Analiza patrones de actividad criminal reciente', tipo: 'analisis' },
  { icon: HiBeaker, texto: '@adn D3S1358:14,16;vWA:18,20;FGA:22,25', tipo: 'adn', esEspecial: true },
  { icon: HiCamera, texto: '@rostro', tipo: 'facial', esEspecial: true },
]

// Función para detectar comando @adn y extraer la secuencia
function detectarComandoAdn(texto: string): { esComandoAdn: boolean; secuencia: string } {
  const comandoMatch = texto.match(/^@adn\s+(.+)$/i)
  if (comandoMatch) {
    return { esComandoAdn: true, secuencia: comandoMatch[1].trim() }
  }
  return { esComandoAdn: false, secuencia: '' }
}

// Función para detectar comando @rostro
function detectarComandoRostro(texto: string): boolean {
  return /^@rostro$/i.test(texto.trim()) || /^@facial$/i.test(texto.trim())
}

// Función para detectar si el mensaje contiene una secuencia de ADN STR
function detectarSecuenciaAdn(texto: string): { esAdn: boolean; loci: Record<string, string> } {
  const lociPatterns: Record<string, RegExp> = {
    d3s1358: /D3S1358[:\s]*([0-9,]+)/i,
    vwa: /vWA[:\s]*([0-9,]+)/i,
    fga: /FGA[:\s]*([0-9,]+)/i,
    d8s1179: /D8S1179[:\s]*([0-9,]+)/i,
    d21s11: /D21S11[:\s]*([0-9,]+)/i,
    d18s51: /D18S51[:\s]*([0-9,]+)/i,
    d5s818: /D5S818[:\s]*([0-9,]+)/i,
    d13s317: /D13S317[:\s]*([0-9,]+)/i,
    d7s820: /D7S820[:\s]*([0-9,]+)/i,
    amelogenina: /AMEL(?:OGENINA)?[:\s]*([XY,]+)/i,
  }

  const loci: Record<string, string> = {}
  let count = 0

  for (const [key, pattern] of Object.entries(lociPatterns)) {
    const match = texto.match(pattern)
    if (match) {
      loci[key] = match[1]
      count++
    }
  }

  return { esAdn: count >= 2, loci }
}

export default function ChatIAPage() {
  const navigate = useNavigate()
  const [mensaje, setMensaje] = useState('')
  const [mensajes, setMensajes] = useState<Message[]>([])
  const [iaConectada, setIaConectada] = useState<boolean | null>(null)
  const [mostrarFacial, setMostrarFacial] = useState(false)
  const messagesEndRef = useRef<HTMLDivElement>(null)
  const inputRef = useRef<HTMLTextAreaElement>(null)

  // Cargar personas para comparación facial
  const { data: personas = [] } = useQuery({
    queryKey: ['personas-fotos'],
    queryFn: async () => {
      const res = await api.get('/personas?size=100')
      return res.data.content || res.data || []
    },
    enabled: mostrarFacial,
  })

  // Verificar conexión con IA al cargar
  useEffect(() => {
    verificarConexion()
  }, [])

  const verificarConexion = async () => {
    try {
      const res = await api.get('/ia/verificar-conexion')
      setIaConectada(res.data.conectado)
    } catch {
      setIaConectada(false)
    }
  }

  // Scroll al final cuando hay nuevos mensajes
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [mensajes])

  const [comparandoAdn, setComparandoAdn] = useState(false)

  const chatMutation = useMutation({
    mutationFn: async (pregunta: string) => {
      const res = await api.post<AnalisisResponse>('/ia/asistente/preguntar', pregunta, {
        headers: { 'Content-Type': 'text/plain' },
      })
      return res.data
    },
    onSuccess: (data) => {
      const respuesta: Message = {
        id: Date.now().toString(),
        role: 'assistant',
        content: data.contenido,
        timestamp: new Date(),
        tipo: data.tipoAnalisis,
      }
      setMensajes((prev) => [...prev, respuesta])
    },
    onError: () => {
      const error: Message = {
        id: Date.now().toString(),
        role: 'assistant',
        content: 'Error al procesar la solicitud. Verifica que Ollama esté corriendo con el modelo llama3.',
        timestamp: new Date(),
      }
      setMensajes((prev) => [...prev, error])
    },
  })

  // Mutación para comparar ADN
  const adnMutation = useMutation({
    mutationFn: async (request: ComparacionAdnRequest) => {
      const res = await api.post<ResultadoAdn[]>('/biometria/adn/comparar', request)
      return res.data
    },
  })

  // Función para convertir loci detectados a formato STR
  const lociToStrFormat = (loci: Record<string, string>): string => {
    const mapping: Record<string, string> = {
      d3s1358: 'D3S1358',
      vwa: 'vWA',
      fga: 'FGA',
      d8s1179: 'D8S1179',
      d21s11: 'D21S11',
      d18s51: 'D18S51',
      d5s818: 'D5S818',
      d13s317: 'D13S317',
      d7s820: 'D7S820',
      amelogenina: 'AMEL',
    }

    return Object.entries(loci)
      .map(([key, value]) => `${mapping[key] || key}:${value}`)
      .join(';')
  }

  // Función para procesar búsqueda de ADN
  const procesarBusquedaAdn = async (loci: Record<string, string>) => {
    setComparandoAdn(true)
    const secuenciaStr = lociToStrFormat(loci)

    // Convertir loci al formato del request
    const request: ComparacionAdnRequest = {
      d3s1358: loci.d3s1358,
      vwa: loci.vwa,
      fga: loci.fga,
      d8s1179: loci.d8s1179,
      d21s11: loci.d21s11,
      d18s51: loci.d18s51,
      d5s818: loci.d5s818,
      d13s317: loci.d13s317,
      d7s820: loci.d7s820,
      amelogenina: loci.amelogenina,
    }

    try {
      const todosResultados = await adnMutation.mutateAsync(request)

      // Filtrar: solo personas identificadas con >40% coincidencia
      const resultados = todosResultados.filter(
        r => r.idPersona && r.porcentajeCoincidencia >= 40
      )

      // Crear mensaje de respuesta con resultados
      let contenido = ''
      if (resultados.length === 0) {
        contenido = `🧬 **Búsqueda de ADN**\n\n\`${secuenciaStr}\`\n\n❌ No se encontraron coincidencias significativas con personas identificadas.`
        if (todosResultados.length > 0) {
          contenido += `\n\n_Se encontraron ${todosResultados.length} muestras sin identificar o con baja coincidencia._`
        }
      } else {
        contenido = `🧬 **Búsqueda de ADN**\n\n\`${secuenciaStr}\`\n\n✅ **${resultados.length} persona(s) coincidente(s):**`
      }

      const respuesta: Message = {
        id: Date.now().toString(),
        role: 'assistant',
        content: contenido,
        timestamp: new Date(),
        tipo: 'ADN',
        resultadosAdn: resultados,
        secuenciaAdn: secuenciaStr,
      }
      setMensajes((prev) => [...prev, respuesta])

      // Si hay coincidencias altas con personas, pedir análisis a la IA
      const coincidenciasAltas = resultados.filter(r => r.porcentajeCoincidencia >= 75)
      if (coincidenciasAltas.length > 0) {
        const personasNombres = coincidenciasAltas.map(r => r.nombrePersona).join(', ')
        chatMutation.mutate(`Se encontró coincidencia de ADN con: ${personasNombres}. Resume brevemente quiénes son y su relevancia investigativa.`)
      }
    } catch (error) {
      const errorMsg: Message = {
        id: Date.now().toString(),
        role: 'assistant',
        content: '❌ Error al buscar coincidencias de ADN. Verifica que el servicio de biometría esté disponible.',
        timestamp: new Date(),
        tipo: 'Error',
      }
      setMensajes((prev) => [...prev, errorMsg])
    } finally {
      setComparandoAdn(false)
    }
  }

  const enviarMensaje = () => {
    if (!mensaje.trim() || chatMutation.isPending || comparandoAdn) return

    const textoMensaje = mensaje.trim()
    const nuevoMensaje: Message = {
      id: Date.now().toString(),
      role: 'user',
      content: textoMensaje,
      timestamp: new Date(),
    }

    setMensajes((prev) => [...prev, nuevoMensaje])
    setMensaje('')
    inputRef.current?.focus()

    // Detectar comando @rostro
    if (detectarComandoRostro(textoMensaje)) {
      const facialMsg: Message = {
        id: Date.now().toString(),
        role: 'assistant',
        content: '📷 **Reconocimiento Facial**\n\n🔍 Abriendo módulo de identificación...\n\n**Opciones disponibles:**\n• 📸 Usar cámara web para capturar\n• 📁 Subir una imagen desde tu dispositivo\n\n_La imagen se comparará con todas las personas registradas en la base de datos._',
        timestamp: new Date(),
        tipo: 'Facial',
      }
      setMensajes((prev) => [...prev, facialMsg])
      setMostrarFacial(true)
      return
    }

    // Detectar comando @adn
    const { esComandoAdn, secuencia } = detectarComandoAdn(textoMensaje)

    if (esComandoAdn) {
      // Usar la secuencia del comando @adn
      const { esAdn, loci } = detectarSecuenciaAdn(secuencia)
      if (esAdn) {
        procesarBusquedaAdn(loci)
      } else {
        // Si la secuencia no es válida, mostrar ayuda
        const ayudaMsg: Message = {
          id: Date.now().toString(),
          role: 'assistant',
          content: `⚠️ **Formato de secuencia ADN inválido**\n\nUsa el formato STR estándar:\n\`@adn D3S1358:14,16;vWA:18,20;FGA:22,25;AMEL:X,Y\`\n\n**Marcadores soportados:**\n- D3S1358, vWA, FGA, D8S1179, D21S11\n- D18S51, D5S818, D13S317, D7S820\n- AMEL (Amelogenina: X,X o X,Y)\n\nMínimo 2 marcadores requeridos.`,
          timestamp: new Date(),
          tipo: 'Ayuda',
        }
        setMensajes((prev) => [...prev, ayudaMsg])
      }
      return
    }

    // Detectar secuencia ADN automática (sin comando)
    const { esAdn, loci } = detectarSecuenciaAdn(textoMensaje)

    if (esAdn) {
      procesarBusquedaAdn(loci)
    } else {
      // Procesar como pregunta normal a la IA
      chatMutation.mutate(textoMensaje)
    }
  }

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      enviarMensaje()
    }
  }

  const usarSugerencia = (texto: string) => {
    setMensaje(texto)
    inputRef.current?.focus()
  }

  const limpiarChat = () => {
    setMensajes([])
  }

  // Manejar resultado de reconocimiento facial
  const handleFacialMatch = (match: FaceMatch) => {
    const resultadoMsg: Message = {
      id: Date.now().toString(),
      role: 'assistant',
      content: `📷 **Coincidencia Facial Encontrada**\n\n✅ **${match.nombre}** - ${match.similitud}% de similitud`,
      timestamp: new Date(),
      tipo: 'Facial',
      resultadosFacial: [match],
    }
    setMensajes((prev) => [...prev, resultadoMsg])
    setMostrarFacial(false)

    // Pedir análisis a la IA sobre la persona
    if (match.similitud >= 70) {
      chatMutation.mutate(`Se identificó por reconocimiento facial a: ${match.nombre}. Resume brevemente quién es y su relevancia investigativa.`)
    }
  }

  return (
    <div className="h-full flex flex-col">
      {/* Header */}
      <div className="flex items-center justify-between mb-4">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2">
            <HiChip className="w-7 h-7 text-intel-accent" />
            Asistente de Inteligencia IA
          </h1>
          <p className="text-intel-text-secondary">
            Chat con IA local para análisis de investigaciones
          </p>
        </div>
        <div className="flex items-center gap-3">
          <div className={`flex items-center gap-2 px-3 py-1.5 rounded-full text-sm ${
            iaConectada === null ? 'bg-gray-500/20 text-gray-400' :
            iaConectada ? 'bg-green-500/20 text-green-400' : 'bg-red-500/20 text-red-400'
          }`}>
            <span className={`w-2 h-2 rounded-full ${
              iaConectada === null ? 'bg-gray-400' :
              iaConectada ? 'bg-green-400 animate-pulse' : 'bg-red-400'
            }`} />
            {iaConectada === null ? 'Verificando...' : iaConectada ? 'Ollama conectado' : 'IA desconectada'}
          </div>
          <Button variant="ghost" size="sm" onClick={verificarConexion}>
            <HiRefresh className="w-4 h-4" />
          </Button>
          {mensajes.length > 0 && (
            <Button variant="ghost" size="sm" onClick={limpiarChat}>
              Limpiar
            </Button>
          )}
        </div>
      </div>

      <div className="flex-1 flex gap-4 min-h-0">
        {/* Chat principal */}
        <Card className="flex-1 flex flex-col">
          <CardContent className="flex-1 flex flex-col p-0">
            {/* Mensajes */}
            <div className="flex-1 overflow-y-auto p-4 space-y-4">
              {mensajes.length === 0 ? (
                <div className="h-full flex flex-col items-center justify-center text-center p-8">
                  <HiChip className="w-16 h-16 text-intel-accent/50 mb-4" />
                  <h3 className="text-lg font-semibold mb-2">Asistente de Investigación</h3>
                  <p className="text-intel-text-secondary mb-6 max-w-md">
                    Pregunta sobre casos, personas, patrones criminales o solicita análisis.
                    La IA te ayudará con tus investigaciones.
                  </p>
                  <div className="grid grid-cols-2 gap-3 w-full max-w-lg">
                    {sugerencias.map((sug, i) => (
                      <button
                        key={i}
                        onClick={() => usarSugerencia(sug.texto)}
                        className={`flex items-start gap-2 p-3 text-left text-sm border rounded-lg transition-colors ${
                          sug.tipo === 'adn'
                            ? 'bg-purple-500/10 hover:bg-purple-500/20 border-purple-500/30'
                            : sug.tipo === 'facial'
                            ? 'bg-cyan-500/10 hover:bg-cyan-500/20 border-cyan-500/30'
                            : 'bg-intel-panel hover:bg-intel-card border-intel-border'
                        }`}
                      >
                        <sug.icon className={`w-5 h-5 shrink-0 mt-0.5 ${
                          sug.tipo === 'adn' ? 'text-purple-400' :
                          sug.tipo === 'facial' ? 'text-cyan-400' : 'text-intel-accent'
                        }`} />
                        <span className={sug.esEspecial ? 'font-mono text-xs' : ''}>
                          {sug.tipo === 'adn' ? (
                            <>
                              <span className="text-purple-400 font-semibold">@adn</span>
                              <span className="text-purple-300 opacity-70"> D3S1358:14,16;vWA...</span>
                            </>
                          ) : sug.tipo === 'facial' ? (
                            <>
                              <span className="text-cyan-400 font-semibold">@rostro</span>
                              <span className="text-cyan-300 opacity-70"> Reconocimiento facial</span>
                            </>
                          ) : sug.texto}
                        </span>
                      </button>
                    ))}
                  </div>
                </div>
              ) : (
                mensajes.map((msg) => (
                  <div
                    key={msg.id}
                    className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}
                  >
                    <div
                      className={`max-w-[80%] rounded-lg p-3 ${
                        msg.role === 'user'
                          ? 'bg-intel-accent text-white'
                          : 'bg-intel-panel border border-intel-border'
                      }`}
                    >
                      <p className="whitespace-pre-wrap">{msg.content}</p>

                      {/* Mostrar resultados ADN como tarjetas clickeables */}
                      {msg.resultadosAdn && msg.resultadosAdn.length > 0 && (
                        <div className="mt-3 space-y-2">
                          {msg.resultadosAdn.map((resultado) => (
                            <button
                              key={resultado.idMuestra}
                              onClick={() => resultado.idPersona && navigate(`/personas/${resultado.idPersona}`)}
                              className={`w-full text-left p-2 rounded border transition-colors ${
                                resultado.idPersona
                                  ? 'border-purple-500/30 bg-purple-500/10 hover:bg-purple-500/20 cursor-pointer'
                                  : 'border-intel-border bg-intel-card cursor-default'
                              }`}
                            >
                              <div className="flex items-center justify-between">
                                <span className="font-medium text-sm">
                                  {resultado.nombrePersona || `Muestra ${resultado.codigoMuestra}`}
                                </span>
                                <span className={`text-sm font-bold ${
                                  resultado.porcentajeCoincidencia >= 95 ? 'text-red-400' :
                                  resultado.porcentajeCoincidencia >= 75 ? 'text-yellow-400' : 'text-green-400'
                                }`}>
                                  {resultado.porcentajeCoincidencia.toFixed(1)}%
                                </span>
                              </div>
                              <div className="flex items-center gap-2 mt-1 text-xs text-intel-text-secondary">
                                <span>{resultado.lociCoincidentes}/{resultado.totalLoci} loci</span>
                                <span>•</span>
                                <span>{resultado.nivelCoincidencia}</span>
                                {resultado.idPersona && (
                                  <>
                                    <span>•</span>
                                    <span className="text-purple-400">Ver perfil →</span>
                                  </>
                                )}
                              </div>
                            </button>
                          ))}
                        </div>
                      )}

                      {/* Mostrar resultados faciales como tarjetas clickeables */}
                      {msg.resultadosFacial && msg.resultadosFacial.length > 0 && (
                        <div className="mt-3 space-y-2">
                          {msg.resultadosFacial.map((resultado) => (
                            <button
                              key={resultado.personaId}
                              onClick={() => navigate(`/personas/${resultado.personaId}`)}
                              className="w-full text-left p-2 rounded border transition-colors border-cyan-500/30 bg-cyan-500/10 hover:bg-cyan-500/20 cursor-pointer"
                            >
                              <div className="flex items-center gap-3">
                                {resultado.fotoUrl ? (
                                  <img
                                    src={resultado.fotoUrl}
                                    alt={resultado.nombre}
                                    className="w-10 h-10 rounded-full object-cover"
                                  />
                                ) : (
                                  <div className="w-10 h-10 rounded-full bg-intel-panel flex items-center justify-center">
                                    <HiCamera className="w-5 h-5 text-intel-text-secondary" />
                                  </div>
                                )}
                                <div className="flex-1">
                                  <span className="font-medium text-sm">{resultado.nombre}</span>
                                  <div className="flex items-center gap-2 text-xs text-intel-text-secondary">
                                    <span className={`font-bold ${
                                      resultado.similitud >= 80 ? 'text-green-400' :
                                      resultado.similitud >= 60 ? 'text-yellow-400' : 'text-orange-400'
                                    }`}>
                                      {resultado.similitud}% similitud
                                    </span>
                                    <span>•</span>
                                    <span className="text-cyan-400">Ver perfil →</span>
                                  </div>
                                </div>
                              </div>
                            </button>
                          ))}
                        </div>
                      )}

                      <p className={`text-xs mt-1 ${
                        msg.role === 'user' ? 'text-white/70' : 'text-intel-text-secondary'
                      }`}>
                        {msg.timestamp.toLocaleTimeString('es-EC', { hour: '2-digit', minute: '2-digit' })}
                        {msg.tipo && ` • ${msg.tipo}`}
                      </p>
                    </div>
                  </div>
                ))
              )}

              {(chatMutation.isPending || comparandoAdn) && (
                <div className="flex justify-start">
                  <div className="bg-intel-panel border border-intel-border rounded-lg p-3 flex items-center gap-2">
                    <Spinner size="sm" />
                    <span className="text-intel-text-secondary">
                      {comparandoAdn ? '🧬 Comparando ADN...' : 'Analizando...'}
                    </span>
                  </div>
                </div>
              )}

              <div ref={messagesEndRef} />
            </div>

            {/* Input */}
            <div className="border-t border-intel-border p-4">
              <div className="flex gap-2">
                <textarea
                  ref={inputRef}
                  value={mensaje}
                  onChange={(e) => setMensaje(e.target.value)}
                  onKeyDown={handleKeyDown}
                  placeholder="Escribe tu pregunta... (@adn para ADN, @rostro para facial)"
                  className="flex-1 bg-intel-panel border border-intel-border rounded-lg px-4 py-3 resize-none focus:outline-none focus:border-intel-accent"
                  rows={2}
                  disabled={!iaConectada || chatMutation.isPending}
                />
                <Button
                  onClick={enviarMensaje}
                  disabled={!mensaje.trim() || !iaConectada || chatMutation.isPending}
                  className="self-end"
                >
                  <HiPaperAirplane className="w-5 h-5" />
                </Button>
              </div>
              {!iaConectada && iaConectada !== null && (
                <p className="text-xs text-red-400 mt-2">
                  IA desconectada. Ejecuta: <code className="bg-intel-panel px-1 rounded">ollama run llama3</code>
                </p>
              )}
            </div>
          </CardContent>
        </Card>

        {/* Sidebar - Herramientas rápidas */}
        <div className="w-72 space-y-4">
          <Card>
            <CardHeader>
              <h3 className="font-semibold text-sm">Herramientas Rápidas</h3>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button
                variant="secondary"
                size="sm"
                className="w-full justify-start"
                onClick={() => usarSugerencia('Genera un reporte de inteligencia del caso más reciente')}
              >
                <HiDocumentText className="w-4 h-4 mr-2" />
                Generar Reporte
              </Button>
              <Button
                variant="secondary"
                size="sm"
                className="w-full justify-start"
                onClick={() => usarSugerencia('Analiza los patrones de comportamiento de las personas de alto riesgo')}
              >
                <HiShieldExclamation className="w-4 h-4 mr-2" />
                Analizar Patrones
              </Button>
              <Button
                variant="secondary"
                size="sm"
                className="w-full justify-start"
                onClick={() => usarSugerencia('¿Cuáles son las conexiones más sospechosas en la red criminal?')}
              >
                <HiUserGroup className="w-4 h-4 mr-2" />
                Analizar Red
              </Button>
              <Button
                variant="secondary"
                size="sm"
                className="w-full justify-start text-purple-400 hover:text-purple-300"
                onClick={() => usarSugerencia('@adn D3S1358:14,16;vWA:18,20;FGA:22,25;AMEL:X,Y')}
              >
                <HiBeaker className="w-4 h-4 mr-2" />
                Buscar por ADN
              </Button>
              <Button
                variant="secondary"
                size="sm"
                className="w-full justify-start text-cyan-400 hover:text-cyan-300"
                onClick={() => usarSugerencia('@rostro')}
              >
                <HiCamera className="w-4 h-4 mr-2" />
                Reconocimiento Facial
              </Button>
            </CardContent>
          </Card>

          <Card className="border-cyan-500/30">
            <CardHeader className="pb-2">
              <h3 className="font-semibold text-sm flex items-center gap-2 text-cyan-400">
                <HiCamera className="w-4 h-4" />
                Comando @rostro
              </h3>
            </CardHeader>
            <CardContent className="text-sm space-y-2">
              <p className="text-intel-text-secondary">Busca personas por reconocimiento facial:</p>
              <code className="block bg-cyan-500/10 border border-cyan-500/30 p-2 rounded text-xs text-cyan-300">
                @rostro
              </code>
              <p className="text-xs text-intel-text-secondary">
                Abre el módulo para capturar o subir una imagen y buscar coincidencias en la base de datos.
              </p>
            </CardContent>
          </Card>

          <Card className="border-purple-500/30">
            <CardHeader className="pb-2">
              <h3 className="font-semibold text-sm flex items-center gap-2 text-purple-400">
                <HiBeaker className="w-4 h-4" />
                Comando @adn
              </h3>
            </CardHeader>
            <CardContent className="text-sm space-y-3">
              <p className="text-intel-text-secondary">Busca personas por perfil genético:</p>
              <code className="block bg-purple-500/10 border border-purple-500/30 p-2 rounded text-xs text-purple-300">
                @adn D3S1358:14,16;vWA:18,20;FGA:22,25;AMEL:X,Y
              </code>
              <div className="text-xs text-intel-text-secondary space-y-1">
                <p><strong>Marcadores:</strong> D3S1358, vWA, FGA, D8S1179, D21S11, D18S51, D5S818, D13S317, D7S820, AMEL</p>
                <p><strong>Formato:</strong> MARCADOR:alelo1,alelo2</p>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <h3 className="font-semibold text-sm">Información del Modelo</h3>
            </CardHeader>
            <CardContent className="text-sm text-intel-text-secondary space-y-1">
              <p><strong>Modelo:</strong> Llama 3</p>
              <p><strong>Servidor:</strong> Ollama (local)</p>
              <p><strong>Puerto:</strong> 11434</p>
            </CardContent>
          </Card>
        </div>
      </div>

      {/* Modal de Reconocimiento Facial */}
      {mostrarFacial && (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center z-50 p-4">
          <div className="bg-intel-bg border border-intel-border rounded-lg w-full max-w-3xl max-h-[90vh] overflow-hidden flex flex-col">
            <div className="flex items-center justify-between p-4 border-b border-intel-border">
              <h2 className="text-lg font-semibold flex items-center gap-2">
                <HiCamera className="w-5 h-5 text-cyan-400" />
                Reconocimiento Facial
              </h2>
              <button
                onClick={() => setMostrarFacial(false)}
                className="p-1 hover:bg-intel-panel rounded transition-colors"
              >
                <HiX className="w-5 h-5" />
              </button>
            </div>
            <div className="flex-1 overflow-y-auto p-4">
              <FacialRecognition
                personasParaComparar={personas.map((p: { id: number; nombreCompleto?: string; nombres?: string; apellidos?: string; fotoUrl?: string }) => ({
                  id: p.id,
                  nombre: p.nombreCompleto || `${p.nombres || ''} ${p.apellidos || ''}`.trim(),
                  fotoUrl: p.fotoUrl || '',
                }))}
                onMatch={handleFacialMatch}
              />
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
