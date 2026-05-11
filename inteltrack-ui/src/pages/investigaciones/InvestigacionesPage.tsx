import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { HiSearch, HiPlus, HiDocumentText, HiCalendar, HiUser, HiExclamation } from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import { LoadingScreen } from '@/components/ui/Spinner'
import { RiesgoBadge, EstadoCasoBadge } from '@/components/ui/Badge'
import type { Investigacion, PageResponse, NivelRiesgo, EstadoCaso } from '@/types'

const estadoOpciones = [
  { value: '', label: 'Todos los estados' },
  { value: 'ABIERTA', label: 'Abierta' },
  { value: 'EN_ANALISIS', label: 'En Analisis' },
  { value: 'CERRADA', label: 'Cerrada' },
  { value: 'ARCHIVADA', label: 'Archivada' },
]

const prioridadOpciones = [
  { value: '', label: 'Todas las prioridades' },
  { value: 'BAJO', label: 'Baja' },
  { value: 'MEDIO', label: 'Media' },
  { value: 'ALTO', label: 'Alta' },
  { value: 'CRITICO', label: 'Critica' },
]

export default function InvestigacionesPage() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [filtroEstado, setFiltroEstado] = useState('')
  const [filtroPrioridad, setFiltroPrioridad] = useState('')

  const { data, isLoading, error } = useQuery({
    queryKey: ['investigaciones', page, search, filtroEstado, filtroPrioridad],
    queryFn: async () => {
      const params = new URLSearchParams({
        page: page.toString(),
        size: '10',
        sort: 'fechaInicio,desc',
      })
      if (search) params.append('buscar', search)
      if (filtroEstado) params.append('estado', filtroEstado)
      if (filtroPrioridad) params.append('prioridad', filtroPrioridad)

      const res = await api.get<PageResponse<Investigacion>>(`/investigaciones?${params}`)
      return res.data
    },
  })

  if (isLoading) {
    return <LoadingScreen message="Cargando investigaciones..." />
  }

  if (error) {
    return (
      <div className="text-center py-12">
        <p className="text-red-400">Error al cargar investigaciones</p>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Investigaciones</h1>
          <p className="text-intel-text-secondary">
            {data?.totalElements || 0} investigaciones registradas
          </p>
        </div>
        <Button>
          <HiPlus className="w-4 h-4 mr-2" />
          Nueva Investigacion
        </Button>
      </div>

      {/* Filters */}
      <Card>
        <CardContent className="flex flex-wrap gap-4">
          <div className="flex-1 min-w-64 relative">
            <HiSearch className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-intel-text-secondary" />
            <Input
              placeholder="Buscar por codigo, titulo..."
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

      {/* Investigations list */}
      <div className="space-y-4">
        {data?.content.map((inv) => (
          <Card key={inv.id} hover>
            <CardContent className="flex items-start gap-4">
              <div className={`p-3 rounded-lg ${
                inv.prioridad === 'CRITICO' || inv.prioridad === 'ALTO'
                  ? 'bg-red-500/20'
                  : inv.prioridad === 'MEDIO'
                  ? 'bg-yellow-500/20'
                  : 'bg-green-500/20'
              }`}>
                <HiDocumentText className={`w-6 h-6 ${
                  inv.prioridad === 'CRITICO' || inv.prioridad === 'ALTO'
                    ? 'text-red-400'
                    : inv.prioridad === 'MEDIO'
                    ? 'text-yellow-400'
                    : 'text-green-400'
                }`} />
              </div>

              <div className="flex-1">
                <div className="flex items-start justify-between">
                  <div>
                    <span className="text-sm font-mono text-intel-text-secondary">{inv.codigo}</span>
                    <h3 className="font-semibold text-lg">{inv.titulo}</h3>
                  </div>
                  <div className="flex items-center gap-2">
                    <RiesgoBadge nivel={inv.prioridad as NivelRiesgo} />
                    <EstadoCasoBadge estado={inv.estado as EstadoCaso} />
                  </div>
                </div>

                {inv.descripcion && (
                  <p className="text-intel-text-secondary mt-2 line-clamp-2">{inv.descripcion}</p>
                )}

                {inv.hipotesis && (
                  <div className="mt-3 p-3 bg-intel-panel rounded-lg border-l-4 border-intel-accent">
                    <p className="text-sm">
                      <span className="font-medium text-intel-accent">Hipotesis: </span>
                      {inv.hipotesis}
                    </p>
                  </div>
                )}

                <div className="flex items-center gap-6 mt-4 text-sm text-intel-text-secondary">
                  <div className="flex items-center gap-1">
                    <HiCalendar className="w-4 h-4" />
                    <span>Inicio: {new Date(inv.fechaInicio).toLocaleDateString('es-EC')}</span>
                  </div>
                  {inv.fechaEstimadaCierre && (
                    <div className="flex items-center gap-1">
                      <HiExclamation className="w-4 h-4" />
                      <span>Est. cierre: {new Date(inv.fechaEstimadaCierre).toLocaleDateString('es-EC')}</span>
                    </div>
                  )}
                  {inv.liderInvestigacion && (
                    <div className="flex items-center gap-1">
                      <HiUser className="w-4 h-4" />
                      <span>Lider: {inv.liderInvestigacion}</span>
                    </div>
                  )}
                </div>

                {inv.caso && (
                  <div className="mt-3 pt-3 border-t border-intel-border">
                    <span className="text-xs text-intel-text-secondary">Caso asociado: </span>
                    <span className="text-sm font-medium">{inv.caso.titulo}</span>
                    <span className="text-xs text-intel-text-secondary ml-2">({inv.caso.codigo})</span>
                  </div>
                )}
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      {/* Empty state */}
      {data?.content.length === 0 && (
        <div className="text-center py-12">
          <HiDocumentText className="w-12 h-12 mx-auto text-intel-text-secondary mb-4" />
          <p className="text-intel-text-secondary">No se encontraron investigaciones</p>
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
