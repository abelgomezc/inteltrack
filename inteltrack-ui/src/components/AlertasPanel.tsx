import { useNavigate } from 'react-router-dom'
import {
  HiBell,
  HiX,
  HiExclamation,
  HiInformationCircle,
  HiCheckCircle,
  HiExclamationCircle,
  HiTrash,
  HiCheck,
  HiChevronRight,
} from 'react-icons/hi'
import { useAlertasStore, type Alerta } from '@/store/alertasStore'

const tipoIconos: Record<Alerta['tipo'], React.ComponentType<{ className?: string }>> = {
  info: HiInformationCircle,
  warning: HiExclamation,
  error: HiExclamationCircle,
  success: HiCheckCircle,
  critical: HiExclamationCircle,
}

const tipoColores: Record<Alerta['tipo'], string> = {
  info: 'text-blue-400 bg-blue-500/20',
  warning: 'text-yellow-400 bg-yellow-500/20',
  error: 'text-red-400 bg-red-500/20',
  success: 'text-green-400 bg-green-500/20',
  critical: 'text-red-500 bg-red-600/20 animate-pulse',
}

function formatTiempoRelativo(fecha: Date): string {
  const ahora = new Date()
  const diff = ahora.getTime() - fecha.getTime()
  const minutos = Math.floor(diff / 60000)
  const horas = Math.floor(diff / 3600000)
  const dias = Math.floor(diff / 86400000)

  if (minutos < 1) return 'Ahora mismo'
  if (minutos < 60) return `Hace ${minutos} min`
  if (horas < 24) return `Hace ${horas}h`
  return `Hace ${dias} días`
}

// Botón de notificaciones para el header
export function AlertasBoton() {
  const { noLeidas, togglePanel } = useAlertasStore()

  return (
    <button
      onClick={togglePanel}
      className="relative p-2 text-intel-text-secondary hover:text-intel-text hover:bg-intel-card rounded-lg transition-colors"
    >
      <HiBell className="w-5 h-5" />
      {noLeidas > 0 && (
        <span className="absolute -top-1 -right-1 w-5 h-5 bg-red-500 text-white text-xs font-bold rounded-full flex items-center justify-center animate-pulse">
          {noLeidas > 9 ? '9+' : noLeidas}
        </span>
      )}
    </button>
  )
}

// Panel de alertas
export default function AlertasPanel() {
  const navigate = useNavigate()
  const {
    alertas,
    mostrarPanel,
    setMostrarPanel,
    marcarLeida,
    marcarTodasLeidas,
    eliminarAlerta,
    limpiarAlertas,
  } = useAlertasStore()

  if (!mostrarPanel) return null

  const handleAccion = (alerta: Alerta) => {
    marcarLeida(alerta.id)
    if (alerta.accion?.url) {
      navigate(alerta.accion.url)
      setMostrarPanel(false)
    } else if (alerta.entidad) {
      const url = alerta.entidad.tipo === 'persona'
        ? `/personas/${alerta.entidad.id}`
        : alerta.entidad.tipo === 'caso'
        ? `/casos/${alerta.entidad.id}`
        : '/busqueda'
      navigate(url)
      setMostrarPanel(false)
    }
  }

  return (
    <>
      {/* Backdrop */}
      <div
        className="fixed inset-0 bg-black/50 z-40"
        onClick={() => setMostrarPanel(false)}
      />

      {/* Panel */}
      <div className="fixed right-0 top-0 h-full w-full max-w-md bg-intel-panel border-l border-intel-border shadow-xl z-50 flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-intel-border">
          <div className="flex items-center gap-2">
            <HiBell className="w-5 h-5 text-intel-accent" />
            <h2 className="font-semibold">Notificaciones</h2>
          </div>
          <div className="flex items-center gap-2">
            {alertas.length > 0 && (
              <>
                <button
                  onClick={marcarTodasLeidas}
                  className="text-xs text-intel-text-secondary hover:text-intel-text flex items-center gap-1"
                >
                  <HiCheck className="w-4 h-4" />
                  Marcar todas
                </button>
                <button
                  onClick={limpiarAlertas}
                  className="text-xs text-red-400 hover:text-red-300 flex items-center gap-1"
                >
                  <HiTrash className="w-4 h-4" />
                  Limpiar
                </button>
              </>
            )}
            <button
              onClick={() => setMostrarPanel(false)}
              className="p-1 text-intel-text-secondary hover:text-intel-text"
            >
              <HiX className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Lista de alertas */}
        <div className="flex-1 overflow-y-auto">
          {alertas.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-full text-intel-text-secondary">
              <HiBell className="w-16 h-16 opacity-20 mb-4" />
              <p>No hay notificaciones</p>
            </div>
          ) : (
            <div className="divide-y divide-intel-border">
              {alertas.map((alerta) => {
                const Icon = tipoIconos[alerta.tipo]
                return (
                  <div
                    key={alerta.id}
                    className={`p-4 hover:bg-intel-card/50 cursor-pointer transition-colors ${
                      !alerta.leida ? 'bg-intel-accent/5' : ''
                    }`}
                    onClick={() => handleAccion(alerta)}
                  >
                    <div className="flex gap-3">
                      <div className={`w-10 h-10 rounded-full flex items-center justify-center flex-shrink-0 ${tipoColores[alerta.tipo]}`}>
                        <Icon className="w-5 h-5" />
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-start justify-between gap-2">
                          <h4 className={`font-medium ${!alerta.leida ? 'text-intel-text' : 'text-intel-text-secondary'}`}>
                            {alerta.titulo}
                          </h4>
                          <button
                            onClick={(e) => {
                              e.stopPropagation()
                              eliminarAlerta(alerta.id)
                            }}
                            className="text-intel-text-secondary hover:text-red-400 p-1"
                          >
                            <HiX className="w-4 h-4" />
                          </button>
                        </div>
                        <p className="text-sm text-intel-text-secondary mt-1 line-clamp-2">
                          {alerta.mensaje}
                        </p>
                        <div className="flex items-center justify-between mt-2">
                          <span className="text-xs text-intel-text-secondary">
                            {formatTiempoRelativo(alerta.fecha)}
                          </span>
                          {(alerta.accion || alerta.entidad) && (
                            <span className="text-xs text-intel-accent flex items-center gap-1">
                              {alerta.accion?.label || 'Ver detalles'}
                              <HiChevronRight className="w-3 h-3" />
                            </span>
                          )}
                        </div>
                        {alerta.entidad && (
                          <div className="mt-2">
                            <span className="text-xs px-2 py-0.5 rounded bg-intel-card text-intel-text-secondary">
                              {alerta.entidad.tipo}: {alerta.entidad.nombre}
                            </span>
                          </div>
                        )}
                      </div>
                    </div>
                    {!alerta.leida && (
                      <div className="absolute left-0 top-0 bottom-0 w-1 bg-intel-accent" />
                    )}
                  </div>
                )
              })}
            </div>
          )}
        </div>
      </div>
    </>
  )
}

// Toast de alerta para mostrar temporalmente
export function AlertaToast({ alerta, onClose }: { alerta: Alerta; onClose: () => void }) {
  const Icon = tipoIconos[alerta.tipo]

  return (
    <div
      className={`fixed bottom-4 right-4 max-w-sm bg-intel-panel border border-intel-border rounded-lg shadow-xl p-4 z-50 animate-slide-in ${
        alerta.tipo === 'critical' ? 'border-red-500' : ''
      }`}
    >
      <div className="flex gap-3">
        <div className={`w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0 ${tipoColores[alerta.tipo]}`}>
          <Icon className="w-4 h-4" />
        </div>
        <div className="flex-1">
          <h4 className="font-medium text-intel-text">{alerta.titulo}</h4>
          <p className="text-sm text-intel-text-secondary mt-1">{alerta.mensaje}</p>
        </div>
        <button onClick={onClose} className="text-intel-text-secondary hover:text-intel-text">
          <HiX className="w-5 h-5" />
        </button>
      </div>
    </div>
  )
}
