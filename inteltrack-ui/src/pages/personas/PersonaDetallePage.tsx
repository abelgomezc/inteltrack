import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import {
  HiArrowLeft,
  HiPhone,
  HiMail,
  HiLocationMarker,
  HiIdentification,
  HiOfficeBuilding,
  HiShare,
  HiCalendar,
  HiPencil,
  HiFlag,
  HiExclamation,
  HiGlobe,
  HiUser,
  HiLightBulb,
  HiX,
  HiLink,
  HiSearch,
  HiUserGroup,
} from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import { LoadingScreen, Spinner } from '@/components/ui/Spinner'
import { RiesgoBadge } from '@/components/ui/Badge'
import type { NivelRiesgo } from '@/types'

// Tipos de relación disponibles (agrupados)
const tiposRelacion = [
  { group: 'Familiares', options: [
    { value: 'PADRE', label: 'Padre' },
    { value: 'MADRE', label: 'Madre' },
    { value: 'HIJO', label: 'Hijo' },
    { value: 'HIJA', label: 'Hija' },
    { value: 'HERMANO', label: 'Hermano' },
    { value: 'HERMANA', label: 'Hermana' },
    { value: 'ESPOSO', label: 'Esposo' },
    { value: 'ESPOSA', label: 'Esposa' },
    { value: 'PRIMO', label: 'Primo/a' },
    { value: 'TIO', label: 'Tío/a' },
    { value: 'ABUELO', label: 'Abuelo/a' },
    { value: 'FAMILIAR_OTRO', label: 'Otro familiar' },
  ]},
  { group: 'Laborales', options: [
    { value: 'JEFE', label: 'Jefe' },
    { value: 'EMPLEADO', label: 'Empleado' },
    { value: 'COMPAÑERO_TRABAJO', label: 'Compañero de trabajo' },
    { value: 'SOCIO_NEGOCIO', label: 'Socio de negocio' },
    { value: 'CLIENTE', label: 'Cliente' },
    { value: 'PROVEEDOR', label: 'Proveedor' },
  ]},
  { group: 'Sociales', options: [
    { value: 'AMIGO', label: 'Amigo' },
    { value: 'CONOCIDO', label: 'Conocido' },
    { value: 'VECINO', label: 'Vecino' },
    { value: 'COMPAÑERO_ESTUDIO', label: 'Compañero de estudio' },
    { value: 'PAREJA', label: 'Pareja' },
    { value: 'EX_PAREJA', label: 'Ex pareja' },
  ]},
  { group: 'Criminales', options: [
    { value: 'COMPLICE', label: 'Cómplice' },
    { value: 'LIDER_BANDA', label: 'Líder de banda' },
    { value: 'SUBORDINADO_BANDA', label: 'Subordinado de banda' },
    { value: 'CONTACTO_ILEGAL', label: 'Contacto ilegal' },
    { value: 'SICARIO', label: 'Sicario' },
    { value: 'INTERMEDIARIO', label: 'Intermediario' },
    { value: 'TESTAFERRO', label: 'Testaferro' },
  ]},
  { group: 'Coincidencias Técnicas', options: [
    { value: 'MISMA_IP', label: 'Misma IP' },
    { value: 'MISMO_TELEFONO', label: 'Mismo teléfono' },
    { value: 'MISMO_DOMICILIO', label: 'Mismo domicilio' },
    { value: 'MISMO_VEHICULO', label: 'Mismo vehículo' },
    { value: 'MISMA_CUENTA_BANCARIA', label: 'Misma cuenta bancaria' },
  ]},
  { group: 'Otros', options: [
    { value: 'TESTIGO', label: 'Testigo' },
    { value: 'VICTIMA', label: 'Víctima' },
    { value: 'COMUNICACION', label: 'Comunicación frecuente' },
    { value: 'OTRO', label: 'Otro tipo' },
  ]},
]

const nivelesConfianza = [
  { value: 'CONFIRMADO', label: 'Confirmado (verificado)' },
  { value: 'PROBABLE', label: 'Probable (evidencia indirecta)' },
  { value: 'SOSPECHOSO', label: 'Sospechoso (sin confirmar)' },
]

// Interface que coincide con PersonaResponse del backend
interface PersonaDetalle {
  id: number
  nombres: string
  apellidos: string
  nombreCompleto: string
  alias?: string
  cedula?: string
  pasaporte?: string
  fechaNacimiento?: string
  nacionalidad?: string
  genero?: 'MASCULINO' | 'FEMENINO' | 'OTRO'
  direccion?: string
  ciudad?: string
  pais?: string
  telefono?: string
  correo?: string
  ocupacion?: string
  nivelRiesgo: NivelRiesgo
  puntuacionRiesgo: number
  tieneAntecedentes: boolean
  esBuscado: boolean
  fotoUrl?: string
  notas?: string
  aliasAdicionales?: Array<{ id: number; alias: string; contexto?: string }>
  identidadesDigitales?: Array<{ id: number; plataforma: string; nombreUsuario: string; url?: string }>
  fechaCreacion: string
  fechaActualizacion: string
}

interface PersonaSimple {
  id: number
  nombreCompleto: string
  cedula?: string
  fotoUrl?: string
}

interface RelacionRequest {
  idPersonaA: number
  idPersonaB: number
  tipoRelacion: string
  descripcion?: string
  nivelConfianza: string
  fuente?: string
  bidireccional: boolean
}

export default function PersonaDetallePage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  // Estados para modal de relación
  const [showRelacionModal, setShowRelacionModal] = useState(false)
  const [busquedaPersona, setBusquedaPersona] = useState('')
  const [busquedaDebounced, setBusquedaDebounced] = useState('')
  const [personaSeleccionada, setPersonaSeleccionada] = useState<PersonaSimple | null>(null)

  // Debounce para la búsqueda (evita múltiples requests)
  useEffect(() => {
    const timer = setTimeout(() => {
      setBusquedaDebounced(busquedaPersona)
    }, 400) // 400ms de delay

    return () => clearTimeout(timer)
  }, [busquedaPersona])
  const [tipoRelacion, setTipoRelacion] = useState('')
  const [nivelConfianza, setNivelConfianza] = useState('PROBABLE')
  const [descripcionRelacion, setDescripcionRelacion] = useState('')
  const [bidireccional, setBidireccional] = useState(true)

  const [showIaModal, setShowIaModal] = useState(false)
  const [iaAnalisis, setIaAnalisis] = useState<{
    titulo?: string
    resumenEjecutivo?: string
    secciones?: Array<{ titulo: string; contenido: string }>
    recomendaciones?: Array<{ titulo: string; descripcion: string; prioridad: string }>
    evaluacionAmenaza?: { nivelRiesgo: string; justificacion: string }
    error?: string
  } | null>(null)
  const [iaLoading, setIaLoading] = useState(false)

  const { data: persona, isLoading, error } = useQuery({
    queryKey: ['persona', id],
    queryFn: async () => {
      const res = await api.get<PersonaDetalle>(`/personas/${id}`)
      return res.data
    },
    enabled: !!id,
  })

  // Buscar personas para vincular (con debounce)
  const { data: personasBusqueda = [], isFetching: buscandoPersonas, error: errorBusqueda } = useQuery({
    queryKey: ['personas-busqueda', busquedaDebounced],
    queryFn: async () => {
      if (busquedaDebounced.length < 2) return []
      try {
        const res = await api.get(`/personas/buscar?q=${encodeURIComponent(busquedaDebounced)}&size=10`)
        return (res.data.content || res.data || []).filter((p: PersonaSimple) => p.id !== Number(id))
      } catch (err: unknown) {
        // Si falla /buscar, intentar con el endpoint de listado
        console.warn('Error en /buscar, intentando endpoint alternativo:', err)
        const res = await api.get(`/personas?size=50`)
        const termino = busquedaDebounced.toLowerCase()
        return (res.data.content || res.data || [])
          .filter((p: PersonaSimple) =>
            p.id !== Number(id) &&
            (p.nombreCompleto?.toLowerCase().includes(termino) ||
             p.cedula?.includes(busquedaDebounced))
          )
          .slice(0, 10)
      }
    },
    enabled: busquedaDebounced.length >= 2 && showRelacionModal,
    retry: 1,
    staleTime: 30000, // Cache por 30 segundos
  })

  // Mutation para crear relación
  const crearRelacionMutation = useMutation({
    mutationFn: async (data: RelacionRequest) => {
      const res = await api.post('/grafo/relacion', data)
      return res.data
    },
    onSuccess: () => {
      toast.success('Relación creada correctamente')
      queryClient.invalidateQueries({ queryKey: ['grafo'] })
      cerrarModalRelacion()
    },
    onError: () => {
      toast.error('Error al crear la relación')
    },
  })

  const cerrarModalRelacion = () => {
    setShowRelacionModal(false)
    setBusquedaPersona('')
    setPersonaSeleccionada(null)
    setTipoRelacion('')
    setNivelConfianza('PROBABLE')
    setDescripcionRelacion('')
    setBidireccional(true)
  }

  const handleCrearRelacion = () => {
    if (!persona || !personaSeleccionada || !tipoRelacion) return

    crearRelacionMutation.mutate({
      idPersonaA: persona.id,
      idPersonaB: personaSeleccionada.id,
      tipoRelacion,
      descripcion: descripcionRelacion || undefined,
      nivelConfianza,
      bidireccional,
    })
  }

  const handleAnalizarConIA = async () => {
    if (!persona) return
    setShowIaModal(true)
    setIaLoading(true)
    setIaAnalisis(null)

    try {
      const res = await api.get(`/ia/reporte/persona/${persona.id}`)
      setIaAnalisis(res.data)
    } catch (err) {
      setIaAnalisis({ error: 'Error al conectar con el asistente IA. Verifica que Ollama esté ejecutándose.' })
    } finally {
      setIaLoading(false)
    }
  }

  if (isLoading) {
    return <LoadingScreen message="Cargando perfil..." />
  }

  if (error || !persona) {
    return (
      <div className="text-center py-12">
        <p className="text-red-400">Error al cargar persona</p>
        <Button variant="secondary" onClick={() => navigate('/personas')} className="mt-4">
          Volver a la lista
        </Button>
      </div>
    )
  }

  const formatGenero = (genero?: string) => {
    if (!genero) return null
    const map: Record<string, string> = {
      MASCULINO: 'Masculino',
      FEMENINO: 'Femenino',
      OTRO: 'Otro',
    }
    return map[genero] || genero
  }

  const infoItems = [
    { icon: HiIdentification, label: 'Cédula', value: persona.cedula },
    { icon: HiIdentification, label: 'Pasaporte', value: persona.pasaporte },
    { icon: HiCalendar, label: 'Fecha Nacimiento', value: persona.fechaNacimiento },
    { icon: HiFlag, label: 'Nacionalidad', value: persona.nacionalidad },
    { icon: HiUser, label: 'Género', value: formatGenero(persona.genero) },
    { icon: HiOfficeBuilding, label: 'Ocupación', value: persona.ocupacion },
    { icon: HiPhone, label: 'Teléfono', value: persona.telefono },
    { icon: HiMail, label: 'Correo', value: persona.correo },
    { icon: HiLocationMarker, label: 'Dirección', value: persona.direccion },
    { icon: HiLocationMarker, label: 'Ciudad', value: persona.ciudad },
    { icon: HiGlobe, label: 'País', value: persona.pais },
  ].filter((item) => item.value)

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/personas')}>
          <HiArrowLeft className="w-5 h-5" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">{persona.nombreCompleto}</h1>
          <div className="flex items-center gap-2 mt-1 flex-wrap">
            <RiesgoBadge nivel={persona.nivelRiesgo} />
            {persona.tieneAntecedentes && (
              <span className="text-xs bg-red-500/20 text-red-400 px-2 py-0.5 rounded border border-red-500/30">
                Con Antecedentes
              </span>
            )}
            {persona.esBuscado && (
              <span className="text-xs bg-red-600/30 text-red-300 px-2 py-0.5 rounded border border-red-500/50 animate-pulse flex items-center gap-1">
                <HiExclamation className="w-3 h-3" />
                BUSCADO
              </span>
            )}
          </div>
        </div>
        <div className="flex gap-2">
          <Button variant="secondary" onClick={() => navigate(`/personas/${persona.id}/editar`)}>
            <HiPencil className="w-4 h-4 mr-2" />
            Editar
          </Button>
          <Button onClick={() => navigate(`/grafo/${persona.id}`)}>
            <HiShare className="w-4 h-4 mr-2" />
            Ver Grafo
          </Button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main info */}
        <div className="lg:col-span-2 space-y-6">
          {/* Personal info */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold">Información Personal</h3>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {infoItems.map((item) => (
                  <div key={item.label} className="flex items-start gap-3">
                    <item.icon className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                    <div>
                      <p className="text-xs text-intel-text-secondary">{item.label}</p>
                      <p className="font-medium">{item.value}</p>
                    </div>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>

          {/* Risk Assessment */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold">Evaluación de Riesgo</h3>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                <div className="text-center p-4 bg-intel-panel rounded-lg">
                  <p className="text-xs text-intel-text-secondary mb-2">Nivel de Riesgo</p>
                  <RiesgoBadge nivel={persona.nivelRiesgo} />
                </div>
                <div className="text-center p-4 bg-intel-panel rounded-lg">
                  <p className="text-xs text-intel-text-secondary mb-2">Puntuación</p>
                  <p className="text-2xl font-bold">{persona.puntuacionRiesgo}<span className="text-sm text-intel-text-secondary">/100</span></p>
                </div>
                <div className="text-center p-4 bg-intel-panel rounded-lg">
                  <p className="text-xs text-intel-text-secondary mb-2">Antecedentes</p>
                  <p className={`font-semibold ${persona.tieneAntecedentes ? 'text-red-400' : 'text-green-400'}`}>
                    {persona.tieneAntecedentes ? 'Sí' : 'No'}
                  </p>
                </div>
                <div className="text-center p-4 bg-intel-panel rounded-lg">
                  <p className="text-xs text-intel-text-secondary mb-2">Estado</p>
                  <p className={`font-semibold ${persona.esBuscado ? 'text-red-400 animate-pulse' : 'text-green-400'}`}>
                    {persona.esBuscado ? 'BUSCADO' : 'Normal'}
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Alias */}
          {persona.alias && (
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Alias Principal</h3>
              </CardHeader>
              <CardContent>
                <p className="text-yellow-400 font-medium text-lg">"{persona.alias}"</p>
              </CardContent>
            </Card>
          )}

          {/* Notes */}
          {persona.notas && (
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Notas / Observaciones</h3>
              </CardHeader>
              <CardContent>
                <p className="text-intel-text-secondary whitespace-pre-wrap">{persona.notas}</p>
              </CardContent>
            </Card>
          )}

          {/* Digital Identities */}
          {persona.identidadesDigitales && persona.identidadesDigitales.length > 0 && (
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Identidades Digitales</h3>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {persona.identidadesDigitales.map((identidad) => (
                    <div key={identidad.id} className="p-3 bg-intel-panel rounded-lg">
                      <p className="text-xs text-intel-text-secondary">{identidad.plataforma}</p>
                      <p className="font-medium">{identidad.nombreUsuario}</p>
                      {identidad.url && (
                        <a
                          href={identidad.url}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-xs text-blue-400 hover:underline"
                        >
                          Ver perfil
                        </a>
                      )}
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {/* Photo / Avatar */}
          <Card>
            <CardContent className="flex flex-col items-center py-6">
              {persona.fotoUrl ? (
                <img
                  src={persona.fotoUrl}
                  alt={persona.nombreCompleto}
                  className={`w-32 h-32 rounded-full object-cover border-4 ${
                    persona.nivelRiesgo === 'CRITICO'
                      ? 'border-red-500 animate-pulse'
                      : persona.nivelRiesgo === 'ALTO'
                      ? 'border-red-500'
                      : persona.nivelRiesgo === 'MEDIO'
                      ? 'border-yellow-500'
                      : 'border-green-500'
                  }`}
                />
              ) : (
                <div
                  className={`w-32 h-32 rounded-full flex items-center justify-center text-4xl font-bold ${
                    persona.nivelRiesgo === 'CRITICO' || persona.nivelRiesgo === 'ALTO'
                      ? 'bg-red-500/20 text-red-400'
                      : persona.nivelRiesgo === 'MEDIO'
                      ? 'bg-yellow-500/20 text-yellow-400'
                      : 'bg-green-500/20 text-green-400'
                  }`}
                >
                  {persona.nombres?.charAt(0)}
                </div>
              )}
              <h3 className="mt-4 font-semibold text-lg">{persona.nombres}</h3>
              <p className="text-intel-text-secondary">{persona.apellidos}</p>
            </CardContent>
          </Card>

          {/* Additional Aliases */}
          {persona.aliasAdicionales && persona.aliasAdicionales.length > 0 && (
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Alias Adicionales</h3>
              </CardHeader>
              <CardContent>
                <div className="space-y-2">
                  {persona.aliasAdicionales.map((alias) => (
                    <div key={alias.id} className="p-2 bg-intel-panel rounded-lg">
                      <p className="font-medium text-yellow-400">"{alias.alias}"</p>
                      {alias.contexto && (
                        <p className="text-xs text-intel-text-secondary">{alias.contexto}</p>
                      )}
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}

          {/* Quick actions */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold">Acciones Rápidas</h3>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button
                variant="secondary"
                className="w-full justify-start"
                onClick={() => navigate(`/grafo/${persona.id}`)}
              >
                <HiShare className="w-4 h-4 mr-2" />
                Ver Relaciones
              </Button>
              <Button
                variant="secondary"
                className="w-full justify-start text-green-400 hover:text-green-300"
                onClick={() => setShowRelacionModal(true)}
              >
                <HiLink className="w-4 h-4 mr-2" />
                Vincular con Persona
              </Button>
              <Button
                variant="secondary"
                className="w-full justify-start"
                onClick={() => navigate(`/busqueda?termino=${encodeURIComponent(persona.nombreCompleto)}`)}
              >
                <HiSearch className="w-4 h-4 mr-2" />
                Buscar 
              </Button>
              <Button
                variant="primary"
                className="w-full justify-start bg-purple-600 hover:bg-purple-700"
                onClick={handleAnalizarConIA}
              >
                <HiLightBulb className="w-4 h-4 mr-2" />
                Analizar con IA
              </Button>
            </CardContent>
          </Card>

          {/* Metadata */}
          <Card>
            <CardContent className="text-sm text-intel-text-secondary space-y-1">
              <p>Creado: {new Date(persona.fechaCreacion).toLocaleDateString('es-EC')}</p>
              <p>Actualizado: {new Date(persona.fechaActualizacion).toLocaleDateString('es-EC')}</p>
            </CardContent>
          </Card>
        </div>
      </div>

      {/* Modal de Análisis IA */}
      {showIaModal && (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center z-50 p-4">
          <div className="bg-intel-panel border border-intel-border rounded-lg w-full max-w-2xl max-h-[80vh] flex flex-col">
            <div className="flex items-center justify-between p-4 border-b border-intel-border">
              <div className="flex items-center gap-2">
                <HiLightBulb className="w-5 h-5 text-purple-400" />
                <h3 className="font-semibold">Análisis de Inteligencia Artificial</h3>
              </div>
              <button
                onClick={() => setShowIaModal(false)}
                className="text-intel-text-secondary hover:text-intel-text"
              >
                <HiX className="w-5 h-5" />
              </button>
            </div>
            <div className="flex-1 p-4 overflow-auto">
              {iaLoading ? (
                <div className="flex flex-col items-center justify-center py-12">
                  <Spinner size="lg" />
                  <p className="mt-4 text-intel-text-secondary">Analizando perfil con IA...</p>
                  <p className="text-sm text-intel-text-secondary mt-1">Esto puede tomar unos segundos</p>
                </div>
              ) : iaAnalisis ? (
                <div className="space-y-4">
                  {iaAnalisis.error ? (
                    <div className="bg-red-500/10 border border-red-500/30 p-4 rounded-lg text-red-400">
                      {iaAnalisis.error}
                    </div>
                  ) : (
                    <>
                      {iaAnalisis.titulo && (
                        <h4 className="text-lg font-semibold text-intel-accent">{iaAnalisis.titulo}</h4>
                      )}
                      {iaAnalisis.resumenEjecutivo && (
                        <div className="bg-intel-card p-4 rounded-lg">
                          <p className="text-sm text-intel-text-secondary mb-1">Resumen Ejecutivo</p>
                          <p className="text-intel-text">{iaAnalisis.resumenEjecutivo}</p>
                        </div>
                      )}
                      {iaAnalisis.evaluacionAmenaza && (
                        <div className="bg-intel-card p-4 rounded-lg">
                          <p className="text-sm text-intel-text-secondary mb-1">Evaluación de Amenaza</p>
                          <p className="font-medium text-yellow-400">{iaAnalisis.evaluacionAmenaza.nivelRiesgo}</p>
                          <p className="text-intel-text mt-2">{iaAnalisis.evaluacionAmenaza.justificacion}</p>
                        </div>
                      )}
                      {iaAnalisis.secciones && iaAnalisis.secciones.length > 0 && (
                        <div className="space-y-3">
                          {iaAnalisis.secciones.map((seccion, idx) => (
                            <div key={idx} className="bg-intel-card p-4 rounded-lg">
                              <p className="font-medium text-intel-text mb-2">{seccion.titulo}</p>
                              <p className="text-intel-text-secondary whitespace-pre-wrap">{seccion.contenido}</p>
                            </div>
                          ))}
                        </div>
                      )}
                      {iaAnalisis.recomendaciones && iaAnalisis.recomendaciones.length > 0 && (
                        <div className="bg-intel-card p-4 rounded-lg">
                          <p className="text-sm text-intel-text-secondary mb-2">Recomendaciones</p>
                          <ul className="space-y-2">
                            {iaAnalisis.recomendaciones.map((rec, idx) => (
                              <li key={idx} className="flex items-start gap-2">
                                <span className={`text-xs px-2 py-0.5 rounded ${
                                  rec.prioridad === 'ALTA' ? 'bg-red-500/20 text-red-400' :
                                  rec.prioridad === 'MEDIA' ? 'bg-yellow-500/20 text-yellow-400' :
                                  'bg-green-500/20 text-green-400'
                                }`}>{rec.prioridad}</span>
                                <div>
                                  <p className="font-medium text-intel-text">{rec.titulo}</p>
                                  <p className="text-sm text-intel-text-secondary">{rec.descripcion}</p>
                                </div>
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </>
                  )}
                </div>
              ) : null}
            </div>
            <div className="p-4 border-t border-intel-border flex justify-end gap-2">
              <Button variant="secondary" onClick={() => setShowIaModal(false)}>
                Cerrar
              </Button>
              {!iaLoading && (
                <Button onClick={handleAnalizarConIA}>
                  Volver a Analizar
                </Button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Modal de Vincular Persona */}
      {showRelacionModal && (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center z-50 p-4">
          <div className="bg-intel-card border border-intel-border rounded-xl w-full max-w-xl max-h-[85vh] overflow-hidden flex flex-col">
            {/* Header */}
            <div className="flex items-center justify-between p-4 border-b border-intel-border">
              <div className="flex items-center gap-2">
                <HiUserGroup className="w-5 h-5 text-green-400" />
                <div>
                  <h3 className="font-semibold">Vincular con otra persona</h3>
                  <p className="text-xs text-intel-text-secondary">
                    Desde: {persona?.nombreCompleto}
                  </p>
                </div>
              </div>
              <button
                onClick={cerrarModalRelacion}
                className="p-2 rounded-lg hover:bg-intel-panel transition-colors"
              >
                <HiX className="w-5 h-5" />
              </button>
            </div>

            {/* Content */}
            <div className="flex-1 p-4 overflow-y-auto space-y-4">
              {/* Paso 1: Buscar persona */}
              <div>
                <label className="block text-sm font-medium mb-2">
                  1. Buscar persona a vincular
                </label>
                <div className="relative">
                  <HiSearch className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-intel-text-secondary" />
                  <Input
                    placeholder="Escribe nombre, cédula o alias..."
                    value={busquedaPersona}
                    onChange={(e) => setBusquedaPersona(e.target.value)}
                    className="pl-9"
                  />
                </div>

                {/* Resultados de búsqueda */}
                {busquedaPersona.length >= 2 && (
                  <div className="mt-2 max-h-40 overflow-y-auto border border-intel-border rounded-lg">
                    {buscandoPersonas ? (
                      <div className="p-4 text-center">
                        <Spinner size="sm" />
                        <p className="text-xs text-intel-text-secondary mt-1">Buscando...</p>
                      </div>
                    ) : errorBusqueda ? (
                      <div className="p-4 text-center text-red-400 text-sm">
                        Error al buscar. Intente de nuevo.
                      </div>
                    ) : personasBusqueda.length === 0 ? (
                      <div className="p-4 text-center text-intel-text-secondary text-sm">
                        No se encontraron personas
                      </div>
                    ) : (
                      personasBusqueda.map((p: PersonaSimple) => (
                        <button
                          key={p.id}
                          onClick={() => {
                            setPersonaSeleccionada(p)
                            setBusquedaPersona('')
                          }}
                          className={`w-full text-left p-3 flex items-center gap-3 hover:bg-intel-panel transition-colors border-b border-intel-border last:border-b-0 ${
                            personaSeleccionada?.id === p.id ? 'bg-intel-accent/10' : ''
                          }`}
                        >
                          {p.fotoUrl ? (
                            <img src={p.fotoUrl} alt="" className="w-8 h-8 rounded-full object-cover" />
                          ) : (
                            <div className="w-8 h-8 rounded-full bg-intel-panel flex items-center justify-center text-sm font-bold">
                              {p.nombreCompleto?.charAt(0)}
                            </div>
                          )}
                          <div>
                            <p className="font-medium text-sm">{p.nombreCompleto}</p>
                            {p.cedula && <p className="text-xs text-intel-text-secondary">CI: {p.cedula}</p>}
                          </div>
                        </button>
                      ))
                    )}
                  </div>
                )}

                {/* Persona seleccionada */}
                {personaSeleccionada && (
                  <div className="mt-2 p-3 bg-green-500/10 border border-green-500/30 rounded-lg flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      {personaSeleccionada.fotoUrl ? (
                        <img src={personaSeleccionada.fotoUrl} alt="" className="w-10 h-10 rounded-full object-cover" />
                      ) : (
                        <div className="w-10 h-10 rounded-full bg-intel-panel flex items-center justify-center text-lg font-bold">
                          {personaSeleccionada.nombreCompleto?.charAt(0)}
                        </div>
                      )}
                      <div>
                        <p className="font-medium">{personaSeleccionada.nombreCompleto}</p>
                        {personaSeleccionada.cedula && (
                          <p className="text-xs text-intel-text-secondary">CI: {personaSeleccionada.cedula}</p>
                        )}
                      </div>
                    </div>
                    <button
                      onClick={() => setPersonaSeleccionada(null)}
                      className="text-intel-text-secondary hover:text-red-400"
                    >
                      <HiX className="w-4 h-4" />
                    </button>
                  </div>
                )}
              </div>

              {/* Paso 2: Tipo de relación */}
              <div>
                <label className="block text-sm font-medium mb-2">
                  2. Tipo de relación
                </label>
                <Select
                  value={tipoRelacion}
                  onChange={(e) => setTipoRelacion(e.target.value)}
                  options={[
                    { value: '', label: 'Selecciona el tipo de relación...' },
                    ...tiposRelacion.flatMap(g =>
                      g.options.map(o => ({
                        value: o.value,
                        label: `${g.group} → ${o.label}`
                      }))
                    )
                  ]}
                />
              </div>

              {/* Paso 3: Nivel de confianza */}
              <div>
                <label className="block text-sm font-medium mb-2">
                  3. Nivel de confianza
                </label>
                <Select
                  value={nivelConfianza}
                  onChange={(e) => setNivelConfianza(e.target.value)}
                  options={nivelesConfianza}
                />
              </div>

              {/* Descripción (opcional) */}
              <div>
                <label className="block text-sm font-medium mb-2">
                  Descripción (opcional)
                </label>
                <textarea
                  value={descripcionRelacion}
                  onChange={(e) => setDescripcionRelacion(e.target.value)}
                  placeholder="Ej: Se conocieron en el trabajo, frecuentan mismos lugares..."
                  className="w-full bg-intel-panel border border-intel-border rounded-lg p-3 text-sm resize-none h-20 focus:outline-none focus:border-intel-accent"
                />
              </div>

              {/* Bidireccional */}
              <div className="flex items-center gap-3">
                <input
                  type="checkbox"
                  id="bidireccional"
                  checked={bidireccional}
                  onChange={(e) => setBidireccional(e.target.checked)}
                  className="w-4 h-4 rounded border-intel-border bg-intel-panel text-intel-accent focus:ring-intel-accent"
                />
                <label htmlFor="bidireccional" className="text-sm">
                  Relación bidireccional (ambos se conocen mutuamente)
                </label>
              </div>
            </div>

            {/* Footer */}
            <div className="flex gap-2 p-4 border-t border-intel-border bg-intel-panel/30">
              <Button variant="secondary" onClick={cerrarModalRelacion} className="flex-1">
                Cancelar
              </Button>
              <Button
                onClick={handleCrearRelacion}
                disabled={!personaSeleccionada || !tipoRelacion || crearRelacionMutation.isPending}
                className="flex-1 bg-green-600 hover:bg-green-700"
              >
                {crearRelacionMutation.isPending ? (
                  <>
                    <Spinner size="sm" className="mr-2" />
                    Creando...
                  </>
                ) : (
                  <>
                    <HiLink className="w-4 h-4 mr-2" />
                    Crear Vínculo
                  </>
                )}
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
