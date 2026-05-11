import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { HiSearch, HiPlus, HiFolder, HiCalendar, HiUser } from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import { LoadingScreen } from '@/components/ui/Spinner'
import { EstadoCasoBadge } from '@/components/ui/Badge'
import type { PageResponse } from '@/types'

// Tipo adaptado al backend real
interface CasoBackend {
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
  etiquetas?: string[]
}

const estadoOpciones = [
  { value: '', label: 'Todos los estados' },
  { value: 'ABIERTO', label: 'Abierto' },
  { value: 'EN_INVESTIGACION', label: 'En Investigacion' },
  { value: 'PENDIENTE', label: 'Pendiente' },
  { value: 'RESUELTO', label: 'Resuelto' },
  { value: 'CERRADO', label: 'Cerrado' },
  { value: 'ARCHIVADO', label: 'Archivado' },
]

const prioridadOpciones = [
  { value: '', label: 'Todas las prioridades' },
  { value: 'BAJA', label: 'Baja' },
  { value: 'MEDIA', label: 'Media' },
  { value: 'ALTA', label: 'Alta' },
  { value: 'URGENTE', label: 'Urgente' },
  { value: 'CRITICA', label: 'Critica' },
]

const prioridadColors: Record<string, string> = {
  BAJA: 'text-green-400',
  MEDIA: 'text-yellow-400',
  ALTA: 'text-orange-400',
  URGENTE: 'text-red-400',
  CRITICA: 'text-red-500',
}

const PrioridadBadge = ({ prioridad }: { prioridad: string }) => {
  const colorClass = prioridadColors[prioridad] || 'text-gray-400'
  const bgClass = prioridad === 'CRITICA' || prioridad === 'URGENTE'
    ? 'bg-red-500/20 border-red-500/30'
    : prioridad === 'ALTA'
    ? 'bg-orange-500/20 border-orange-500/30'
    : prioridad === 'MEDIA'
    ? 'bg-yellow-500/20 border-yellow-500/30'
    : 'bg-green-500/20 border-green-500/30'

  return (
    <span className={`text-xs px-2 py-0.5 rounded border ${colorClass} ${bgClass}`}>
      {prioridad}
    </span>
  )
}

export default function CasosPage() {
  const navigate = useNavigate()
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [filtroEstado, setFiltroEstado] = useState('')
  const [filtroPrioridad, setFiltroPrioridad] = useState('')

  const { data, isLoading, error } = useQuery({
    queryKey: ['casos', page, search, filtroEstado, filtroPrioridad],
    queryFn: async () => {
      const params = new URLSearchParams({
        page: page.toString(),
        size: '12',
        sort: 'fechaCreacion,desc',
      })
      if (search) params.append('q', search)

      const res = await api.get<PageResponse<CasoBackend>>(`/casos?${params}`)
      return res.data
    },
  })

  if (isLoading) {
    return <LoadingScreen message="Cargando casos..." />
  }

  if (error) {
    return (
      <div className="text-center py-12">
        <p className="text-red-400">Error al cargar casos</p>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Casos de Investigacion</h1>
          <p className="text-intel-text-secondary">
            {data?.totalElements || 0} casos registrados
          </p>
        </div>
        <Button>
          <HiPlus className="w-4 h-4 mr-2" />
          Nuevo Caso
        </Button>
      </div>

      {/* Filters */}
      <Card>
        <CardContent className="flex flex-wrap gap-4">
          <div className="flex-1 min-w-64 relative">
            <HiSearch className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-intel-text-secondary" />
            <Input
              placeholder="Buscar por numero, titulo..."
              value={search}
              onChange={(e) => {
                setSearch(e.target.value)
                setPage(0)
              }}
              className="pl-10"
            />
          </div>
          <Select
            options={estadoOpciones}
            value={filtroEstado}
            onChange={(e) => {
              setFiltroEstado(e.target.value)
              setPage(0)
            }}
            className="w-48"
          />
          <Select
            options={prioridadOpciones}
            value={filtroPrioridad}
            onChange={(e) => {
              setFiltroPrioridad(e.target.value)
              setPage(0)
            }}
            className="w-48"
          />
        </CardContent>
      </Card>

      {/* Cases grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {data?.content.map((caso) => (
          <Card
            key={caso.id}
            hover
            onClick={() => navigate(`/casos/${caso.id}`)}
          >
            <CardHeader className="flex items-start justify-between">
              <div className="flex items-center gap-2">
                <HiFolder className={`w-5 h-5 ${prioridadColors[caso.prioridad] || 'text-gray-400'}`} />
                <span className="text-sm font-mono text-intel-text-secondary">{caso.numeroCaso}</span>
              </div>
              <PrioridadBadge prioridad={caso.prioridad} />
            </CardHeader>
            <CardContent className="space-y-3">
              <div>
                <h3 className="font-semibold line-clamp-2">{caso.titulo}</h3>
                {caso.descripcion && (
                  <p className="text-sm text-intel-text-secondary line-clamp-2 mt-1">{caso.descripcion}</p>
                )}
              </div>

              <div className="flex items-center gap-2">
                <EstadoCasoBadge estado={caso.estado as any} />
                {caso.esConfidencial && (
                  <span className="text-xs bg-purple-500/20 text-purple-400 px-2 py-0.5 rounded border border-purple-500/30">
                    Confidencial
                  </span>
                )}
              </div>

              <div className="pt-3 border-t border-intel-border space-y-1 text-sm text-intel-text-secondary">
                {caso.fechaInicio && (
                  <div className="flex items-center gap-2">
                    <HiCalendar className="w-4 h-4" />
                    <span>Inicio: {new Date(caso.fechaInicio).toLocaleDateString('es-EC')}</span>
                  </div>
                )}
                {caso.investigadorPrincipal && (
                  <div className="flex items-center gap-2">
                    <HiUser className="w-4 h-4" />
                    <span>Investigador: {caso.investigadorPrincipal}</span>
                  </div>
                )}
                {caso.ubicacion && (
                  <p className="truncate">Ubicacion: {caso.ubicacion}</p>
                )}
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      {/* Empty state */}
      {data?.content.length === 0 && (
        <div className="text-center py-12">
          <HiFolder className="w-12 h-12 mx-auto text-intel-text-secondary mb-4" />
          <p className="text-intel-text-secondary">No se encontraron casos</p>
        </div>
      )}

      {/* Pagination */}
      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-between">
          <p className="text-sm text-intel-text-secondary">
            Pagina {page + 1} de {data.totalPages}
          </p>
          <div className="flex gap-2">
            <Button
              variant="secondary"
              size="sm"
              onClick={() => setPage(page - 1)}
              disabled={page === 0}
            >
              Anterior
            </Button>
            <Button
              variant="secondary"
              size="sm"
              onClick={() => setPage(page + 1)}
              disabled={page >= data.totalPages - 1}
            >
              Siguiente
            </Button>
          </div>
        </div>
      )}
    </div>
  )
}
