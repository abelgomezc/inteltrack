import { useEffect, useRef, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import cytoscape, { Core } from 'cytoscape'
import {
  HiArrowLeft,
  HiZoomIn,
  HiZoomOut,
  HiRefresh,
  HiDownload,
} from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import { LoadingScreen } from '@/components/ui/Spinner'
import { RiesgoBadge } from '@/components/ui/Badge'
import type { DatosGrafo, NodoGrafo, NivelRiesgo } from '@/types'

// Color mapping for node types
const nodeColors: Record<string, string> = {
  PERSONA: '#3b82f6',
  EMPRESA: '#10b981',
  VEHICULO: '#f59e0b',
  PROPIEDAD: '#8b5cf6',
  CASO: '#ef4444',
}

// Color mapping for risk levels
const riskColors: Record<NivelRiesgo, string> = {
  BAJO: '#10b981',
  MEDIO: '#f59e0b',
  ALTO: '#ef4444',
  CRITICO: '#dc2626',
}

export default function GrafoPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const containerRef = useRef<HTMLDivElement>(null)
  const cyRef = useRef<Core | null>(null)
  const [selectedNode, setSelectedNode] = useState<NodoGrafo | null>(null)
  const [filterType, setFilterType] = useState<string>('all')

  const { data, isLoading, error } = useQuery({
    queryKey: ['grafo', id],
    queryFn: async () => {
      const res = await api.get<DatosGrafo>(`/grafo/persona/${id}`)
      return res.data
    },
    enabled: !!id,
  })

  useEffect(() => {
    if (!containerRef.current || !data) return

    // Initialize cytoscape
    const cy = cytoscape({
      container: containerRef.current,
      style: [
        {
          selector: 'node',
          style: {
            'background-color': 'data(color)',
            'label': 'data(label)',
            'color': '#f9fafb',
            'text-valign': 'bottom',
            'text-margin-y': 8,
            'font-size': 11,
            'font-weight': 'bold',
            'text-outline-color': '#0a0f1e',
            'text-outline-width': 2,
            'width': 50,
            'height': 50,
            'border-width': 3,
            'border-color': '#374151',
          },
        },
        {
          // Nodos con foto
          selector: 'node[fotoUrl]',
          style: {
            'background-image': 'data(fotoUrl)',
            'background-fit': 'cover',
            'background-clip': 'node',
          },
        },
        {
          // Nodo central (persona principal)
          selector: 'node[?esCentral]',
          style: {
            'width': 70,
            'height': 70,
            'border-width': 4,
            'border-color': '#3b82f6',
            'font-size': 13,
          },
        },
        {
          selector: 'node:selected',
          style: {
            'border-width': 4,
            'border-color': '#3b82f6',
          },
        },
        {
          selector: 'node[?highlight]',
          style: {
            'border-width': 4,
            'border-color': '#ef4444',
          },
        },
        {
          selector: 'edge',
          style: {
            'width': 2,
            'line-color': '#4b5563',
            'target-arrow-color': '#4b5563',
            'target-arrow-shape': 'triangle',
            'curve-style': 'bezier',
            'label': 'data(label)',
            'font-size': 8,
            'color': '#9ca3af',
            'text-rotation': 'autorotate',
          },
        },
        {
          selector: 'edge:selected',
          style: {
            'line-color': '#3b82f6',
            'target-arrow-color': '#3b82f6',
          },
        },
      ],
      layout: {
        name: 'cose',
        animate: true,
        animationDuration: 500,
        nodeRepulsion: () => 8000,
        idealEdgeLength: () => 100,
        gravity: 0.25,
      },
    })

    // Add nodes
    data.nodos.forEach((nodo) => {
      const nodeData: Record<string, unknown> = {
        ...nodo,
        id: nodo.id,
        label: nodo.label,
        color: nodo.nivelRiesgo ? riskColors[nodo.nivelRiesgo as NivelRiesgo] : nodeColors[nodo.tipo],
        type: nodo.tipo,
      }
      // Solo agregar fotoUrl si existe y es válido (evita error de Cytoscape)
      if (nodo.fotoUrl && nodo.fotoUrl.length > 0) {
        nodeData.fotoUrl = nodo.fotoUrl
      }
      cy.add({
        group: 'nodes',
        data: nodeData,
      })
    })

    // Add edges
    data.enlaces.forEach((enlace) => {
      cy.add({
        group: 'edges',
        data: {
          ...enlace,
          id: enlace.id,
          source: enlace.source,
          target: enlace.target,
          label: enlace.tipoRelacion?.replace('_', ' ') || 'RELACION',
        },
      })
    })

    // Run layout
    cy.layout({ name: 'cose' }).run()

    // Event handlers
    cy.on('tap', 'node', (evt) => {
      const node = evt.target
      const nodeData = node.data() as NodoGrafo
      setSelectedNode(nodeData)
    })

    cy.on('tap', (evt) => {
      if (evt.target === cy) {
        setSelectedNode(null)
      }
    })

    cyRef.current = cy

    return () => {
      cy.destroy()
    }
  }, [data])

  // Filter nodes by type
  useEffect(() => {
    if (!cyRef.current) return

    if (filterType === 'all') {
      cyRef.current.nodes().show()
      cyRef.current.edges().show()
    } else {
      cyRef.current.nodes().forEach((node) => {
        if (node.data('type') === filterType) {
          node.show()
        } else {
          node.hide()
        }
      })
      cyRef.current.edges().forEach((edge) => {
        const sourceVisible = !cyRef.current!.getElementById(edge.data('source')).hidden()
        const targetVisible = !cyRef.current!.getElementById(edge.data('target')).hidden()
        if (sourceVisible && targetVisible) {
          edge.show()
        } else {
          edge.hide()
        }
      })
    }
  }, [filterType])

  const handleZoomIn = () => {
    if (cyRef.current) {
      cyRef.current.zoom(cyRef.current.zoom() * 1.2)
    }
  }

  const handleZoomOut = () => {
    if (cyRef.current) {
      cyRef.current.zoom(cyRef.current.zoom() * 0.8)
    }
  }

  const handleReset = () => {
    if (cyRef.current) {
      cyRef.current.fit()
      cyRef.current.center()
    }
  }

  const handleExport = () => {
    if (cyRef.current) {
      const png = cyRef.current.png({ bg: '#0a0f1e', scale: 2 })
      const link = document.createElement('a')
      link.href = png
      link.download = `grafo-${id}.png`
      link.click()
    }
  }

  if (isLoading) {
    return <LoadingScreen message="Cargando grafo de relaciones..." />
  }

  if (error || !data) {
    return (
      <div className="text-center py-12">
        <p className="text-red-400">Error al cargar grafo</p>
        <Button variant="secondary" onClick={() => navigate(-1)} className="mt-4">
          Volver
        </Button>
      </div>
    )
  }

  return (
    <div className="h-full flex flex-col gap-4">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Button variant="ghost" onClick={() => navigate(-1)}>
            <HiArrowLeft className="w-5 h-5" />
          </Button>
          <div>
            <h1 className="text-2xl font-bold">Grafo de Relaciones</h1>
            <p className="text-intel-text-secondary">
              {data.nodos.length} nodos, {data.enlaces.length} relaciones
            </p>
          </div>
        </div>

        {/* Toolbar */}
        <div className="flex items-center gap-2">
          <select
            value={filterType}
            onChange={(e) => setFilterType(e.target.value)}
            className="px-3 py-2 bg-intel-card border border-intel-border rounded-lg text-sm"
          >
            <option value="all">Todos los tipos</option>
            <option value="PERSONA">Personas</option>
            <option value="EMPRESA">Empresas</option>
            <option value="VEHICULO">Vehiculos</option>
            <option value="PROPIEDAD">Propiedades</option>
          </select>
          <Button variant="secondary" size="sm" onClick={handleZoomIn}>
            <HiZoomIn className="w-4 h-4" />
          </Button>
          <Button variant="secondary" size="sm" onClick={handleZoomOut}>
            <HiZoomOut className="w-4 h-4" />
          </Button>
          <Button variant="secondary" size="sm" onClick={handleReset}>
            <HiRefresh className="w-4 h-4" />
          </Button>
          <Button variant="secondary" size="sm" onClick={handleExport}>
            <HiDownload className="w-4 h-4" />
          </Button>
        </div>
      </div>

      <div className="flex-1 flex gap-4 min-h-0">
        {/* Graph container */}
        <div className="flex-1 bg-intel-panel border border-intel-border rounded-lg overflow-hidden">
          <div ref={containerRef} className="w-full h-full" />
        </div>

        {/* Sidebar - Node details */}
        <div className="w-80 flex flex-col gap-4">
          {/* Legend */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold text-sm">Leyenda</h3>
            </CardHeader>
            <CardContent className="space-y-2">
              {Object.entries(nodeColors).map(([type, color]) => (
                <div key={type} className="flex items-center gap-2">
                  <div className="w-4 h-4 rounded-full" style={{ backgroundColor: color }} />
                  <span className="text-sm">{type}</span>
                </div>
              ))}
            </CardContent>
          </Card>

          {/* Selected node details */}
          {selectedNode ? (
            <Card className="flex-1 overflow-auto">
              <CardHeader>
                <h3 className="font-semibold">Detalle del Nodo</h3>
              </CardHeader>
              <CardContent className="space-y-3">
                {/* Foto si existe */}
                {selectedNode.fotoUrl && (
                  <div className="flex justify-center">
                    <img
                      src={selectedNode.fotoUrl}
                      alt={selectedNode.label}
                      className="w-24 h-24 rounded-full object-cover border-2 border-intel-border"
                    />
                  </div>
                )}
                <div>
                  <p className="text-xs text-intel-text-secondary">Tipo</p>
                  <p className="font-medium">{selectedNode.tipo}</p>
                </div>
                <div>
                  <p className="text-xs text-intel-text-secondary">Nombre</p>
                  <p className="font-medium text-lg">{selectedNode.label}</p>
                </div>
                {selectedNode.nivelRiesgo && (
                  <div>
                    <p className="text-xs text-intel-text-secondary mb-1">Nivel de Riesgo</p>
                    <RiesgoBadge nivel={selectedNode.nivelRiesgo as NivelRiesgo} />
                  </div>
                )}
                {selectedNode.puntuacionRiesgo !== undefined && (
                  <div>
                    <p className="text-xs text-intel-text-secondary">Puntuación Riesgo</p>
                    <p className="font-medium">{selectedNode.puntuacionRiesgo}/100</p>
                  </div>
                )}

                {/* Datos adicionales de la persona */}
                {selectedNode.datos && (() => {
                  const datos = selectedNode.datos as {
                    cedula?: string
                    alias?: string
                    ocupacion?: string
                    ciudad?: string
                    tieneAntecedentes?: boolean
                    esBuscado?: boolean
                  }
                  return (
                    <div className="pt-2 border-t border-intel-border space-y-2">
                      {datos.cedula && (
                        <div>
                          <p className="text-xs text-intel-text-secondary">Cédula</p>
                          <p className="font-medium">{datos.cedula}</p>
                        </div>
                      )}
                      {datos.alias && (
                        <div>
                          <p className="text-xs text-intel-text-secondary">Alias</p>
                          <p className="font-medium text-yellow-400">{datos.alias}</p>
                        </div>
                      )}
                      {datos.ocupacion && (
                        <div>
                          <p className="text-xs text-intel-text-secondary">Ocupación</p>
                          <p className="font-medium">{datos.ocupacion}</p>
                        </div>
                      )}
                      {datos.ciudad && (
                        <div>
                          <p className="text-xs text-intel-text-secondary">Ciudad</p>
                          <p className="font-medium">{datos.ciudad}</p>
                        </div>
                      )}
                      {datos.tieneAntecedentes && (
                        <div className="flex items-center gap-2">
                          <span className="text-xs bg-red-500/20 text-red-400 px-2 py-0.5 rounded border border-red-500/30">
                            Con Antecedentes
                          </span>
                        </div>
                      )}
                      {datos.esBuscado && (
                        <div className="flex items-center gap-2">
                          <span className="text-xs bg-red-600/30 text-red-300 px-2 py-0.5 rounded border border-red-500/50 animate-pulse">
                            ⚠ BUSCADO
                          </span>
                        </div>
                      )}
                    </div>
                  )
                })()}

                {selectedNode.tipo === 'PERSONA' && (
                  <Button
                    variant="secondary"
                    size="sm"
                    className="w-full mt-4"
                    onClick={() => navigate(`/personas/${selectedNode.id.replace('persona-', '')}`)}
                  >
                    Ver Perfil Completo
                  </Button>
                )}
              </CardContent>
            </Card>
          ) : (
            <Card className="flex-1">
              <CardContent className="h-full flex items-center justify-center text-intel-text-secondary">
                <p className="text-sm text-center">
                  Selecciona un nodo para ver sus detalles
                </p>
              </CardContent>
            </Card>
          )}
        </div>
      </div>
    </div>
  )
}
