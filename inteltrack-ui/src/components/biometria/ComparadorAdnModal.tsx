import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import { X, Search, User, AlertTriangle, ClipboardCopy, PencilLine, ExternalLink } from 'lucide-react'
import api from '@/api/axios'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import { Spinner } from '@/components/ui/Spinner'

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

interface ResultadoComparacion {
  idMuestra: number
  codigoMuestra: string
  idPersona: number | null
  nombrePersona: string
  lociCoincidentes: number
  totalLoci: number
  porcentajeCoincidencia: number
  nivelCoincidencia: string
  esCoincidencia: boolean
  algoritmo: string
  tiempoProcesoMs: number
}

interface ComparadorAdnModalProps {
  isOpen: boolean
  onClose: () => void
}

const lociInfo = [
  { name: 'd3s1358', label: 'D3S1358', ejemplo: '17,19' },
  { name: 'vwa', label: 'vWA', ejemplo: '14,16' },
  { name: 'fga', label: 'FGA', ejemplo: '23,25' },
  { name: 'd8s1179', label: 'D8S1179', ejemplo: '13,15' },
  { name: 'd21s11', label: 'D21S11', ejemplo: '29,31' },
  { name: 'd18s51', label: 'D18S51', ejemplo: '15,17' },
  { name: 'd5s818', label: 'D5S818', ejemplo: '11,12' },
  { name: 'd13s317', label: 'D13S317', ejemplo: '8,11' },
  { name: 'd7s820', label: 'D7S820', ejemplo: '10,11' },
  { name: 'amelogenina', label: 'Amelogenina', ejemplo: 'X,Y' },
]

// Mapeo de nombres alternativos para loci
const lociAliases: Record<string, string> = {
  'd3s1358': 'd3s1358',
  'd3': 'd3s1358',
  'vwa': 'vwa',
  'fga': 'fga',
  'd8s1179': 'd8s1179',
  'd8': 'd8s1179',
  'd21s11': 'd21s11',
  'd21': 'd21s11',
  'd18s51': 'd18s51',
  'd18': 'd18s51',
  'd5s818': 'd5s818',
  'd5': 'd5s818',
  'd13s317': 'd13s317',
  'd13': 'd13s317',
  'd7s820': 'd7s820',
  'd7': 'd7s820',
  'amelogenina': 'amelogenina',
  'amel': 'amelogenina',
  'am': 'amelogenina',
}

// Parser de cadena STR completa
function parseStrSequence(input: string): ComparacionAdnRequest {
  const result: ComparacionAdnRequest = {}

  // Limpiar input
  const cleanInput = input.trim().toUpperCase()
  if (!cleanInput) return result

  // Soportar varios formatos:
  // Formato 1: D3S1358:14,16;vWA:18,20;FGA:23,25
  // Formato 2: D3S1358=14,16|vWA=18,20|FGA=23,25
  // Formato 3: D3S1358 14,16 vWA 18,20 FGA 23,25
  // Formato 4: D3:14,16;vWA:18,20 (abreviaturas)

  // Normalizar separadores
  const normalized = cleanInput
    .replace(/[|]/g, ';')
    .replace(/[=]/g, ':')

  // Dividir por ; o espacios dobles o tabs
  const parts = normalized.split(/[;\t]|\s{2,}/).filter(p => p.trim())

  for (const part of parts) {
    // Buscar formato LOCUS:ALELOS o LOCUS ALELOS
    const match = part.match(/^([A-Z0-9]+)[:\s]+([0-9X,Y]+)$/i)
    if (match) {
      const locusName = match[1].toLowerCase().replace(/\s/g, '')
      const alelos = match[2].trim()

      // Buscar el locus en los aliases
      const normalizedLocus = lociAliases[locusName]
      if (normalizedLocus) {
        result[normalizedLocus as keyof ComparacionAdnRequest] = alelos
      }
    }
  }

  return result
}

const nivelColor: Record<string, string> = {
  'IDENTIDAD': 'bg-green-500/20 text-green-400 border-green-500/50',
  'MUY ALTA': 'bg-blue-500/20 text-blue-400 border-blue-500/50',
  'ALTA': 'bg-cyan-500/20 text-cyan-400 border-cyan-500/50',
  'MODERADA': 'bg-yellow-500/20 text-yellow-400 border-yellow-500/50',
  'BAJA': 'bg-orange-500/20 text-orange-400 border-orange-500/50',
  'SIN COINCIDENCIA': 'bg-red-500/20 text-red-400 border-red-500/50',
}

export default function ComparadorAdnModal({ isOpen, onClose }: ComparadorAdnModalProps) {
  const navigate = useNavigate()
  const [loci, setLoci] = useState<ComparacionAdnRequest>({})
  const [resultados, setResultados] = useState<ResultadoComparacion[]>([])
  const [modoEntrada, setModoEntrada] = useState<'cadena' | 'campos'>('cadena')
  const [cadenaStr, setCadenaStr] = useState('')
  const [parseError, setParseError] = useState<string | null>(null)

  const comparar = useMutation({
    mutationFn: async (data: ComparacionAdnRequest) => {
      const res = await api.post<ResultadoComparacion[]>('/biometria/adn/comparar', data)
      return res.data
    },
    onSuccess: (data) => {
      setResultados(data)
    },
  })

  const handleChange = (name: string, value: string) => {
    setLoci(prev => ({
      ...prev,
      [name]: value.trim() || undefined
    }))
  }

  // Manejar cambio en textarea de cadena STR
  const handleCadenaChange = (value: string) => {
    setCadenaStr(value)
    setParseError(null)

    if (value.trim()) {
      const parsed = parseStrSequence(value)
      const lociCount = Object.values(parsed).filter(v => v).length

      if (lociCount === 0 && value.trim().length > 5) {
        setParseError('No se reconocieron loci. Usa formato: D3S1358:14,16;vWA:18,20')
      } else {
        setLoci(parsed)
      }
    } else {
      setLoci({})
    }
  }

  const handleComparar = () => {
    const hasAtLeastOneLoci = Object.values(loci).some(v => v && v.trim())
    if (!hasAtLeastOneLoci) return
    comparar.mutate(loci)
  }

  const handleLimpiar = () => {
    setLoci({})
    setResultados([])
    setCadenaStr('')
    setParseError(null)
  }

  // Generar cadena STR desde los campos
  const generarCadenaDesdesCampos = (): string => {
    return lociInfo
      .filter(l => loci[l.name as keyof ComparacionAdnRequest])
      .map(l => `${l.label}:${loci[l.name as keyof ComparacionAdnRequest]}`)
      .join(';')
  }

  // Contar loci llenos
  const lociLlenos = Object.values(loci).filter(v => v && v.trim()).length

  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
      <div className="bg-intel-card border border-intel-border rounded-xl w-full max-w-4xl max-h-[90vh] overflow-hidden shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-intel-border">
          <div>
            <h2 className="text-xl font-bold">Comparador de ADN por Loci STR</h2>
            <p className="text-sm text-intel-text-secondary">
              Ingresa los valores de los loci STR para buscar coincidencias en la base de datos
            </p>
          </div>
          <button
            onClick={onClose}
            className="p-2 rounded-lg hover:bg-intel-panel transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-4 overflow-y-auto max-h-[calc(90vh-140px)]">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Input Form */}
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="font-semibold text-intel-accent">Loci STR de la Muestra</h3>
                {/* Toggle de modo */}
                <div className="flex bg-intel-panel rounded-lg p-1">
                  <button
                    onClick={() => {
                      setModoEntrada('cadena')
                      if (modoEntrada === 'campos') {
                        setCadenaStr(generarCadenaDesdesCampos())
                      }
                    }}
                    className={`px-3 py-1 text-xs rounded transition-colors ${
                      modoEntrada === 'cadena'
                        ? 'bg-intel-accent text-white'
                        : 'text-intel-text-secondary hover:text-intel-text'
                    }`}
                  >
                    <ClipboardCopy className="w-3 h-3 inline mr-1" />
                    Pegar Cadena
                  </button>
                  <button
                    onClick={() => setModoEntrada('campos')}
                    className={`px-3 py-1 text-xs rounded transition-colors ${
                      modoEntrada === 'campos'
                        ? 'bg-intel-accent text-white'
                        : 'text-intel-text-secondary hover:text-intel-text'
                    }`}
                  >
                    <PencilLine className="w-3 h-3 inline mr-1" />
                    Por Campo
                  </button>
                </div>
              </div>

              {/* Modo Cadena - Textarea */}
              {modoEntrada === 'cadena' && (
                <div className="space-y-3">
                  <p className="text-xs text-intel-text-secondary">
                    Pega la secuencia STR completa. Formatos soportados:
                  </p>
                  <div className="text-xs font-mono bg-intel-panel/50 p-2 rounded text-intel-text-secondary">
                    D3S1358:14,16;vWA:18,20;FGA:23,25;D8S1179:13,15...
                  </div>
                  <textarea
                    value={cadenaStr}
                    onChange={(e) => handleCadenaChange(e.target.value)}
                    placeholder="D3S1358:14,16;vWA:18,20;FGA:23,25;D8S1179:13,15;D21S11:29,31;D18S51:15,17;D5S818:11,12;D13S317:8,11;D7S820:10,11;Amelogenina:X,Y"
                    className="w-full h-28 bg-intel-panel border border-intel-border rounded-lg p-3 text-sm font-mono resize-none focus:outline-none focus:border-intel-accent"
                  />
                  {parseError && (
                    <p className="text-xs text-red-400">{parseError}</p>
                  )}
                  {lociLlenos > 0 && (
                    <p className="text-xs text-green-400">
                      {lociLlenos} loci reconocidos correctamente
                    </p>
                  )}

                  {/* Preview de loci parseados */}
                  {lociLlenos > 0 && (
                    <div className="flex flex-wrap gap-2">
                      {lociInfo.map((l) => {
                        const valor = loci[l.name as keyof ComparacionAdnRequest]
                        if (!valor) return null
                        return (
                          <span
                            key={l.name}
                            className="px-2 py-1 text-xs bg-intel-accent/20 text-intel-accent rounded font-mono"
                          >
                            {l.label}: {valor}
                          </span>
                        )
                      })}
                    </div>
                  )}
                </div>
              )}

              {/* Modo Campos - Inputs individuales */}
              {modoEntrada === 'campos' && (
                <>
                  <p className="text-xs text-intel-text-secondary">
                    Formato: dos alelos separados por coma (ej: 17,19)
                  </p>
                  <div className="grid grid-cols-2 gap-3">
                    {lociInfo.map((locus) => (
                      <div key={locus.name}>
                        <label className="block text-xs font-medium text-intel-text-secondary mb-1">
                          {locus.label}
                        </label>
                        <Input
                          placeholder={locus.ejemplo}
                          value={loci[locus.name as keyof ComparacionAdnRequest] || ''}
                          onChange={(e) => handleChange(locus.name, e.target.value)}
                          className="text-sm font-mono"
                        />
                      </div>
                    ))}
                  </div>
                </>
              )}

              <div className="flex gap-2 pt-2">
                <Button
                  onClick={handleComparar}
                  disabled={comparar.isPending || lociLlenos === 0}
                  className="flex-1"
                >
                  {comparar.isPending ? (
                    <>
                      <Spinner size="sm" className="mr-2" />
                      Comparando...
                    </>
                  ) : (
                    <>
                      <Search className="w-4 h-4 mr-2" />
                      Comparar ({lociLlenos} loci)
                    </>
                  )}
                </Button>
                <Button variant="secondary" onClick={handleLimpiar}>
                  Limpiar
                </Button>
              </div>

              {/* Info Box */}
              <div className="bg-intel-panel/50 border border-intel-border rounded-lg p-3 text-xs">
                <p className="font-medium text-intel-accent mb-1">Como interpretar resultados:</p>
                <ul className="space-y-1 text-intel-text-secondary">
                  <li><span className="text-green-400">IDENTIDAD</span>: 100% coincidencia (misma persona)</li>
                  <li><span className="text-blue-400">MUY ALTA</span>: 90-99% (probable coincidencia)</li>
                  <li><span className="text-cyan-400">ALTA</span>: 70-89% (requiere verificacion)</li>
                  <li><span className="text-yellow-400">MODERADA</span>: 50-69% (posible parentesco)</li>
                  <li><span className="text-orange-400">BAJA</span>: 30-49% (parentesco lejano)</li>
                </ul>
              </div>
            </div>

            {/* Results */}
            <div className="space-y-4">
              <h3 className="font-semibold text-intel-accent">
                Resultados {resultados.length > 0 && `(${resultados.length})`}
              </h3>

              {comparar.isPending ? (
                <div className="flex flex-col items-center justify-center py-12">
                  <Spinner size="lg" />
                  <p className="mt-4 text-intel-text-secondary">Analizando base de datos...</p>
                </div>
              ) : resultados.length === 0 ? (
                <div className="flex flex-col items-center justify-center py-12 text-intel-text-secondary">
                  <Search className="w-12 h-12 mb-4 opacity-50" />
                  <p>Ingresa al menos un loci para comparar</p>
                </div>
              ) : (
                <div className="space-y-3 max-h-[400px] overflow-y-auto pr-2">
                  {resultados.map((resultado) => (
                    <div
                      key={resultado.idMuestra}
                      onClick={() => {
                        if (resultado.idPersona) {
                          onClose()
                          navigate(`/personas/${resultado.idPersona}`)
                        }
                      }}
                      className={`p-4 rounded-lg border transition-all ${nivelColor[resultado.nivelCoincidencia] || 'bg-intel-panel border-intel-border'} ${
                        resultado.idPersona
                          ? 'cursor-pointer hover:scale-[1.02] hover:shadow-lg'
                          : ''
                      }`}
                    >
                      <div className="flex items-start justify-between">
                        <div className="flex items-center gap-3">
                          <div className={`p-2 rounded-lg ${resultado.idPersona ? 'bg-green-500/20' : 'bg-yellow-500/20'}`}>
                            {resultado.idPersona ? (
                              <User className="w-5 h-5 text-green-400" />
                            ) : (
                              <AlertTriangle className="w-5 h-5 text-yellow-400" />
                            )}
                          </div>
                          <div>
                            <p className="font-medium flex items-center gap-2">
                              {resultado.nombrePersona}
                              {resultado.idPersona && (
                                <ExternalLink className="w-3 h-3 text-intel-text-secondary" />
                              )}
                            </p>
                            <p className="text-xs font-mono text-intel-text-secondary">
                              {resultado.codigoMuestra}
                            </p>
                          </div>
                        </div>
                        <div className="text-right">
                          <p className="text-2xl font-bold">
                            {resultado.porcentajeCoincidencia.toFixed(1)}%
                          </p>
                          <p className="text-xs text-intel-text-secondary">
                            {resultado.lociCoincidentes}/{resultado.totalLoci} loci
                          </p>
                        </div>
                      </div>

                      <div className="mt-3 flex items-center justify-between">
                        <span className={`px-2 py-1 rounded text-xs font-medium ${nivelColor[resultado.nivelCoincidencia] || ''}`}>
                          {resultado.nivelCoincidencia}
                        </span>
                        <span className="text-xs text-intel-text-secondary">
                          {resultado.tiempoProcesoMs}ms | {resultado.algoritmo}
                        </span>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Footer */}
        <div className="flex justify-end gap-2 p-4 border-t border-intel-border bg-intel-panel/30">
          <Button variant="secondary" onClick={onClose}>
            Cerrar
          </Button>
        </div>
      </div>
    </div>
  )
}
