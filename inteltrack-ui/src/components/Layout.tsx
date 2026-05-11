import { Outlet, NavLink, useNavigate } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'
import { useThemeStore } from '@/store/themeStore'
import {
  LayoutDashboard,
  Search,
  Users,
  FolderOpen,
  FileText,
  Fingerprint,
  Upload,
  Settings,
  LogOut,
  BrainCircuit,
  Sun,
  Moon,
  ScanLine,
} from 'lucide-react'
import AlertasPanel, { AlertasBoton } from './AlertasPanel'

const navItems = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/busqueda', label: 'Busqueda ', icon: Search },
  { to: '/personas', label: 'Personas', icon: Users },
  { to: '/casos', label: 'Casos', icon: FolderOpen },
  { to: '/investigaciones', label: 'Investigaciones', icon: FileText },
  { to: '/biometria', label: 'Biometria', icon: Fingerprint },
  { to: '/ia', label: 'Asistente IA', icon: BrainCircuit },
]

const adminItems = [
  { to: '/importar', label: 'Importar Datos', icon: Upload, roles: ['ADMINISTRADOR', 'SUPERVISOR'] },
  { to: '/admin', label: 'Administracion', icon: Settings, roles: ['ADMINISTRADOR'] },
]

// Componente de animacion Radar/Scanner
function ScannerAnimation() {
  return (
    <div className="relative w-10 h-10 flex items-center justify-center">
      {/* Circulos concentricos */}
      <div className="absolute inset-0 border-2 border-intel-accent/30 rounded-full" />
      <div className="absolute inset-1 border border-intel-accent/20 rounded-full" />
      <div className="absolute inset-2 border border-intel-accent/10 rounded-full" />

      {/* Linea de escaneo rotativa */}
      <div
        className="absolute inset-0 rounded-full animate-radar"
        style={{
          background: 'conic-gradient(from 0deg, transparent 0deg, rgba(14, 165, 233, 0.4) 30deg, transparent 60deg)',
        }}
      />

      {/* Punto central pulsante */}
      <div className="w-2 h-2 bg-intel-accent rounded-full animate-pulse" />
    </div>
  )
}

export default function Layout() {
  const { user, logout } = useAuthStore()
  const { theme, toggleTheme } = useThemeStore()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const visibleAdminItems = adminItems.filter(
    (item) => user && item.roles.includes(user.rol)
  )

  return (
    <div className="flex min-h-screen bg-intel-bg transition-colors duration-300">
      {/* Sidebar */}
      <aside className="w-64 bg-intel-panel border-r border-intel-border flex flex-col h-screen sticky top-0 transition-colors duration-300">
        {/* Logo con animacion */}
        <div className="p-4 border-b border-intel-border shrink-0">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <ScannerAnimation />
              <div>
                <h1 className="text-xl font-bold text-intel-accent">
                  IntelTrack
                </h1>
                <p className="text-xs text-intel-text-secondary">
                  Plataforma OSINT
                </p>
              </div>
            </div>
            <AlertasBoton />
          </div>
        </div>

        {/* Theme Toggle */}
        <div className="px-4 py-2 border-b border-intel-border">
          <button
            onClick={toggleTheme}
            className="flex items-center gap-2 w-full px-3 py-2 rounded-lg text-intel-text-secondary hover:bg-intel-card hover:text-intel-text transition-colors"
          >
            {theme === 'dark' ? (
              <>
                <Sun className="w-5 h-5" />
                <span className="text-sm">Modo Claro</span>
              </>
            ) : (
              <>
                <Moon className="w-5 h-5" />
                <span className="text-sm">Modo Oscuro</span>
              </>
            )}
          </button>
        </div>

        {/* Navigation */}
        <nav className="flex-1 p-4 space-y-1 overflow-y-auto">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2 rounded-lg transition-colors ${
                  isActive
                    ? 'bg-intel-accent text-white'
                    : 'text-intel-text-secondary hover:bg-intel-card hover:text-intel-text'
                }`
              }
            >
              <item.icon className="w-5 h-5" />
              {item.label}
            </NavLink>
          ))}

          {visibleAdminItems.length > 0 && (
            <>
              <div className="my-4 border-t border-intel-border" />
              {visibleAdminItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) =>
                    `flex items-center gap-3 px-3 py-2 rounded-lg transition-colors ${
                      isActive
                        ? 'bg-intel-accent text-white'
                        : 'text-intel-text-secondary hover:bg-intel-card hover:text-intel-text'
                    }`
                  }
                >
                  <item.icon className="w-5 h-5" />
                  {item.label}
                </NavLink>
              ))}
            </>
          )}
        </nav>

        {/* User info & logout */}
        <div className="p-4 border-t border-intel-border shrink-0">
          <div className="flex items-center gap-3 mb-3">
            <div className="w-10 h-10 rounded-full bg-intel-accent flex items-center justify-center text-white font-semibold">
              {user?.nombreCompleto.charAt(0).toUpperCase()}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium truncate">{user?.nombreCompleto}</p>
              <p className="text-xs text-intel-text-secondary">{user?.rol}</p>
            </div>
          </div>
          <button
            onClick={handleLogout}
            className="flex items-center gap-2 w-full px-3 py-2 text-sm text-red-400 hover:bg-red-500/10 rounded-lg transition-colors"
          >
            <LogOut className="w-5 h-5" />
            Cerrar Sesion
          </button>
        </div>
      </aside>

      {/* Main content */}
      <main className="flex-1 flex flex-col">
        <div className="flex-1 p-6 overflow-auto">
          <Outlet />
        </div>

        {/* Footer con copyright */}
        <footer className="border-t border-intel-border bg-intel-panel/50 transition-colors duration-300">
          <div className="px-6 py-4">
            <div className="flex flex-col md:flex-row items-center justify-between gap-2 text-sm text-intel-text-secondary">
              <div className="flex items-center gap-2">
                <ScanLine className="w-4 h-4 text-intel-accent animate-pulse" />
                <span>Sistema de Inteligencia y Analisis OSINT</span>
              </div>
              <div className="flex items-center gap-4">
                <span>Desarrollado por <strong className="text-intel-accent">Abel Gomez</strong></span>
                <span>&copy; 2026 - Todos los derechos reservados</span>
              </div>
            </div>
            <p className="text-xs text-center mt-2 text-intel-text-secondary/70">
              Sistema desarrollado con fines academicos y de demostracion tecnica. Todos los datos son completamente ficticios.
            </p>
          </div>
        </footer>
      </main>

      {/* Panel de Alertas */}
      <AlertasPanel />
    </div>
  )
}
