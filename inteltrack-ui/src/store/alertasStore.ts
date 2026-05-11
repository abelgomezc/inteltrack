import { create } from 'zustand'

export interface Alerta {
  id: string
  tipo: 'info' | 'warning' | 'error' | 'success' | 'critical'
  titulo: string
  mensaje: string
  fecha: Date
  leida: boolean
  entidad?: {
    tipo: 'persona' | 'caso' | 'busqueda'
    id: number
    nombre: string
  }
  accion?: {
    label: string
    url: string
  }
}

interface AlertasState {
  alertas: Alerta[]
  noLeidas: number
  mostrarPanel: boolean
  addAlerta: (alerta: Omit<Alerta, 'id' | 'fecha' | 'leida'>) => void
  marcarLeida: (id: string) => void
  marcarTodasLeidas: () => void
  eliminarAlerta: (id: string) => void
  limpiarAlertas: () => void
  togglePanel: () => void
  setMostrarPanel: (mostrar: boolean) => void
}

export const useAlertasStore = create<AlertasState>((set, get) => ({
  alertas: [],
  noLeidas: 0,
  mostrarPanel: false,

  addAlerta: (alertaData) => {
    const nuevaAlerta: Alerta = {
      ...alertaData,
      id: Date.now().toString() + Math.random().toString(36).substr(2, 9),
      fecha: new Date(),
      leida: false,
    }

    set((state) => ({
      alertas: [nuevaAlerta, ...state.alertas].slice(0, 50), // Máximo 50 alertas
      noLeidas: state.noLeidas + 1,
    }))

    // Notificación del navegador si está disponible y permitido
    if ('Notification' in window && Notification.permission === 'granted') {
      new Notification(nuevaAlerta.titulo, {
        body: nuevaAlerta.mensaje,
        icon: '/vite.svg',
        tag: nuevaAlerta.id,
      })
    }
  },

  marcarLeida: (id) => {
    set((state) => {
      const alerta = state.alertas.find((a) => a.id === id)
      if (!alerta || alerta.leida) return state

      return {
        alertas: state.alertas.map((a) =>
          a.id === id ? { ...a, leida: true } : a
        ),
        noLeidas: Math.max(0, state.noLeidas - 1),
      }
    })
  },

  marcarTodasLeidas: () => {
    set((state) => ({
      alertas: state.alertas.map((a) => ({ ...a, leida: true })),
      noLeidas: 0,
    }))
  },

  eliminarAlerta: (id) => {
    set((state) => {
      const alerta = state.alertas.find((a) => a.id === id)
      return {
        alertas: state.alertas.filter((a) => a.id !== id),
        noLeidas: alerta && !alerta.leida ? state.noLeidas - 1 : state.noLeidas,
      }
    })
  },

  limpiarAlertas: () => {
    set({ alertas: [], noLeidas: 0 })
  },

  togglePanel: () => {
    set((state) => ({ mostrarPanel: !state.mostrarPanel }))
  },

  setMostrarPanel: (mostrar) => {
    set({ mostrarPanel: mostrar })
  },
}))

// Hook para conectar con SSE del backend
export function useAlertasSSE() {
  const addAlerta = useAlertasStore((state) => state.addAlerta)

  const conectar = () => {
    const eventSource = new EventSource('/api/v1/alertas/stream')

    eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        addAlerta({
          tipo: data.tipo || 'info',
          titulo: data.titulo,
          mensaje: data.mensaje,
          entidad: data.entidad,
          accion: data.accion,
        })
      } catch (e) {
        console.error('Error parsing SSE alert:', e)
      }
    }

    eventSource.onerror = () => {
      eventSource.close()
      // Reintentar conexión después de 5 segundos
      setTimeout(conectar, 5000)
    }

    return eventSource
  }

  return { conectar }
}

// Función para solicitar permisos de notificación
export async function solicitarPermisosNotificacion(): Promise<boolean> {
  if (!('Notification' in window)) {
    return false
  }

  if (Notification.permission === 'granted') {
    return true
  }

  if (Notification.permission !== 'denied') {
    const permission = await Notification.requestPermission()
    return permission === 'granted'
  }

  return false
}
