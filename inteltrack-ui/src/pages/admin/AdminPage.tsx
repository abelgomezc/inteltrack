import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import {
  Users,
  Plus,
  Pencil,
  Trash2,
  ShieldCheck,
  Settings,
  Database,
  RefreshCw,
  Search,
  UserCog,
  Activity,
  HardDrive,
  CheckCircle2,
} from 'lucide-react'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import Modal from '@/components/ui/Modal'
import { LoadingScreen, Spinner } from '@/components/ui/Spinner'
import Badge from '@/components/ui/Badge'
import type { Usuario } from '@/types'

interface SystemStats {
  totalUsuarios: number
  totalPersonas: number
  totalEmpresas: number
  totalCasos: number
  ultimaActualizacion: string
}

const rolOpciones = [
  { value: 'ADMINISTRADOR', label: 'Administrador' },
  { value: 'SUPERVISOR', label: 'Supervisor' },
  { value: 'ANALISTA', label: 'Analista' },
]

export default function AdminPage() {
  const queryClient = useQueryClient()
  const [activeTab, setActiveTab] = useState<'usuarios' | 'sistema'>('usuarios')
  const [showModal, setShowModal] = useState(false)
  const [editingUser, setEditingUser] = useState<Usuario | null>(null)
  const [formData, setFormData] = useState({
    nombreUsuario: '',
    nombreCompleto: '',
    correo: '',
    contrasena: '',
    rol: 'ANALISTA',
  })

  // Fetch users
  const { data: usuarios, isLoading } = useQuery({
    queryKey: ['admin-usuarios'],
    queryFn: async () => {
      const res = await api.get<Usuario[]>('/admin/usuarios')
      return res.data
    },
  })

  // Fetch system stats from API
  const { data: stats, isLoading: loadingStats } = useQuery({
    queryKey: ['admin-stats'],
    queryFn: async () => {
      const res = await api.get<SystemStats>('/admin/stats')
      return res.data
    },
  })

  // Create user mutation
  const createUserMutation = useMutation({
    mutationFn: async (data: typeof formData) => {
      const res = await api.post('/admin/usuarios', data)
      return res.data
    },
    onSuccess: () => {
      toast.success('Usuario creado correctamente')
      queryClient.invalidateQueries({ queryKey: ['admin-usuarios'] })
      queryClient.invalidateQueries({ queryKey: ['admin-stats'] })
      setShowModal(false)
      resetForm()
    },
    onError: () => {
      toast.error('Error al crear usuario')
    },
  })

  // Update user mutation
  const updateUserMutation = useMutation({
    mutationFn: async ({ id, data }: { id: number; data: Partial<typeof formData> }) => {
      const res = await api.put(`/admin/usuarios/${id}`, data)
      return res.data
    },
    onSuccess: () => {
      toast.success('Usuario actualizado correctamente')
      queryClient.invalidateQueries({ queryKey: ['admin-usuarios'] })
      setShowModal(false)
      setEditingUser(null)
      resetForm()
    },
    onError: () => {
      toast.error('Error al actualizar usuario')
    },
  })

  // Delete user mutation
  const deleteUserMutation = useMutation({
    mutationFn: async (id: number) => {
      await api.delete(`/admin/usuarios/${id}`)
    },
    onSuccess: () => {
      toast.success('Usuario desactivado correctamente')
      queryClient.invalidateQueries({ queryKey: ['admin-usuarios'] })
      queryClient.invalidateQueries({ queryKey: ['admin-stats'] })
    },
    onError: () => {
      toast.error('Error al eliminar usuario')
    },
  })

  // System actions mutations
  const limpiarCacheMutation = useMutation({
    mutationFn: async () => {
      const res = await api.post<{ mensaje: string }>('/admin/cache/limpiar')
      return res.data
    },
    onSuccess: (data) => {
      toast.success(data.mensaje)
    },
    onError: () => {
      toast.error('Error al limpiar cache')
    },
  })

  const backupMutation = useMutation({
    mutationFn: async () => {
      const res = await api.post<{ mensaje: string; archivo: string }>('/admin/backup')
      return res.data
    },
    onSuccess: (data) => {
      toast.success(`${data.mensaje}\nArchivo: ${data.archivo}`)
    },
    onError: () => {
      toast.error('Error al crear respaldo')
    },
  })

  const reindexarMutation = useMutation({
    mutationFn: async () => {
      const res = await api.post<{ mensaje: string; registrosIndexados: string }>('/admin/reindexar')
      return res.data
    },
    onSuccess: (data) => {
      toast.success(`${data.mensaje}\nRegistros: ${data.registrosIndexados}`)
    },
    onError: () => {
      toast.error('Error al reindexar')
    },
  })

  const resetForm = () => {
    setFormData({
      nombreUsuario: '',
      nombreCompleto: '',
      correo: '',
      contrasena: '',
      rol: 'ANALISTA',
    })
  }

  const handleOpenModal = (user?: Usuario) => {
    if (user) {
      setEditingUser(user)
      setFormData({
        nombreUsuario: user.nombreUsuario,
        nombreCompleto: user.nombreCompleto,
        correo: user.correo,
        contrasena: '',
        rol: user.rol,
      })
    } else {
      setEditingUser(null)
      resetForm()
    }
    setShowModal(true)
  }

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (editingUser) {
      const updateData = { ...formData }
      if (!updateData.contrasena) {
        delete (updateData as Partial<typeof formData>).contrasena
      }
      updateUserMutation.mutate({ id: editingUser.id, data: updateData })
    } else {
      createUserMutation.mutate(formData)
    }
  }

  const handleDelete = (id: number) => {
    if (confirm('¿Esta seguro de desactivar este usuario?')) {
      deleteUserMutation.mutate(id)
    }
  }

  if (isLoading) {
    return <LoadingScreen message="Cargando panel de administracion..." />
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2">
            <UserCog className="w-7 h-7 text-intel-accent" />
            Administracion
          </h1>
          <p className="text-intel-text-secondary">Gestion de usuarios y configuracion del sistema</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex gap-2 border-b border-intel-border pb-2">
        <button
          className={`flex items-center gap-2 px-4 py-2 rounded-t-lg font-medium transition-colors ${
            activeTab === 'usuarios'
              ? 'bg-intel-card text-intel-accent border-b-2 border-intel-accent'
              : 'text-intel-text-secondary hover:text-intel-text'
          }`}
          onClick={() => setActiveTab('usuarios')}
        >
          <Users className="w-4 h-4" />
          Usuarios
        </button>
        <button
          className={`flex items-center gap-2 px-4 py-2 rounded-t-lg font-medium transition-colors ${
            activeTab === 'sistema'
              ? 'bg-intel-card text-intel-accent border-b-2 border-intel-accent'
              : 'text-intel-text-secondary hover:text-intel-text'
          }`}
          onClick={() => setActiveTab('sistema')}
        >
          <Settings className="w-4 h-4" />
          Sistema
        </button>
      </div>

      {/* Users tab */}
      {activeTab === 'usuarios' && (
        <div className="space-y-4">
          <div className="flex justify-end">
            <Button onClick={() => handleOpenModal()}>
              <Plus className="w-4 h-4 mr-2" />
              Nuevo Usuario
            </Button>
          </div>

          <Card>
            <CardContent className="p-0">
              <table className="w-full">
                <thead>
                  <tr className="border-b border-intel-border bg-intel-panel">
                    <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                      Usuario
                    </th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                      Nombre
                    </th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                      Correo
                    </th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                      Rol
                    </th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-intel-text-secondary uppercase">
                      Estado
                    </th>
                    <th className="px-4 py-3 text-right text-xs font-semibold text-intel-text-secondary uppercase">
                      Acciones
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {usuarios?.map((user) => (
                    <tr key={user.id} className="border-b border-intel-border hover:bg-intel-panel">
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2">
                          <div className="w-8 h-8 rounded-full bg-intel-accent/20 flex items-center justify-center">
                            <ShieldCheck className="w-4 h-4 text-intel-accent" />
                          </div>
                          <span className="font-medium">{user.nombreUsuario}</span>
                        </div>
                      </td>
                      <td className="px-4 py-3">{user.nombreCompleto}</td>
                      <td className="px-4 py-3 text-intel-text-secondary">{user.correo}</td>
                      <td className="px-4 py-3">
                        <Badge
                          variant={
                            user.rol === 'ADMINISTRADOR'
                              ? 'danger'
                              : user.rol === 'SUPERVISOR'
                              ? 'warning'
                              : 'info'
                          }
                        >
                          {user.rol}
                        </Badge>
                      </td>
                      <td className="px-4 py-3">
                        <Badge variant={user.esActivo !== false ? 'success' : 'default'}>
                          {user.esActivo !== false ? 'Activo' : 'Inactivo'}
                        </Badge>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="flex items-center justify-end gap-2">
                          <Button variant="ghost" size="sm" onClick={() => handleOpenModal(user)}>
                            <Pencil className="w-4 h-4" />
                          </Button>
                          <Button
                            variant="ghost"
                            size="sm"
                            onClick={() => handleDelete(user.id)}
                            className="text-red-400 hover:text-red-300"
                          >
                            <Trash2 className="w-4 h-4" />
                          </Button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </CardContent>
          </Card>
        </div>
      )}

      {/* System tab */}
      {activeTab === 'sistema' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {/* Stats */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold flex items-center gap-2">
                <Database className="w-5 h-5 text-intel-accent" />
                Estadisticas del Sistema
              </h3>
            </CardHeader>
            <CardContent className="space-y-4">
              {loadingStats ? (
                <div className="flex justify-center py-8">
                  <Spinner size="lg" />
                </div>
              ) : (
                <div className="grid grid-cols-2 gap-4">
                  <div className="p-4 bg-intel-panel rounded-lg">
                    <div className="flex items-center gap-2 mb-1">
                      <Users className="w-4 h-4 text-intel-accent" />
                      <p className="text-sm text-intel-text-secondary">Usuarios</p>
                    </div>
                    <p className="text-2xl font-bold">{stats?.totalUsuarios || 0}</p>
                  </div>
                  <div className="p-4 bg-intel-panel rounded-lg">
                    <div className="flex items-center gap-2 mb-1">
                      <Users className="w-4 h-4 text-green-400" />
                      <p className="text-sm text-intel-text-secondary">Personas</p>
                    </div>
                    <p className="text-2xl font-bold">{stats?.totalPersonas || 0}</p>
                  </div>
                  <div className="p-4 bg-intel-panel rounded-lg">
                    <div className="flex items-center gap-2 mb-1">
                      <HardDrive className="w-4 h-4 text-purple-400" />
                      <p className="text-sm text-intel-text-secondary">Empresas</p>
                    </div>
                    <p className="text-2xl font-bold">{stats?.totalEmpresas || 0}</p>
                  </div>
                  <div className="p-4 bg-intel-panel rounded-lg">
                    <div className="flex items-center gap-2 mb-1">
                      <Activity className="w-4 h-4 text-yellow-400" />
                      <p className="text-sm text-intel-text-secondary">Casos</p>
                    </div>
                    <p className="text-2xl font-bold">{stats?.totalCasos || 0}</p>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Actions */}
          <Card>
            <CardHeader>
              <h3 className="font-semibold flex items-center gap-2">
                <Settings className="w-5 h-5 text-intel-accent" />
                Acciones del Sistema
              </h3>
            </CardHeader>
            <CardContent className="space-y-3">
              <Button
                variant="secondary"
                className="w-full justify-start"
                onClick={() => limpiarCacheMutation.mutate()}
                disabled={limpiarCacheMutation.isPending}
              >
                {limpiarCacheMutation.isPending ? (
                  <Spinner size="sm" className="mr-2" />
                ) : limpiarCacheMutation.isSuccess ? (
                  <CheckCircle2 className="w-4 h-4 mr-2 text-green-400" />
                ) : (
                  <RefreshCw className="w-4 h-4 mr-2" />
                )}
                Limpiar Cache
              </Button>
              <Button
                variant="secondary"
                className="w-full justify-start"
                onClick={() => backupMutation.mutate()}
                disabled={backupMutation.isPending}
              >
                {backupMutation.isPending ? (
                  <Spinner size="sm" className="mr-2" />
                ) : backupMutation.isSuccess ? (
                  <CheckCircle2 className="w-4 h-4 mr-2 text-green-400" />
                ) : (
                  <Database className="w-4 h-4 mr-2" />
                )}
                Respaldar Base de Datos
              </Button>
              <Button
                variant="secondary"
                className="w-full justify-start text-yellow-400"
                onClick={() => reindexarMutation.mutate()}
                disabled={reindexarMutation.isPending}
              >
                {reindexarMutation.isPending ? (
                  <Spinner size="sm" className="mr-2" />
                ) : reindexarMutation.isSuccess ? (
                  <CheckCircle2 className="w-4 h-4 mr-2 text-green-400" />
                ) : (
                  <Search className="w-4 h-4 mr-2" />
                )}
                Reindexar Busqueda
              </Button>
            </CardContent>
          </Card>
        </div>
      )}

      {/* User Modal */}
      <Modal
        isOpen={showModal}
        onClose={() => {
          setShowModal(false)
          setEditingUser(null)
          resetForm()
        }}
        title={editingUser ? 'Editar Usuario' : 'Nuevo Usuario'}
        size="md"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          <Input
            label="Nombre de Usuario"
            value={formData.nombreUsuario}
            onChange={(e) => setFormData({ ...formData, nombreUsuario: e.target.value })}
            required
            disabled={!!editingUser}
          />
          <Input
            label="Nombre Completo"
            value={formData.nombreCompleto}
            onChange={(e) => setFormData({ ...formData, nombreCompleto: e.target.value })}
            required
          />
          <Input
            label="Correo Electronico"
            type="email"
            value={formData.correo}
            onChange={(e) => setFormData({ ...formData, correo: e.target.value })}
            required
          />
          <Input
            label={editingUser ? 'Nueva Contrasena (dejar vacio para mantener)' : 'Contrasena'}
            type="password"
            value={formData.contrasena}
            onChange={(e) => setFormData({ ...formData, contrasena: e.target.value })}
            required={!editingUser}
          />
          <Select
            label="Rol"
            options={rolOpciones}
            value={formData.rol}
            onChange={(e) => setFormData({ ...formData, rol: e.target.value })}
          />
          <div className="flex gap-3 pt-4">
            <Button type="button" variant="secondary" onClick={() => setShowModal(false)} className="flex-1">
              Cancelar
            </Button>
            <Button
              type="submit"
              className="flex-1"
              loading={createUserMutation.isPending || updateUserMutation.isPending}
            >
              {editingUser ? 'Actualizar' : 'Crear'}
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  )
}
