import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import {
  HiOutlineUsers,
  HiOutlineOfficeBuilding,
  HiOutlineTruck,
  HiOutlineFolder,
  HiOutlineDocumentText,
  HiOutlineExclamation,
} from 'react-icons/hi'
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import { LoadingScreen } from '@/components/ui/Spinner'
import { RiesgoBadge } from '@/components/ui/Badge'
import type { Persona, Caso, NivelRiesgo } from '@/types'

interface DashboardStats {
  totalPersonas: number
  totalEmpresas: number
  totalVehiculos: number
  totalCasos: number
  totalInvestigaciones: number
  personasAltoRiesgo: number
  casosActivos: number
}

const COLORS = {
  BAJO: '#10b981',
  MEDIO: '#f59e0b',
  ALTO: '#ef4444',
  CRITICO: '#dc2626',
}

export default function DashboardPage() {
  const navigate = useNavigate()

  // Fetch stats from multiple endpoints
  const { data: personas, isLoading: loadingPersonas } = useQuery({
    queryKey: ['personas-dashboard'],
    queryFn: async () => {
      const res = await api.get<{ content: Persona[] }>('/personas?size=100')
      return res.data.content
    },
  })

  const { data: casos, isLoading: loadingCasos } = useQuery({
    queryKey: ['casos-dashboard'],
    queryFn: async () => {
      const res = await api.get<{ content: Caso[] }>('/casos?size=100')
      return res.data.content
    },
  })

  const { data: empresas } = useQuery({
    queryKey: ['empresas-count'],
    queryFn: async () => {
      const res = await api.get<{ content: unknown[] }>('/empresas?size=1')
      return res.data
    },
  })

  const { data: vehiculos } = useQuery({
    queryKey: ['vehiculos-count'],
    queryFn: async () => {
      const res = await api.get<{ content: unknown[] }>('/vehiculos?size=1')
      return res.data
    },
  })

  const isLoading = loadingPersonas || loadingCasos

  if (isLoading) {
    return <LoadingScreen message="Cargando dashboard..." />
  }

  // Calculate stats
  const stats: DashboardStats = {
    totalPersonas: personas?.length || 0,
    totalEmpresas: (empresas as { totalElements?: number })?.totalElements || 0,
    totalVehiculos: (vehiculos as { totalElements?: number })?.totalElements || 0,
    totalCasos: casos?.length || 0,
    totalInvestigaciones: 0,
    personasAltoRiesgo: personas?.filter((p) => p.nivelRiesgo === 'ALTO' || p.nivelRiesgo === 'CRITICO').length || 0,
    casosActivos: casos?.filter((c) => c.estado === 'ACTIVO' || c.estado === 'EN_INVESTIGACION').length || 0,
  }

  // Data for charts
  const riesgoData = [
    { name: 'Bajo', value: personas?.filter((p) => p.nivelRiesgo === 'BAJO').length || 0, color: COLORS.BAJO },
    { name: 'Medio', value: personas?.filter((p) => p.nivelRiesgo === 'MEDIO').length || 0, color: COLORS.MEDIO },
    { name: 'Alto', value: personas?.filter((p) => p.nivelRiesgo === 'ALTO').length || 0, color: COLORS.ALTO },
    { name: 'Critico', value: personas?.filter((p) => p.nivelRiesgo === 'CRITICO').length || 0, color: COLORS.CRITICO },
  ]

  const casosEstadoData = [
    { name: 'Activo', value: casos?.filter((c) => c.estado === 'ACTIVO').length || 0 },
    { name: 'En Inv.', value: casos?.filter((c) => c.estado === 'EN_INVESTIGACION').length || 0 },
    { name: 'Resuelto', value: casos?.filter((c) => c.estado === 'RESUELTO').length || 0 },
    { name: 'Archivado', value: casos?.filter((c) => c.estado === 'ARCHIVADO').length || 0 },
  ]

  // Recent high risk personas
  const personasAltoRiesgo = personas
    ?.filter((p) => p.nivelRiesgo === 'ALTO' || p.nivelRiesgo === 'CRITICO')
    .slice(0, 5)

  const statCards = [
    { label: 'Total Personas', value: stats.totalPersonas, icon: HiOutlineUsers, color: 'text-blue-400' },
    { label: 'Total Empresas', value: stats.totalEmpresas, icon: HiOutlineOfficeBuilding, color: 'text-green-400' },
    { label: 'Total Vehiculos', value: stats.totalVehiculos, icon: HiOutlineTruck, color: 'text-yellow-400' },
    { label: 'Total Casos', value: stats.totalCasos, icon: HiOutlineFolder, color: 'text-purple-400' },
    { label: 'Casos Activos', value: stats.casosActivos, icon: HiOutlineDocumentText, color: 'text-cyan-400' },
    { label: 'Alto Riesgo', value: stats.personasAltoRiesgo, icon: HiOutlineExclamation, color: 'text-red-400' },
  ]

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Dashboard</h1>
          <p className="text-intel-text-secondary">Resumen general del sistema</p>
        </div>
      </div>

      {/* Stats cards */}
      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
        {statCards.map((stat) => (
          <Card key={stat.label} className="p-4">
            <div className="flex items-center gap-3">
              <div className={`p-2 rounded-lg bg-intel-panel ${stat.color}`}>
                <stat.icon className="w-5 h-5" />
              </div>
              <div>
                <p className="text-2xl font-bold">{stat.value}</p>
                <p className="text-xs text-intel-text-secondary">{stat.label}</p>
              </div>
            </div>
          </Card>
        ))}
      </div>

      {/* Charts row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Risk distribution pie chart */}
        <Card>
          <CardHeader>
            <h3 className="font-semibold">Distribucion por Nivel de Riesgo</h3>
          </CardHeader>
          <CardContent>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={riesgoData}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={80}
                    paddingAngle={5}
                    dataKey="value"
                  >
                    {riesgoData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#1f2937',
                      border: '1px solid #374151',
                      borderRadius: '8px',
                    }}
                  />
                </PieChart>
              </ResponsiveContainer>
            </div>
            <div className="flex justify-center gap-4 mt-4">
              {riesgoData.map((item) => (
                <div key={item.name} className="flex items-center gap-2">
                  <div className="w-3 h-3 rounded-full" style={{ backgroundColor: item.color }} />
                  <span className="text-sm text-intel-text-secondary">
                    {item.name} ({item.value})
                  </span>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>

        {/* Cases by status bar chart */}
        <Card>
          <CardHeader>
            <h3 className="font-semibold">Casos por Estado</h3>
          </CardHeader>
          <CardContent>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={casosEstadoData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#374151" />
                  <XAxis dataKey="name" stroke="#9ca3af" fontSize={12} />
                  <YAxis stroke="#9ca3af" fontSize={12} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#1f2937',
                      border: '1px solid #374151',
                      borderRadius: '8px',
                    }}
                  />
                  <Bar dataKey="value" fill="#3b82f6" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* High risk personas table */}
      <Card>
        <CardHeader className="flex items-center justify-between">
          <h3 className="font-semibold">Personas de Alto Riesgo</h3>
          <button
            onClick={() => navigate('/personas')}
            className="text-sm text-intel-accent hover:underline"
          >
            Ver todas
          </button>
        </CardHeader>
        <CardContent className="p-0">
          <table className="w-full">
            <thead>
              <tr className="border-b border-intel-border">
                <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                  Nombre
                </th>
                <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                  Cedula
                </th>
                <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                  Riesgo
                </th>
                <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                  Estado
                </th>
              </tr>
            </thead>
            <tbody>
              {personasAltoRiesgo?.map((persona) => (
                <tr
                  key={persona.id}
                  className="border-b border-intel-border hover:bg-intel-panel cursor-pointer transition-colors"
                  onClick={() => navigate(`/personas/${persona.id}`)}
                >
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-3">
                      <div className="w-8 h-8 rounded-full bg-red-500/20 flex items-center justify-center text-red-400 font-semibold">
                        {persona.nombres?.charAt(0)}
                      </div>
                      <span className="font-medium">{persona.nombreCompleto}</span>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-intel-text-secondary">{persona.cedula || '-'}</td>
                  <td className="px-4 py-3">
                    <RiesgoBadge nivel={persona.nivelRiesgo as NivelRiesgo} />
                  </td>
                  <td className="px-4 py-3 text-intel-text-secondary">{persona.estado}</td>
                </tr>
              ))}
              {(!personasAltoRiesgo || personasAltoRiesgo.length === 0) && (
                <tr>
                  <td colSpan={4} className="px-4 py-8 text-center text-intel-text-secondary">
                    No hay personas de alto riesgo registradas
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </CardContent>
      </Card>
    </div>
  )
}
