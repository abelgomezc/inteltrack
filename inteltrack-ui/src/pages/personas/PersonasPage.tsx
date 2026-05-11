import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { HiSearch, HiPlus, HiFilter } from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import { LoadingScreen } from '@/components/ui/Spinner'
import { RiesgoBadge, EstadoBadge } from '@/components/ui/Badge'
import type { Persona, PageResponse, NivelRiesgo, EstadoObjetivo } from '@/types'

const riesgoOpciones = [
  { value: '', label: 'Todos los niveles' },
  { value: 'BAJO', label: 'Bajo' },
  { value: 'MEDIO', label: 'Medio' },
  { value: 'ALTO', label: 'Alto' },
  { value: 'CRITICO', label: 'Critico' },
]

const estadoOpciones = [
  { value: '', label: 'Todos los estados' },
  { value: 'ACTIVO', label: 'Activo' },
  { value: 'INACTIVO', label: 'Inactivo' },
  { value: 'BAJO_VIGILANCIA', label: 'Bajo Vigilancia' },
  { value: 'DETENIDO', label: 'Detenido' },
  { value: 'FUGADO', label: 'Fugado' },
]

export default function PersonasPage() {
  const navigate = useNavigate()
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [filtroRiesgo, setFiltroRiesgo] = useState('')
  const [filtroEstado, setFiltroEstado] = useState('')
  const [showFilters, setShowFilters] = useState(false)

  const { data, isLoading, error } = useQuery({
    queryKey: ['personas', page, search, filtroRiesgo, filtroEstado],
    queryFn: async () => {
      const params = new URLSearchParams({
        page: page.toString(),
        size: '20',
        sort: 'fechaCreacion,desc',
      })
      if (search) params.append('buscar', search)
      if (filtroRiesgo) params.append('nivelRiesgo', filtroRiesgo)
      if (filtroEstado) params.append('estado', filtroEstado)

      const res = await api.get<PageResponse<Persona>>(`/personas?${params}`)
      return res.data
    },
  })

  if (isLoading) {
    return <LoadingScreen message="Cargando personas..." />
  }

  if (error) {
    return (
      <div className="text-center py-12">
        <p className="text-red-400">Error al cargar personas</p>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Personas</h1>
          <p className="text-intel-text-secondary">
            {data?.totalElements || 0} personas registradas
          </p>
        </div>
        <Button onClick={() => navigate('/personas/nuevo')}>
          <HiPlus className="w-4 h-4 mr-2" />
          Nueva Persona
        </Button>
      </div>

      {/* Search and filters */}
      <Card>
        <CardContent className="space-y-4">
          <div className="flex gap-4">
            <div className="flex-1 relative">
              <HiSearch className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-intel-text-secondary" />
              <Input
                placeholder="Buscar por nombre, cedula, alias..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value)
                  setPage(0)
                }}
                className="pl-10"
              />
            </div>
            <Button
              variant="secondary"
              onClick={() => setShowFilters(!showFilters)}
              className={showFilters ? 'bg-intel-accent/10 border-intel-accent' : ''}
            >
              <HiFilter className="w-4 h-4 mr-2" />
              Filtros
            </Button>
          </div>

          {showFilters && (
            <div className="flex gap-4 pt-4 border-t border-intel-border">
              <Select
                label="Nivel de Riesgo"
                options={riesgoOpciones}
                value={filtroRiesgo}
                onChange={(e) => {
                  setFiltroRiesgo(e.target.value)
                  setPage(0)
                }}
              />
              <Select
                label="Estado"
                options={estadoOpciones}
                value={filtroEstado}
                onChange={(e) => {
                  setFiltroEstado(e.target.value)
                  setPage(0)
                }}
              />
            </div>
          )}
        </CardContent>
      </Card>

      {/* Personas grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        {data?.content.map((persona) => (
          <Card
            key={persona.id}
            hover
            onClick={() => navigate(`/personas/${persona.id}`)}
            className="overflow-hidden"
          >
            <div className="p-4">
              <div className="flex items-start gap-3">
                {persona.fotoUrl ? (
                  <img
                    src={persona.fotoUrl}
                    alt={persona.nombreCompleto}
                    className={`w-12 h-12 rounded-full object-cover border-2 ${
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
                    className={`w-12 h-12 rounded-full flex items-center justify-center text-lg font-semibold ${
                      persona.nivelRiesgo === 'CRITICO'
                        ? 'bg-red-500/20 text-red-400 animate-pulse'
                        : persona.nivelRiesgo === 'ALTO'
                        ? 'bg-red-500/20 text-red-400'
                        : persona.nivelRiesgo === 'MEDIO'
                        ? 'bg-yellow-500/20 text-yellow-400'
                        : 'bg-green-500/20 text-green-400'
                    }`}
                  >
                    {persona.nombres?.charAt(0)}
                  </div>
                )}
                <div className="flex-1 min-w-0">
                  <h3 className="font-semibold truncate">{persona.nombreCompleto}</h3>
                  <p className="text-sm text-intel-text-secondary">{persona.cedula || 'Sin cedula'}</p>
                </div>
              </div>

              <div className="mt-4 flex items-center gap-2">
                <RiesgoBadge nivel={persona.nivelRiesgo as NivelRiesgo} />
                <EstadoBadge estado={persona.estado as EstadoObjetivo} />
              </div>

              {persona.aliases && persona.aliases.length > 0 && (
                <div className="mt-3 pt-3 border-t border-intel-border">
                  <p className="text-xs text-intel-text-secondary">
                    Alias: {persona.aliases.map((a) => a.alias).join(', ')}
                  </p>
                </div>
              )}
            </div>
          </Card>
        ))}
      </div>

      {/* Empty state */}
      {data?.content.length === 0 && (
        <div className="text-center py-12">
          <p className="text-intel-text-secondary">No se encontraron personas</p>
        </div>
      )}

      {/* Pagination */}
      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-between">
          <p className="text-sm text-intel-text-secondary">
            Mostrando {page * 20 + 1} - {Math.min((page + 1) * 20, data.totalElements)} de {data.totalElements}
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
