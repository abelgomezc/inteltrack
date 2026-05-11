import { Routes, Route, Navigate } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'
import Layout from '@/components/Layout'
import LoginPage from '@/pages/login/LoginPage'
import DashboardPage from '@/pages/dashboard/DashboardPage'
import BusquedaPage from '@/pages/busqueda/BusquedaPage'
import PersonasPage from '@/pages/personas/PersonasPage'
import PersonaDetallePage from '@/pages/personas/PersonaDetallePage'
import PersonaFormPage from '@/pages/personas/PersonaFormPage'
import CasosPage from '@/pages/casos/CasosPage'
import CasoDetallePage from '@/pages/casos/CasoDetallePage'
import InvestigacionesPage from '@/pages/investigaciones/InvestigacionesPage'
import BiometriaPage from '@/pages/biometria/BiometriaPage'
import GrafoPage from '@/pages/grafo/GrafoPage'
import ImportarPage from '@/pages/importar/ImportarPage'
import AdminPage from '@/pages/admin/AdminPage'
import ChatIAPage from '@/pages/ia/ChatIAPage'

interface ProtectedRouteProps {
  children: React.ReactNode
  roles?: string[]
}

function ProtectedRoute({ children, roles }: ProtectedRouteProps) {
  const { isAuthenticated, user } = useAuthStore()

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  if (roles && user && !roles.includes(user.rol)) {
    return <Navigate to="/dashboard" replace />
  }

  return <>{children}</>
}

function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="busqueda" element={<BusquedaPage />} />
        <Route path="personas" element={<PersonasPage />} />
        <Route path="personas/nuevo" element={<PersonaFormPage />} />
        <Route path="personas/:id" element={<PersonaDetallePage />} />
        <Route path="personas/:id/editar" element={<PersonaFormPage />} />
        <Route path="casos" element={<CasosPage />} />
        <Route path="casos/:id" element={<CasoDetallePage />} />
        <Route path="investigaciones" element={<InvestigacionesPage />} />
        <Route path="biometria" element={<BiometriaPage />} />
        <Route path="grafo/:id" element={<GrafoPage />} />
        <Route path="ia" element={<ChatIAPage />} />
        <Route
          path="importar"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR', 'SUPERVISOR']}>
              <ImportarPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="admin"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR']}>
              <AdminPage />
            </ProtectedRoute>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}

export default App
