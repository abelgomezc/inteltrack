import { useState, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { HiSearch, HiX, HiUser, HiOfficeBuilding, HiTruck, HiGlobe, HiClock, HiFolder, HiFingerPrint } from 'react-icons/hi'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import { RiesgoBadge } from '@/components/ui/Badge'
import Spinner from '@/components/ui/Spinner'
import api from '@/api/axios'
import type { NivelRiesgo } from '@/types'

interface ResultadoBusqueda {
  id: string
  fuente: string
  tipo: 'PERSONA' | 'EMPRESA' | 'VEHICULO' | 'DIGITAL'
  titulo: string
  descripcion?: string
  datos: Record<string, unknown>
  relevancia: number
  nivelRiesgo?: NivelRiesgo
  timestamp: string
}

const tipoOpciones = [
  { value: 'GENERAL', label: 'Busqueda General' },
  { value: 'PERSONA', label: 'Personas' },
  { value: 'EMPRESA', label: 'Empresas' },
  { value: 'VEHICULO', label: 'Vehiculos' },
  { value: 'DIGITAL', label: 'Identidad Digital' },
]

const fuentesDisponibles = [
  { id: 'interna_personas', nombre: 'Base de Datos - Personas', activa: true },
  { id: 'interna_empresas', nombre: 'Base de Datos - Empresas', activa: true },
  { id: 'interna_vehiculos', nombre: 'Base de Datos - Vehiculos', activa: true },
  { id: 'interna_casos', nombre: 'Base de Datos - Casos', activa: true },
  { id: 'biometria', nombre: 'Biometria (ADN/Huellas)', activa: true },
  { id: 'haveibeenpwned', nombre: 'Have I Been Pwned', activa: false },
  { id: 'whois', nombre: 'WHOIS Lookup', activa: false },
  { id: 'crt_sh', nombre: 'Certificate Transparency', activa: false },
]

export default function BusquedaPage() {
  const navigate = useNavigate()
  const [termino, setTermino] = useState('')
  const [tipoObjetivo, setTipoObjetivo] = useState('GENERAL')
  const [fuentesSeleccionadas, setFuentesSeleccionadas] = useState<string[]>(['interna_personas', 'interna_empresas', 'interna_vehiculos', 'interna_casos', 'biometria'])
  const [resultados, setResultados] = useState<ResultadoBusqueda[]>([])
  const [buscando, setBuscando] = useState(false)
  const [historialBusquedas, setHistorialBusquedas] = useState<string[]>([])

  const toggleFuente = (id: string) => {
    setFuentesSeleccionadas(prev =>
      prev.includes(id)
        ? prev.filter(f => f !== id)
        : [...prev, id]
    )
  }

  const handleBuscar = useCallback(async () => {
    if (!termino.trim()) return

    setBuscando(true)
    setResultados([])

    // Add to history
    setHistorialBusquedas(prev => {
      const newHistory = [termino, ...prev.filter(h => h !== termino)].slice(0, 10)
      return newHistory
    })

    const nuevosResultados: ResultadoBusqueda[] = []
    const searchTerm = termino.trim().toLowerCase()

    try {
      // Buscar en PERSONAS
      if (fuentesSeleccionadas.includes('interna_personas') && (tipoObjetivo === 'GENERAL' || tipoObjetivo === 'PERSONA')) {
        try {
          const res = await api.get(`/personas/buscar?q=${encodeURIComponent(searchTerm)}&size=10`)
          const personas = res.data.content || []
          for (const p of personas) {
            nuevosResultados.push({
              id: `persona-${p.id}`,
              fuente: 'Base de Datos - Personas',
              tipo: 'PERSONA',
              titulo: `${p.nombres} ${p.apellidos}`,
              descripcion: `Cedula: ${p.cedula || 'N/A'} | ${p.ocupacion || 'Sin ocupacion'} | ${p.ciudad || 'Sin ciudad'}`,
              datos: { id: p.id, cedula: p.cedula, alias: p.alias },
              relevancia: 0.95,
              nivelRiesgo: p.nivelRiesgo,
              timestamp: new Date().toISOString(),
            })
          }
        } catch (e) { console.log('Error buscando personas:', e) }
      }

      // Buscar en CASOS
      if (fuentesSeleccionadas.includes('interna_casos') && (tipoObjetivo === 'GENERAL')) {
        try {
          const res = await api.get(`/casos?buscar=${encodeURIComponent(searchTerm)}&size=10`)
          const casos = res.data.content || []
          for (const c of casos) {
            nuevosResultados.push({
              id: `caso-${c.id}`,
              fuente: 'Base de Datos - Casos',
              tipo: 'EMPRESA', // Usamos EMPRESA icon para casos
              titulo: c.titulo,
              descripcion: `${c.numeroCaso} | ${c.tipoCaso || 'Sin tipo'} | Estado: ${c.estado}`,
              datos: { id: c.id, numeroCaso: c.numeroCaso },
              relevancia: 0.90,
              nivelRiesgo: c.prioridad,
              timestamp: new Date().toISOString(),
            })
          }
        } catch (e) { console.log('Error buscando casos:', e) }
      }

      // Buscar en BIOMETRIA - Huellas
      if (fuentesSeleccionadas.includes('biometria') && (tipoObjetivo === 'GENERAL')) {
        try {
          const res = await api.get(`/biometria/huellas/buscar?q=${encodeURIComponent(searchTerm)}&size=5`)
          const huellas = res.data.content || []
          for (const h of huellas) {
            nuevosResultados.push({
              id: `huella-${h.id}`,
              fuente: 'Biometria - Huellas',
              tipo: 'DIGITAL',
              titulo: `Huella: ${h.tipoHuella}`,
              descripcion: `${h.nombrePersona || 'Sin identificar'} | Caso: ${h.casoReferencia || 'N/A'} | ${h.esLatente ? 'LATENTE' : 'Registrada'}`,
              datos: { id: h.id, personaId: h.personaId },
              relevancia: 0.85,
              nivelRiesgo: h.personaId ? 'MEDIO' : 'ALTO',
              timestamp: new Date().toISOString(),
            })
          }
        } catch (e) { console.log('Error buscando huellas:', e) }
      }

      // Buscar en BIOMETRIA - ADN
      if (fuentesSeleccionadas.includes('biometria') && (tipoObjetivo === 'GENERAL')) {
        try {
          const res = await api.get(`/biometria/adn/buscar?q=${encodeURIComponent(searchTerm)}&size=5`)
          const perfiles = res.data.content || []
          for (const a of perfiles) {
            nuevosResultados.push({
              id: `adn-${a.id}`,
              fuente: 'Biometria - ADN',
              tipo: 'DIGITAL',
              titulo: `ADN: ${a.codigoMuestra}`,
              descripcion: `${a.nombrePersona || 'Sin identificar'} | Tipo: ${a.tipoMuestra || 'N/A'} | ${a.esMuestraEscena ? 'ESCENA CRIMEN' : 'Registrado'}`,
              datos: { id: a.id, personaId: a.personaId, codigoMuestra: a.codigoMuestra },
              relevancia: 0.90,
              nivelRiesgo: a.personaId ? 'MEDIO' : 'CRITICO',
              timestamp: new Date().toISOString(),
            })
          }
        } catch (e) { console.log('Error buscando ADN:', e) }
      }

      setResultados(nuevosResultados)

    } catch (error) {
      console.error('Error en busqueda:', error)
    } finally {
      setBuscando(false)
    }
  }, [termino, tipoObjetivo, fuentesSeleccionadas])

  const getIconForType = (tipo: string, id: string) => {
    if (id.startsWith('caso-')) return HiFolder
    if (id.startsWith('huella-')) return HiFingerPrint
    if (id.startsWith('adn-')) return HiFingerPrint
    switch (tipo) {
      case 'PERSONA': return HiUser
      case 'EMPRESA': return HiOfficeBuilding
      case 'VEHICULO': return HiTruck
      case 'DIGITAL': return HiGlobe
      default: return HiSearch
    }
  }

  const handleResultClick = (resultado: ResultadoBusqueda) => {
    const id = resultado.datos.id as number
    const personaId = resultado.datos.personaId as number

    if (resultado.id.startsWith('persona-') && id) {
      navigate(`/personas/${id}`)
    } else if (resultado.id.startsWith('caso-') && id) {
      navigate(`/casos/${id}`)
    } else if (resultado.id.startsWith('huella-') || resultado.id.startsWith('adn-')) {
      // Si tiene persona asociada, ir al perfil de esa persona
      if (personaId) {
        navigate(`/personas/${personaId}`)
      } else {
        // Si no tiene persona, ir a biometria
        navigate('/biometria')
      }
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Motor de Busqueda </h1>
        <p className="text-intel-text-secondary">Busca informacion en multiples fuentes de inteligencia</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        {/* Search panel */}
        <div className="lg:col-span-1 space-y-4">
          {/* Search form */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold">Parametros de Busqueda</h3>
            </CardHeader>
            <CardContent className="space-y-4">
              <Input
                label="Termino de busqueda"
                placeholder="Nombre, cedula, placa, email..."
                value={termino}
                onChange={(e) => setTermino(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && handleBuscar()}
              />

              <Select
                label="Tipo de objetivo"
                options={tipoOpciones}
                value={tipoObjetivo}
                onChange={(e) => setTipoObjetivo(e.target.value)}
              />

              <div>
                <label className="block text-sm font-medium text-intel-text mb-2">Fuentes</label>
                <div className="space-y-2">
                  {fuentesDisponibles.map((fuente) => (
                    <label
                      key={fuente.id}
                      className={`flex items-center gap-2 p-2 rounded-lg cursor-pointer transition-colors ${
                        fuentesSeleccionadas.includes(fuente.id)
                          ? 'bg-intel-accent/10 border border-intel-accent/30'
                          : 'bg-intel-panel border border-intel-border'
                      } ${!fuente.activa ? 'opacity-50' : ''}`}
                    >
                      <input
                        type="checkbox"
                        checked={fuentesSeleccionadas.includes(fuente.id)}
                        onChange={() => fuente.activa && toggleFuente(fuente.id)}
                        disabled={!fuente.activa}
                        className="rounded border-intel-border bg-intel-card text-intel-accent focus:ring-intel-accent"
                      />
                      <span className="text-sm">{fuente.nombre}</span>
                      {!fuente.activa && (
                        <span className="text-xs text-intel-text-secondary ml-auto">(Pronto)</span>
                      )}
                    </label>
                  ))}
                </div>
              </div>

              <Button onClick={handleBuscar} className="w-full" disabled={!termino.trim() || buscando}>
                {buscando ? (
                  <>
                    <Spinner size="sm" className="mr-2" />
                    Buscando...
                  </>
                ) : (
                  <>
                    <HiSearch className="w-4 h-4 mr-2" />
                    Buscar
                  </>
                )}
              </Button>
            </CardContent>
          </Card>

          {/* Search history */}
          {historialBusquedas.length > 0 && (
            <Card>
              <CardHeader className="flex items-center justify-between">
                <h3 className="font-semibold text-sm">Historial</h3>
                <button
                  onClick={() => setHistorialBusquedas([])}
                  className="text-intel-text-secondary hover:text-intel-text"
                >
                  <HiX className="w-4 h-4" />
                </button>
              </CardHeader>
              <CardContent className="p-2">
                {historialBusquedas.map((busqueda, index) => (
                  <button
                    key={index}
                    onClick={() => setTermino(busqueda)}
                    className="flex items-center gap-2 w-full px-2 py-1.5 text-sm text-intel-text-secondary hover:text-intel-text hover:bg-intel-panel rounded transition-colors"
                  >
                    <HiClock className="w-4 h-4" />
                    <span className="truncate">{busqueda}</span>
                  </button>
                ))}
              </CardContent>
            </Card>
          )}
        </div>

        {/* Results panel */}
        <div className="lg:col-span-3">
          <Card className="h-full">
            <CardHeader className="flex items-center justify-between">
              <h3 className="font-semibold">
                Resultados {resultados.length > 0 && `(${resultados.length})`}
              </h3>
              {buscando && (
                <div className="flex items-center gap-2 text-intel-accent">
                  <Spinner size="sm" />
                  <span className="text-sm">Buscando en fuentes...</span>
                </div>
              )}
            </CardHeader>
            <CardContent>
              {resultados.length === 0 && !buscando ? (
                <div className="text-center py-12">
                  <HiSearch className="w-12 h-12 mx-auto text-intel-text-secondary mb-4" />
                  <p className="text-intel-text-secondary">
                    Ingresa un termino de busqueda para comenzar
                  </p>
                </div>
              ) : (
                <div className="space-y-3">
                  {resultados.map((resultado) => {
                    const Icon = getIconForType(resultado.tipo, resultado.id)
                    return (
                      <div
                        key={resultado.id}
                        onClick={() => handleResultClick(resultado)}
                        className="flex items-start gap-4 p-4 bg-intel-panel rounded-lg border border-intel-border hover:border-intel-accent/50 cursor-pointer transition-all"
                      >
                        <div className="p-2 rounded-lg bg-intel-card">
                          <Icon className="w-5 h-5 text-intel-accent" />
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2 mb-1">
                            <h4 className="font-medium truncate">{resultado.titulo}</h4>
                            {resultado.nivelRiesgo && (
                              <RiesgoBadge nivel={resultado.nivelRiesgo} />
                            )}
                          </div>
                          {resultado.descripcion && (
                            <p className="text-sm text-intel-text-secondary mb-2">{resultado.descripcion}</p>
                          )}
                          <div className="flex items-center gap-4 text-xs text-intel-text-secondary">
                            <span>Fuente: {resultado.fuente}</span>
                            <span>Relevancia: {Math.round(resultado.relevancia * 100)}%</span>
                          </div>
                        </div>
                      </div>
                    )
                  })}
                </div>
              )}
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  )
}
