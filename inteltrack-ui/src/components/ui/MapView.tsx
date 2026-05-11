import { useEffect, useRef } from 'react'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { HiLocationMarker } from 'react-icons/hi'

// Fix para iconos de Leaflet en Vite
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png'
import markerIcon from 'leaflet/dist/images/marker-icon.png'
import markerShadow from 'leaflet/dist/images/marker-shadow.png'

// @ts-ignore
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
})

export interface MapMarker {
  id: string | number
  lat: number
  lng: number
  titulo: string
  descripcion?: string
  tipo?: 'persona' | 'caso' | 'evento' | 'ubicacion'
  color?: string
}

interface MapViewProps {
  markers?: MapMarker[]
  center?: [number, number]
  zoom?: number
  height?: string
  onMarkerClick?: (marker: MapMarker) => void
  showControls?: boolean
}

const tipoColores: Record<string, string> = {
  persona: '#22c55e',
  caso: '#3b82f6',
  evento: '#a855f7',
  ubicacion: '#eab308',
}

function createCustomIcon(color: string = '#3b82f6'): L.DivIcon {
  return L.divIcon({
    className: 'custom-marker',
    html: `
      <div style="
        background-color: ${color};
        width: 24px;
        height: 24px;
        border-radius: 50%;
        border: 3px solid white;
        box-shadow: 0 2px 5px rgba(0,0,0,0.3);
      "></div>
    `,
    iconSize: [24, 24],
    iconAnchor: [12, 12],
    popupAnchor: [0, -12],
  })
}

export default function MapView({
  markers = [],
  center = [-2.1894, -79.8891], // Guayaquil, Ecuador por defecto
  zoom = 12,
  height = '400px',
  onMarkerClick,
  showControls = true,
}: MapViewProps) {
  const mapRef = useRef<HTMLDivElement>(null)
  const mapInstanceRef = useRef<L.Map | null>(null)

  useEffect(() => {
    if (!mapRef.current || mapInstanceRef.current) return

    // Crear mapa
    const map = L.map(mapRef.current, {
      center,
      zoom,
      zoomControl: showControls,
    })

    // Añadir tile layer (OpenStreetMap)
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
      maxZoom: 19,
    }).addTo(map)

    mapInstanceRef.current = map

    return () => {
      map.remove()
      mapInstanceRef.current = null
    }
  }, [])

  // Actualizar markers cuando cambien
  useEffect(() => {
    const map = mapInstanceRef.current
    if (!map) return

    // Limpiar markers existentes
    map.eachLayer((layer) => {
      if (layer instanceof L.Marker) {
        map.removeLayer(layer)
      }
    })

    // Añadir nuevos markers
    markers.forEach((markerData) => {
      const color = markerData.color || tipoColores[markerData.tipo || 'ubicacion'] || '#3b82f6'
      const icon = createCustomIcon(color)

      const marker = L.marker([markerData.lat, markerData.lng], { icon }).addTo(map)

      // Popup con información
      const popupContent = `
        <div style="min-width: 150px;">
          <strong style="font-size: 14px;">${markerData.titulo}</strong>
          ${markerData.descripcion ? `<p style="margin: 5px 0 0; font-size: 12px; color: #666;">${markerData.descripcion}</p>` : ''}
          ${markerData.tipo ? `<span style="display: inline-block; margin-top: 5px; padding: 2px 6px; background: ${color}20; color: ${color}; border-radius: 4px; font-size: 10px; text-transform: uppercase;">${markerData.tipo}</span>` : ''}
        </div>
      `
      marker.bindPopup(popupContent)

      if (onMarkerClick) {
        marker.on('click', () => onMarkerClick(markerData))
      }
    })

    // Ajustar vista si hay markers
    if (markers.length > 0) {
      const bounds = L.latLngBounds(markers.map((m) => [m.lat, m.lng]))
      map.fitBounds(bounds, { padding: [50, 50], maxZoom: 15 })
    }
  }, [markers, onMarkerClick])

  return (
    <div className="relative rounded-lg overflow-hidden border border-intel-border">
      <div ref={mapRef} style={{ height, width: '100%' }} />
      {markers.length === 0 && (
        <div className="absolute inset-0 flex items-center justify-center bg-intel-card/80 pointer-events-none">
          <div className="text-center text-intel-text-secondary">
            <HiLocationMarker className="w-12 h-12 mx-auto mb-2 opacity-50" />
            <p>Sin ubicaciones registradas</p>
          </div>
        </div>
      )}
    </div>
  )
}

// Componente simple para mostrar una ubicación única
export function MapViewSingle({
  lat,
  lng,
  titulo,
  height = '200px',
}: {
  lat: number
  lng: number
  titulo: string
  height?: string
}) {
  return (
    <MapView
      markers={[{ id: 1, lat, lng, titulo }]}
      center={[lat, lng]}
      zoom={15}
      height={height}
      showControls={false}
    />
  )
}

// Mini mapa para cards
export function MapMini({
  markers,
  height = '150px',
}: {
  markers: MapMarker[]
  height?: string
}) {
  return (
    <MapView
      markers={markers}
      height={height}
      showControls={false}
    />
  )
}
