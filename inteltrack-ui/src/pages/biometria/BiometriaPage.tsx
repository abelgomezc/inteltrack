import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import {
  Fingerprint,
  FlaskConical,
  Search,
  User,
  CheckCircle2,
  XCircle,
  Scale,
  Camera,
  Eye,
  Link2,
  Copy,
  X,
  ExternalLink
} from 'lucide-react'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import { Spinner } from '@/components/ui/Spinner'
import ComparadorAdnModal from '@/components/biometria/ComparadorAdnModal'
import FacialRecognition from '@/components/FacialRecognition'
import type { PageResponse } from '@/types'

interface PersonaResumen {
  id: number
  nombreCompleto: string
  cedula: string | null
}

interface HuellaDactilar {
  id: number
  persona: PersonaResumen | null
  tipoHuella: string | null
  hashMinutiae: string
  casoReferencia: string | null
  calidad: string
  esLatente: boolean
  ubicacionEscena: string | null
  notas: string | null
  fechaCreacion: string
}

interface PerfilAdn {
  id: number
  persona: PersonaResumen | null
  codigoMuestra: string
  lociStr: string
  haplogrupoY: string | null
  haplogrupoMt: string | null
  esMuestraEscena: boolean
  casoReferencia: string | null
  calidad: string
  tipoMuestra: string | null
  fechaCreacion: string
}

const calidadColor: Record<string, string> = {
  EXCELENTE: 'text-green-400 bg-green-500/20',
  BUENA: 'text-blue-400 bg-blue-500/20',
  ACEPTABLE: 'text-yellow-400 bg-yellow-500/20',
  DEFICIENTE: 'text-orange-400 bg-orange-500/20',
  INUTILIZABLE: 'text-red-400 bg-red-500/20',
}

export default function BiometriaPage() {
  const navigate = useNavigate()
  const [tab, setTab] = useState<'huellas' | 'adn' | 'facial'>('huellas')
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const [showComparador, setShowComparador] = useState(false)
  const [huellaSeleccionada, setHuellaSeleccionada] = useState<HuellaDactilar | null>(null)
  const [adnSeleccionado, setAdnSeleccionado] = useState<PerfilAdn | null>(null)

  const { data: huellas, isLoading: loadingHuellas } = useQuery({
    queryKey: ['huellas', page, search],
    queryFn: async () => {
      const params = new URLSearchParams({ page: page.toString(), size: '10' })
      const endpoint = search
        ? `/biometria/huellas/buscar?q=${encodeURIComponent(search)}&${params}`
        : `/biometria/huellas?${params}`
      const res = await api.get<PageResponse<HuellaDactilar>>(endpoint)
      return res.data
    },
    enabled: tab === 'huellas',
  })

  const { data: adn, isLoading: loadingAdn } = useQuery({
    queryKey: ['adn', page, search],
    queryFn: async () => {
      const params = new URLSearchParams({ page: page.toString(), size: '10' })
      const endpoint = search
        ? `/biometria/adn/buscar?q=${encodeURIComponent(search)}&${params}`
        : `/biometria/adn?${params}`
      const res = await api.get<PageResponse<PerfilAdn>>(endpoint)
      return res.data
    },
    enabled: tab === 'adn',
  })

  const { data: statsHuellas } = useQuery({
    queryKey: ['huellas-stats'],
    queryFn: async () => {
      const res = await api.get<{ total: number; latentes: number }>('/biometria/huellas/estadisticas')
      return res.data
    },
  })

  const { data: statsAdn } = useQuery({
    queryKey: ['adn-stats'],
    queryFn: async () => {
      const res = await api.get<{ total: number; muestrasEscena: number }>('/biometria/adn/estadisticas')
      return res.data
    },
  })

  const handleTabChange = (newTab: 'huellas' | 'adn' | 'facial') => {
    setTab(newTab)
    setPage(0)
    setSearch('')
  }

  // Cargar personas con fotos para comparación facial
  const { data: personasConFoto } = useQuery({
    queryKey: ['personas-con-foto'],
    queryFn: async () => {
      const res = await api.get<PageResponse<{ id: number; nombreCompleto: string; fotoUrl: string }>>('/personas?size=100')
      return res.data.content.filter(p => p.fotoUrl && p.fotoUrl.length > 0).map(p => ({
        id: p.id,
        nombre: p.nombreCompleto,
        fotoUrl: p.fotoUrl
      }))
    },
    enabled: tab === 'facial',
  })

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Biometria</h1>
        <p className="text-intel-text-secondary">
          Gestion de huellas dactilares y perfiles de ADN
        </p>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardContent className="flex items-center gap-4">
            <div className="p-3 rounded-lg bg-intel-accent/20">
              <Fingerprint className="w-8 h-8 text-intel-accent" />
            </div>
            <div>
              <p className="text-2xl font-bold">{statsHuellas?.total || 0}</p>
              <p className="text-sm text-intel-text-secondary">Huellas totales</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-4">
            <div className="p-3 rounded-lg bg-yellow-500/20">
              <Fingerprint className="w-8 h-8 text-yellow-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{statsHuellas?.latentes || 0}</p>
              <p className="text-sm text-intel-text-secondary">Huellas latentes</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-4">
            <div className="p-3 rounded-lg bg-green-500/20">
              <FlaskConical className="w-8 h-8 text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{statsAdn?.total || 0}</p>
              <p className="text-sm text-intel-text-secondary">Perfiles ADN</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-4">
            <div className="p-3 rounded-lg bg-purple-500/20">
              <FlaskConical className="w-8 h-8 text-purple-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{statsAdn?.muestrasEscena || 0}</p>
              <p className="text-sm text-intel-text-secondary">Muestras escena</p>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Tabs */}
      <div className="flex gap-2 border-b border-intel-border">
        <button
          onClick={() => handleTabChange('huellas')}
          className={`flex items-center gap-2 px-4 py-3 border-b-2 transition-colors ${
            tab === 'huellas'
              ? 'border-intel-accent text-intel-accent'
              : 'border-transparent text-intel-text-secondary hover:text-intel-text'
          }`}
        >
          <Fingerprint className="w-5 h-5" />
          Huellas Dactilares
        </button>
        <button
          onClick={() => handleTabChange('adn')}
          className={`flex items-center gap-2 px-4 py-3 border-b-2 transition-colors ${
            tab === 'adn'
              ? 'border-intel-accent text-intel-accent'
              : 'border-transparent text-intel-text-secondary hover:text-intel-text'
          }`}
        >
          <FlaskConical className="w-5 h-5" />
          Perfiles ADN
        </button>
        <button
          onClick={() => handleTabChange('facial')}
          className={`flex items-center gap-2 px-4 py-3 border-b-2 transition-colors ${
            tab === 'facial'
              ? 'border-intel-accent text-intel-accent'
              : 'border-transparent text-intel-text-secondary hover:text-intel-text'
          }`}
        >
          <Camera className="w-5 h-5" />
          Reconocimiento Facial
        </button>
      </div>

      {/* Search - Only for huellas and adn tabs */}
      {tab !== 'facial' && (
        <Card>
          <CardContent className="flex gap-4">
            <div className="flex-1 relative">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-intel-text-secondary" />
              <Input
                placeholder={tab === 'huellas' ? 'Buscar por caso, persona...' : 'Buscar por codigo, persona...'}
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value)
                  setPage(0)
                }}
                className="pl-10"
              />
            </div>
            {tab === 'adn' && (
              <Button variant="secondary" onClick={() => setShowComparador(true)}>
                <Scale className="w-4 h-4 mr-2" />
                Comparar ADN
              </Button>
            )}
            <Button>
              {tab === 'huellas' ? 'Nueva Huella' : 'Nuevo Perfil ADN'}
            </Button>
          </CardContent>
        </Card>
      )}

      {/* Content */}
      {tab === 'huellas' && (
        <div className="space-y-4">
          {loadingHuellas ? (
            <div className="flex justify-center py-12">
              <Spinner size="lg" />
            </div>
          ) : huellas?.content.length === 0 ? (
            <div className="text-center py-12">
              <Fingerprint className="w-12 h-12 mx-auto text-intel-text-secondary mb-4" />
              <p className="text-intel-text-secondary">No se encontraron huellas dactilares</p>
            </div>
          ) : (
            huellas?.content.map((huella) => (
              <Card
                key={huella.id}
                hover
                className="cursor-pointer transition-all hover:border-intel-accent"
                onClick={() => setHuellaSeleccionada(huella)}
              >
                <CardContent className="flex items-center gap-4">
                  <div className={`p-3 rounded-lg ${huella.esLatente ? 'bg-yellow-500/20' : 'bg-intel-accent/20'}`}>
                    <Fingerprint className={`w-6 h-6 ${huella.esLatente ? 'text-yellow-400' : 'text-intel-accent'}`} />
                  </div>

                  <div className="flex-1">
                    <div className="flex items-center gap-3">
                      <span className="font-mono text-sm text-intel-text-secondary">
                        #{huella.id}
                      </span>
                      <span className="font-medium">{huella.tipoHuella?.replace('_', ' ') || 'Sin tipo'}</span>
                      {huella.esLatente && (
                        <span className="px-2 py-0.5 text-xs bg-yellow-500/20 text-yellow-400 rounded">
                          LATENTE
                        </span>
                      )}
                    </div>

                    <div className="flex items-center gap-4 mt-2 text-sm text-intel-text-secondary">
                      <div className="flex items-center gap-1">
                        {huella.persona ? (
                          <>
                            <CheckCircle2 className="w-4 h-4 text-green-400" />
                            <span>{huella.persona.nombreCompleto || `Persona #${huella.persona.id}`}</span>
                          </>
                        ) : (
                          <>
                            <XCircle className="w-4 h-4 text-red-400" />
                            <span>Sin identificar</span>
                          </>
                        )}
                      </div>
                      {huella.casoReferencia && (
                        <span>Caso: {huella.casoReferencia}</span>
                      )}
                      {huella.ubicacionEscena && (
                        <span>Ubicacion: {huella.ubicacionEscena}</span>
                      )}
                    </div>
                  </div>

                  <div className="flex items-center gap-3">
                    <span className={`px-2 py-1 text-xs rounded ${calidadColor[huella.calidad] || 'bg-gray-500/20'}`}>
                      {huella.calidad}
                    </span>
                    <span className="text-xs text-intel-text-secondary">
                      {new Date(huella.fechaCreacion).toLocaleDateString('es-EC')}
                    </span>
                    <Eye className="w-4 h-4 text-intel-text-secondary" />
                  </div>
                </CardContent>
              </Card>
            ))
          )}
        </div>
      )}

      {tab === 'adn' && (
        <div className="space-y-4">
          {loadingAdn ? (
            <div className="flex justify-center py-12">
              <Spinner size="lg" />
            </div>
          ) : adn?.content.length === 0 ? (
            <div className="text-center py-12">
              <FlaskConical className="w-12 h-12 mx-auto text-intel-text-secondary mb-4" />
              <p className="text-intel-text-secondary">No se encontraron perfiles de ADN</p>
            </div>
          ) : (
            adn?.content.map((perfil) => (
              <Card
                key={perfil.id}
                hover
                className="cursor-pointer transition-all hover:border-intel-accent"
                onClick={() => setAdnSeleccionado(perfil)}
              >
                <CardContent className="flex items-center gap-4">
                  <div className={`p-3 rounded-lg ${perfil.esMuestraEscena ? 'bg-purple-500/20' : 'bg-green-500/20'}`}>
                    <FlaskConical className={`w-6 h-6 ${perfil.esMuestraEscena ? 'text-purple-400' : 'text-green-400'}`} />
                  </div>

                  <div className="flex-1">
                    <div className="flex items-center gap-3">
                      <span className="font-mono text-sm">{perfil.codigoMuestra}</span>
                      {perfil.esMuestraEscena && (
                        <span className="px-2 py-0.5 text-xs bg-purple-500/20 text-purple-400 rounded">
                          ESCENA
                        </span>
                      )}
                      {perfil.tipoMuestra && (
                        <span className="text-xs text-intel-text-secondary">({perfil.tipoMuestra})</span>
                      )}
                    </div>

                    <div className="flex items-center gap-4 mt-2 text-sm text-intel-text-secondary">
                      <div className="flex items-center gap-1">
                        {perfil.persona ? (
                          <>
                            <User className="w-4 h-4 text-green-400" />
                            <span>{perfil.persona.nombreCompleto || `Persona #${perfil.persona.id}`}</span>
                          </>
                        ) : (
                          <>
                            <XCircle className="w-4 h-4 text-red-400" />
                            <span>Sin identificar</span>
                          </>
                        )}
                      </div>
                      {perfil.haplogrupoY && <span>Y: {perfil.haplogrupoY}</span>}
                      {perfil.haplogrupoMt && <span>mtDNA: {perfil.haplogrupoMt}</span>}
                      {perfil.casoReferencia && <span>Caso: {perfil.casoReferencia}</span>}
                    </div>

                    <div className="mt-2 font-mono text-xs text-intel-text-secondary truncate max-w-md">
                      STR: {perfil.lociStr}
                    </div>
                  </div>

                  <div className="flex items-center gap-3">
                    <span className={`px-2 py-1 text-xs rounded ${calidadColor[perfil.calidad] || 'bg-gray-500/20'}`}>
                      {perfil.calidad}
                    </span>
                    <span className="text-xs text-intel-text-secondary">
                      {new Date(perfil.fechaCreacion).toLocaleDateString('es-EC')}
                    </span>
                    <Eye className="w-4 h-4 text-intel-text-secondary" />
                  </div>
                </CardContent>
              </Card>
            ))
          )}
        </div>
      )}

      {/* Facial Recognition Tab */}
      {tab === 'facial' && (
        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              <Camera className="w-5 h-5 text-intel-accent" />
              <h3 className="font-semibold">Reconocimiento Facial</h3>
            </div>
            <p className="text-sm text-intel-text-secondary mt-1">
              Captura o sube una imagen para buscar coincidencias en la base de datos de personas
            </p>
          </CardHeader>
          <CardContent>
            <FacialRecognition
              personasParaComparar={personasConFoto || []}
              onMatch={(match) => {
                navigate(`/personas/${match.personaId}`)
              }}
            />
          </CardContent>
        </Card>
      )}

      {/* Pagination */}
      {((tab === 'huellas' && huellas && huellas.totalPages > 1) ||
        (tab === 'adn' && adn && adn.totalPages > 1)) && (
        <div className="flex items-center justify-between">
          <p className="text-sm text-intel-text-secondary">
            Pagina {page + 1} de {tab === 'huellas' ? huellas?.totalPages : adn?.totalPages}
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
              disabled={page >= ((tab === 'huellas' ? huellas?.totalPages : adn?.totalPages) || 1) - 1}
            >
              Siguiente
            </Button>
          </div>
        </div>
      )}

      {/* Modal Comparador ADN */}
      <ComparadorAdnModal
        isOpen={showComparador}
        onClose={() => setShowComparador(false)}
      />

      {/* Modal Detalle Huella */}
      {huellaSeleccionada && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
          <div className="bg-intel-card border border-intel-border rounded-xl w-full max-w-lg overflow-hidden shadow-2xl">
            {/* Header */}
            <div className="flex items-center justify-between p-4 border-b border-intel-border">
              <div className="flex items-center gap-3">
                <div className={`p-3 rounded-lg ${huellaSeleccionada.esLatente ? 'bg-yellow-500/20' : 'bg-intel-accent/20'}`}>
                  <Fingerprint className={`w-6 h-6 ${huellaSeleccionada.esLatente ? 'text-yellow-400' : 'text-intel-accent'}`} />
                </div>
                <div>
                  <h2 className="text-lg font-bold">Huella #{huellaSeleccionada.id}</h2>
                  <p className="text-sm text-intel-text-secondary">
                    {huellaSeleccionada.tipoHuella?.replace('_', ' ') || 'Sin tipo'}
                  </p>
                </div>
              </div>
              <button
                onClick={() => setHuellaSeleccionada(null)}
                className="p-2 rounded-lg hover:bg-intel-panel transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Content */}
            <div className="p-4 space-y-4">
              {/* Estado y Calidad */}
              <div className="flex gap-2">
                {huellaSeleccionada.esLatente && (
                  <span className="px-3 py-1 text-sm bg-yellow-500/20 text-yellow-400 rounded-full">
                    Latente (escena del crimen)
                  </span>
                )}
                <span className={`px-3 py-1 text-sm rounded-full ${calidadColor[huellaSeleccionada.calidad] || 'bg-gray-500/20'}`}>
                  Calidad: {huellaSeleccionada.calidad}
                </span>
              </div>

              {/* Detalles */}
              <div className="grid grid-cols-2 gap-4 text-sm">
                <div>
                  <p className="text-intel-text-secondary">Hash Minutiae</p>
                  <p className="font-mono text-xs truncate">{huellaSeleccionada.hashMinutiae}</p>
                </div>
                <div>
                  <p className="text-intel-text-secondary">Fecha de registro</p>
                  <p>{new Date(huellaSeleccionada.fechaCreacion).toLocaleString('es-EC')}</p>
                </div>
                {huellaSeleccionada.casoReferencia && (
                  <div>
                    <p className="text-intel-text-secondary">Caso referencia</p>
                    <p>{huellaSeleccionada.casoReferencia}</p>
                  </div>
                )}
                {huellaSeleccionada.ubicacionEscena && (
                  <div>
                    <p className="text-intel-text-secondary">Ubicacion escena</p>
                    <p>{huellaSeleccionada.ubicacionEscena}</p>
                  </div>
                )}
              </div>

              {/* Notas */}
              {huellaSeleccionada.notas && (
                <div>
                  <p className="text-intel-text-secondary text-sm mb-1">Notas</p>
                  <p className="text-sm bg-intel-panel p-3 rounded-lg">{huellaSeleccionada.notas}</p>
                </div>
              )}

              {/* Persona asociada */}
              <div className="bg-intel-panel/50 border border-intel-border rounded-lg p-4">
                <p className="text-sm text-intel-text-secondary mb-2">Persona asociada</p>
                {huellaSeleccionada.persona ? (
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <CheckCircle2 className="w-5 h-5 text-green-400" />
                      <div>
                        <p className="font-medium">{huellaSeleccionada.persona.nombreCompleto}</p>
                        {huellaSeleccionada.persona.cedula && (
                          <p className="text-xs text-intel-text-secondary">CI: {huellaSeleccionada.persona.cedula}</p>
                        )}
                      </div>
                    </div>
                    <Button
                      size="sm"
                      onClick={() => {
                        setHuellaSeleccionada(null)
                        navigate(`/personas/${huellaSeleccionada.persona!.id}`)
                      }}
                    >
                      <ExternalLink className="w-4 h-4 mr-1" />
                      Ver perfil
                    </Button>
                  </div>
                ) : (
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2 text-intel-text-secondary">
                      <XCircle className="w-5 h-5 text-red-400" />
                      <span>Sin persona identificada</span>
                    </div>
                    <Button size="sm" variant="secondary">
                      <Link2 className="w-4 h-4 mr-1" />
                      Vincular persona
                    </Button>
                  </div>
                )}
              </div>
            </div>

            {/* Acciones */}
            <div className="flex gap-2 p-4 border-t border-intel-border bg-intel-panel/30">
              <Button
                variant="secondary"
                className="flex-1"
                onClick={() => {
                  // TODO: Implementar comparación de huellas
                  alert('Funcionalidad de comparacion de huellas en desarrollo')
                }}
              >
                <Copy className="w-4 h-4 mr-2" />
                Comparar con BD
              </Button>
              <Button variant="secondary" onClick={() => setHuellaSeleccionada(null)}>
                Cerrar
              </Button>
            </div>
          </div>
        </div>
      )}

      {/* Modal Detalle ADN */}
      {adnSeleccionado && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
          <div className="bg-intel-card border border-intel-border rounded-xl w-full max-w-2xl overflow-hidden shadow-2xl">
            {/* Header */}
            <div className="flex items-center justify-between p-4 border-b border-intel-border">
              <div className="flex items-center gap-3">
                <div className={`p-3 rounded-lg ${adnSeleccionado.esMuestraEscena ? 'bg-purple-500/20' : 'bg-green-500/20'}`}>
                  <FlaskConical className={`w-6 h-6 ${adnSeleccionado.esMuestraEscena ? 'text-purple-400' : 'text-green-400'}`} />
                </div>
                <div>
                  <h2 className="text-lg font-bold">{adnSeleccionado.codigoMuestra}</h2>
                  <p className="text-sm text-intel-text-secondary">
                    Perfil de ADN {adnSeleccionado.tipoMuestra && `- ${adnSeleccionado.tipoMuestra}`}
                  </p>
                </div>
              </div>
              <button
                onClick={() => setAdnSeleccionado(null)}
                className="p-2 rounded-lg hover:bg-intel-panel transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Content */}
            <div className="p-4 space-y-4 max-h-[60vh] overflow-y-auto">
              {/* Estado */}
              <div className="flex gap-2 flex-wrap">
                {adnSeleccionado.esMuestraEscena && (
                  <span className="px-3 py-1 text-sm bg-purple-500/20 text-purple-400 rounded-full">
                    Muestra de escena
                  </span>
                )}
                <span className={`px-3 py-1 text-sm rounded-full ${calidadColor[adnSeleccionado.calidad] || 'bg-gray-500/20'}`}>
                  Calidad: {adnSeleccionado.calidad}
                </span>
                {adnSeleccionado.tipoMuestra && (
                  <span className="px-3 py-1 text-sm bg-blue-500/20 text-blue-400 rounded-full">
                    {adnSeleccionado.tipoMuestra}
                  </span>
                )}
              </div>

              {/* Loci STR */}
              <div>
                <p className="text-intel-text-secondary text-sm mb-2">Marcadores STR (Loci)</p>
                <div className="bg-intel-panel p-3 rounded-lg font-mono text-xs break-all">
                  {adnSeleccionado.lociStr || 'No disponible'}
                </div>
              </div>

              {/* Haplogrupos */}
              {(adnSeleccionado.haplogrupoY || adnSeleccionado.haplogrupoMt) && (
                <div className="grid grid-cols-2 gap-4">
                  {adnSeleccionado.haplogrupoY && (
                    <div>
                      <p className="text-intel-text-secondary text-sm">Haplogrupo Y (paterno)</p>
                      <p className="font-medium">{adnSeleccionado.haplogrupoY}</p>
                    </div>
                  )}
                  {adnSeleccionado.haplogrupoMt && (
                    <div>
                      <p className="text-intel-text-secondary text-sm">Haplogrupo mtDNA (materno)</p>
                      <p className="font-medium">{adnSeleccionado.haplogrupoMt}</p>
                    </div>
                  )}
                </div>
              )}

              {/* Detalles */}
              <div className="grid grid-cols-2 gap-4 text-sm">
                <div>
                  <p className="text-intel-text-secondary">Fecha de registro</p>
                  <p>{new Date(adnSeleccionado.fechaCreacion).toLocaleString('es-EC')}</p>
                </div>
                {adnSeleccionado.casoReferencia && (
                  <div>
                    <p className="text-intel-text-secondary">Caso referencia</p>
                    <p>{adnSeleccionado.casoReferencia}</p>
                  </div>
                )}
              </div>

              {/* Persona asociada */}
              <div className="bg-intel-panel/50 border border-intel-border rounded-lg p-4">
                <p className="text-sm text-intel-text-secondary mb-2">Persona asociada</p>
                {adnSeleccionado.persona ? (
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <CheckCircle2 className="w-5 h-5 text-green-400" />
                      <div>
                        <p className="font-medium">{adnSeleccionado.persona.nombreCompleto}</p>
                        {adnSeleccionado.persona.cedula && (
                          <p className="text-xs text-intel-text-secondary">CI: {adnSeleccionado.persona.cedula}</p>
                        )}
                      </div>
                    </div>
                    <Button
                      size="sm"
                      onClick={() => {
                        setAdnSeleccionado(null)
                        navigate(`/personas/${adnSeleccionado.persona!.id}`)
                      }}
                    >
                      <ExternalLink className="w-4 h-4 mr-1" />
                      Ver perfil
                    </Button>
                  </div>
                ) : (
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2 text-intel-text-secondary">
                      <XCircle className="w-5 h-5 text-red-400" />
                      <span>Sin persona identificada</span>
                    </div>
                    <Button size="sm" variant="secondary">
                      <Link2 className="w-4 h-4 mr-1" />
                      Vincular persona
                    </Button>
                  </div>
                )}
              </div>
            </div>

            {/* Acciones */}
            <div className="flex gap-2 p-4 border-t border-intel-border bg-intel-panel/30">
              <Button
                variant="secondary"
                className="flex-1"
                onClick={() => {
                  setAdnSeleccionado(null)
                  setShowComparador(true)
                }}
              >
                <Scale className="w-4 h-4 mr-2" />
                Comparar con BD
              </Button>
              <Button variant="secondary" onClick={() => setAdnSeleccionado(null)}>
                Cerrar
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
