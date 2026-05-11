import { useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import {
  HiArrowLeft,
  HiFolder,
  HiCalendar,
  HiUser,
  HiLocationMarker,
  HiTag,
  HiDocumentText,
  HiPencil,
  HiTrash,
  HiExclamation,
  HiClock,
  HiOfficeBuilding,
  HiLightBulb,
  HiX,
} from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import { LoadingScreen, Spinner } from '@/components/ui/Spinner'
import { EstadoCasoBadge } from '@/components/ui/Badge'

interface CasoDetalle {
  id: number
  numeroCaso: string
  titulo: string
  descripcion?: string
  estado: string
  prioridad: string
  tipoDelito?: string
  fechaInicio?: string
  fechaCierre?: string
  investigadorPrincipal?: string
  unidadAsignada?: string
  ubicacion?: string
  notasInternas?: string
  esConfidencial?: boolean
  nivelAcceso?: number
  fechaCreacion: string
  fechaActualizacion?: string
  creadoPor?: string
  etiquetas?: string[]
}

const prioridadColors: Record<string, string> = {
  BAJA: 'text-green-400 bg-green-500/20 border-green-500/30',
  MEDIA: 'text-yellow-400 bg-yellow-500/20 border-yellow-500/30',
  ALTA: 'text-orange-400 bg-orange-500/20 border-orange-500/30',
  URGENTE: 'text-red-400 bg-red-500/20 border-red-500/30',
  CRITICA: 'text-red-500 bg-red-600/20 border-red-600/30',
}

const tipoDelitoLabels: Record<string, string> = {
  HOMICIDIO: 'Homicidio',
  ROBO: 'Robo',
  FRAUDE: 'Fraude',
  NARCOTRAFICO: 'Narcotrafico',
  LAVADO_DINERO: 'Lavado de Dinero',
  SECUESTRO: 'Secuestro',
  EXTORSION: 'Extorsion',
  CORRUPCION: 'Corrupcion',
  CIBERDELITO: 'Ciberdelito',
  TRAFICO_PERSONAS: 'Trafico de Personas',
  TERRORISMO: 'Terrorismo',
  CRIMEN_ORGANIZADO: 'Crimen Organizado',
  DELITO_SEXUAL: 'Delito Sexual',
  OTRO: 'Otro',
}

export default function CasoDetallePage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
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

  const { data: caso, isLoading, error } = useQuery({
    queryKey: ['caso', id],
    queryFn: async () => {
      const res = await api.get<CasoDetalle>(`/casos/${id}`)
      return res.data
    },
    enabled: !!id,
  })

  const handleAnalizarConIA = async () => {
    if (!caso) return
    setShowIaModal(true)
    setIaLoading(true)
    setIaAnalisis(null)

    try {
      const res = await api.get(`/ia/reporte/caso/${caso.id}`)
      setIaAnalisis(res.data)
    } catch (err) {
      setIaAnalisis({ error: 'Error al conectar con el asistente IA. Verifica que Ollama esté ejecutándose.' })
    } finally {
      setIaLoading(false)
    }
  }

  if (isLoading) {
    return <LoadingScreen message="Cargando caso..." />
  }

  if (error || !caso) {
    return (
      <div className="text-center py-12">
        <HiFolder className="w-16 h-16 mx-auto text-intel-text-secondary mb-4" />
        <p className="text-red-400 text-lg">Error al cargar el caso</p>
        <Button variant="secondary" className="mt-4" onClick={() => navigate('/casos')}>
          <HiArrowLeft className="w-4 h-4 mr-2" />
          Volver a Casos
        </Button>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-4">
          <Button variant="ghost" size="sm" onClick={() => navigate('/casos')}>
            <HiArrowLeft className="w-5 h-5" />
          </Button>
          <div>
            <div className="flex items-center gap-3 mb-1">
              <span className="text-sm font-mono text-intel-text-secondary">{caso.numeroCaso}</span>
              <EstadoCasoBadge estado={caso.estado as any} />
              <span className={`text-xs px-2 py-0.5 rounded border ${prioridadColors[caso.prioridad] || 'text-gray-400 bg-gray-500/20 border-gray-500/30'}`}>
                {caso.prioridad}
              </span>
              {caso.esConfidencial && (
                <span className="text-xs px-2 py-0.5 rounded border text-purple-400 bg-purple-500/20 border-purple-500/30">
                  Confidencial
                </span>
              )}
            </div>
            <h1 className="text-2xl font-bold">{caso.titulo}</h1>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <Button variant="secondary" size="sm">
            <HiPencil className="w-4 h-4 mr-2" />
            Editar
          </Button>
          <Button variant="danger" size="sm">
            <HiTrash className="w-4 h-4 mr-2" />
            Eliminar
          </Button>
        </div>
      </div>

      {/* Main content */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left column - Main info */}
        <div className="lg:col-span-2 space-y-6">
          {/* Description */}
          <Card>
            <CardHeader>
              <h2 className="text-lg font-semibold flex items-center gap-2">
                <HiDocumentText className="w-5 h-5 text-intel-accent" />
                Descripcion
              </h2>
            </CardHeader>
            <CardContent>
              <p className="text-intel-text-secondary whitespace-pre-wrap">
                {caso.descripcion || 'Sin descripcion'}
              </p>
            </CardContent>
          </Card>

          {/* Internal Notes */}
          {caso.notasInternas && (
            <Card>
              <CardHeader>
                <h2 className="text-lg font-semibold flex items-center gap-2">
                  <HiExclamation className="w-5 h-5 text-yellow-400" />
                  Notas Internas
                </h2>
              </CardHeader>
              <CardContent>
                <div className="p-4 bg-yellow-500/10 border border-yellow-500/30 rounded-lg">
                  <p className="text-yellow-200 whitespace-pre-wrap">{caso.notasInternas}</p>
                </div>
              </CardContent>
            </Card>
          )}

          {/* Tags */}
          {caso.etiquetas && caso.etiquetas.length > 0 && (
            <Card>
              <CardHeader>
                <h2 className="text-lg font-semibold flex items-center gap-2">
                  <HiTag className="w-5 h-5 text-intel-accent" />
                  Etiquetas
                </h2>
              </CardHeader>
              <CardContent>
                <div className="flex flex-wrap gap-2">
                  {caso.etiquetas.map((etiqueta, index) => (
                    <span
                      key={index}
                      className="px-3 py-1 bg-intel-accent/20 text-intel-accent rounded-full text-sm border border-intel-accent/30"
                    >
                      {etiqueta}
                    </span>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}
        </div>

        {/* Right column - Metadata */}
        <div className="space-y-6">
          {/* Case Info */}
          <Card>
            <CardHeader>
              <h2 className="text-lg font-semibold">Informacion del Caso</h2>
            </CardHeader>
            <CardContent className="space-y-4">
              {caso.tipoDelito && (
                <div className="flex items-start gap-3">
                  <HiFolder className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Tipo de Delito</p>
                    <p className="font-medium">{tipoDelitoLabels[caso.tipoDelito] || caso.tipoDelito}</p>
                  </div>
                </div>
              )}

              {caso.investigadorPrincipal && (
                <div className="flex items-start gap-3">
                  <HiUser className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Investigador Principal</p>
                    <p className="font-medium">{caso.investigadorPrincipal}</p>
                  </div>
                </div>
              )}

              {caso.unidadAsignada && (
                <div className="flex items-start gap-3">
                  <HiOfficeBuilding className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Unidad Asignada</p>
                    <p className="font-medium">{caso.unidadAsignada}</p>
                  </div>
                </div>
              )}

              {caso.ubicacion && (
                <div className="flex items-start gap-3">
                  <HiLocationMarker className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Ubicacion</p>
                    <p className="font-medium">{caso.ubicacion}</p>
                  </div>
                </div>
              )}

              {caso.nivelAcceso && (
                <div className="flex items-start gap-3">
                  <HiExclamation className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Nivel de Acceso</p>
                    <p className="font-medium">Nivel {caso.nivelAcceso}</p>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Dates */}
          <Card>
            <CardHeader>
              <h2 className="text-lg font-semibold">Fechas</h2>
            </CardHeader>
            <CardContent className="space-y-4">
              {caso.fechaInicio && (
                <div className="flex items-start gap-3">
                  <HiCalendar className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Fecha de Inicio</p>
                    <p className="font-medium">
                      {new Date(caso.fechaInicio).toLocaleDateString('es-EC', {
                        year: 'numeric',
                        month: 'long',
                        day: 'numeric',
                      })}
                    </p>
                  </div>
                </div>
              )}

              {caso.fechaCierre && (
                <div className="flex items-start gap-3">
                  <HiCalendar className="w-5 h-5 text-green-400 mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Fecha de Cierre</p>
                    <p className="font-medium text-green-400">
                      {new Date(caso.fechaCierre).toLocaleDateString('es-EC', {
                        year: 'numeric',
                        month: 'long',
                        day: 'numeric',
                      })}
                    </p>
                  </div>
                </div>
              )}

              <div className="flex items-start gap-3">
                <HiClock className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                <div>
                  <p className="text-xs text-intel-text-secondary">Creado</p>
                  <p className="font-medium">
                    {new Date(caso.fechaCreacion).toLocaleDateString('es-EC', {
                      year: 'numeric',
                      month: 'long',
                      day: 'numeric',
                    })}
                  </p>
                  {caso.creadoPor && (
                    <p className="text-xs text-intel-text-secondary">por {caso.creadoPor}</p>
                  )}
                </div>
              </div>

              {caso.fechaActualizacion && (
                <div className="flex items-start gap-3">
                  <HiClock className="w-5 h-5 text-intel-text-secondary mt-0.5" />
                  <div>
                    <p className="text-xs text-intel-text-secondary">Ultima Actualizacion</p>
                    <p className="font-medium">
                      {new Date(caso.fechaActualizacion).toLocaleDateString('es-EC', {
                        year: 'numeric',
                        month: 'long',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit',
                      })}
                    </p>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Quick Actions */}
          <Card>
            <CardHeader>
              <h2 className="text-lg font-semibold">Acciones Rapidas</h2>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button variant="secondary" className="w-full justify-start" onClick={() => navigate(`/grafo/${caso.id}`)}>
                <HiFolder className="w-4 h-4 mr-2" />
                Ver Grafo de Relaciones
              </Button>
              <Button variant="secondary" className="w-full justify-start">
                <HiDocumentText className="w-4 h-4 mr-2" />
                Generar Reporte
              </Button>
              <Button variant="secondary" className="w-full justify-start">
                <HiUser className="w-4 h-4 mr-2" />
                Vincular Persona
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
                  <p className="mt-4 text-intel-text-secondary">Analizando caso con IA...</p>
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
    </div>
  )
}
