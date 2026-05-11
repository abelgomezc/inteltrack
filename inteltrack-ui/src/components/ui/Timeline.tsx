import { HiCalendar, HiLocationMarker, HiUser, HiFolder, HiExclamation, HiCheckCircle, HiClock } from 'react-icons/hi'

export interface TimelineEvent {
  id: string | number
  fecha: string
  titulo: string
  descripcion?: string
  tipo: 'caso' | 'persona' | 'evento' | 'alerta' | 'ubicacion' | 'documento' | 'otro'
  importancia?: 'alta' | 'media' | 'baja'
  ubicacion?: string
  metadata?: Record<string, string | number>
}

interface TimelineProps {
  eventos: TimelineEvent[]
  titulo?: string
  maxItems?: number
  onEventClick?: (evento: TimelineEvent) => void
}

const tipoIconos: Record<string, React.ComponentType<{ className?: string }>> = {
  caso: HiFolder,
  persona: HiUser,
  evento: HiCalendar,
  alerta: HiExclamation,
  ubicacion: HiLocationMarker,
  documento: HiCheckCircle,
  otro: HiClock,
}

const tipoColores: Record<string, string> = {
  caso: 'bg-blue-500',
  persona: 'bg-green-500',
  evento: 'bg-purple-500',
  alerta: 'bg-red-500',
  ubicacion: 'bg-yellow-500',
  documento: 'bg-cyan-500',
  otro: 'bg-gray-500',
}

const importanciaColores: Record<string, string> = {
  alta: 'border-red-500',
  media: 'border-yellow-500',
  baja: 'border-green-500',
}

function formatFecha(fecha: string): string {
  try {
    const date = new Date(fecha)
    return date.toLocaleDateString('es-EC', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    })
  } catch {
    return fecha
  }
}

function formatFechaCorta(fecha: string): { dia: string; mes: string; anio: string } {
  try {
    const date = new Date(fecha)
    return {
      dia: date.getDate().toString().padStart(2, '0'),
      mes: date.toLocaleDateString('es-EC', { month: 'short' }).toUpperCase(),
      anio: date.getFullYear().toString(),
    }
  } catch {
    return { dia: '--', mes: '---', anio: '----' }
  }
}

export default function Timeline({ eventos, titulo, maxItems, onEventClick }: TimelineProps) {
  const eventosOrdenados = [...eventos]
    .sort((a, b) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime())
    .slice(0, maxItems || eventos.length)

  if (eventosOrdenados.length === 0) {
    return (
      <div className="text-center py-8 text-intel-text-secondary">
        <HiClock className="w-12 h-12 mx-auto mb-2 opacity-50" />
        <p>No hay eventos registrados</p>
      </div>
    )
  }

  return (
    <div className="space-y-4">
      {titulo && (
        <h3 className="font-semibold text-lg flex items-center gap-2">
          <HiClock className="w-5 h-5 text-intel-accent" />
          {titulo}
        </h3>
      )}

      <div className="relative">
        {/* Línea vertical */}
        <div className="absolute left-[60px] top-0 bottom-0 w-0.5 bg-intel-border" />

        <div className="space-y-4">
          {eventosOrdenados.map((evento, index) => {
            const Icon = tipoIconos[evento.tipo] || tipoIconos.otro
            const fechaCorta = formatFechaCorta(evento.fecha)

            return (
              <div
                key={evento.id}
                className={`flex gap-4 group ${onEventClick ? 'cursor-pointer' : ''}`}
                onClick={() => onEventClick?.(evento)}
              >
                {/* Fecha */}
                <div className="w-14 flex-shrink-0 text-right">
                  <div className="text-lg font-bold text-intel-text">{fechaCorta.dia}</div>
                  <div className="text-xs text-intel-text-secondary">{fechaCorta.mes}</div>
                  <div className="text-xs text-intel-text-secondary">{fechaCorta.anio}</div>
                </div>

                {/* Punto en la línea */}
                <div className="relative flex-shrink-0">
                  <div className={`w-4 h-4 rounded-full ${tipoColores[evento.tipo] || tipoColores.otro} border-2 border-intel-bg z-10 relative`} />
                </div>

                {/* Contenido */}
                <div
                  className={`flex-1 bg-intel-card rounded-lg p-4 border-l-4 ${
                    evento.importancia ? importanciaColores[evento.importancia] : 'border-intel-border'
                  } group-hover:bg-intel-card/80 transition-colors`}
                >
                  <div className="flex items-start justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <Icon className={`w-5 h-5 ${
                        evento.tipo === 'alerta' ? 'text-red-400' :
                        evento.tipo === 'caso' ? 'text-blue-400' :
                        evento.tipo === 'persona' ? 'text-green-400' :
                        'text-intel-text-secondary'
                      }`} />
                      <h4 className="font-medium text-intel-text">{evento.titulo}</h4>
                    </div>
                    {evento.importancia === 'alta' && (
                      <span className="text-xs px-2 py-0.5 rounded bg-red-500/20 text-red-400 border border-red-500/30">
                        Importante
                      </span>
                    )}
                  </div>

                  {evento.descripcion && (
                    <p className="text-sm text-intel-text-secondary mt-2">{evento.descripcion}</p>
                  )}

                  <div className="flex items-center gap-4 mt-3 text-xs text-intel-text-secondary">
                    <span className="flex items-center gap-1">
                      <HiClock className="w-3 h-3" />
                      {formatFecha(evento.fecha)}
                    </span>
                    {evento.ubicacion && (
                      <span className="flex items-center gap-1">
                        <HiLocationMarker className="w-3 h-3" />
                        {evento.ubicacion}
                      </span>
                    )}
                  </div>

                  {evento.metadata && Object.keys(evento.metadata).length > 0 && (
                    <div className="flex flex-wrap gap-2 mt-2">
                      {Object.entries(evento.metadata).map(([key, value]) => (
                        <span key={key} className="text-xs px-2 py-0.5 rounded bg-intel-panel text-intel-text-secondary">
                          {key}: {value}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      </div>
    </div>
  )
}

// Componente mini para mostrar en cards
export function TimelineMini({ eventos, maxItems = 5 }: { eventos: TimelineEvent[]; maxItems?: number }) {
  const eventosOrdenados = [...eventos]
    .sort((a, b) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime())
    .slice(0, maxItems)

  return (
    <div className="space-y-2">
      {eventosOrdenados.map((evento) => {
        const Icon = tipoIconos[evento.tipo] || tipoIconos.otro
        return (
          <div key={evento.id} className="flex items-center gap-3 p-2 rounded hover:bg-intel-panel">
            <div className={`w-8 h-8 rounded-full flex items-center justify-center ${tipoColores[evento.tipo] || tipoColores.otro}`}>
              <Icon className="w-4 h-4 text-white" />
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium truncate">{evento.titulo}</p>
              <p className="text-xs text-intel-text-secondary">{formatFecha(evento.fecha)}</p>
            </div>
          </div>
        )
      })}
    </div>
  )
}
