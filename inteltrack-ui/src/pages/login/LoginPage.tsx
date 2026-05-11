import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import toast from 'react-hot-toast'
import { Eye, EyeOff, Shield, Scan, Radio, Fingerprint, Brain } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'
import { useThemeStore } from '@/store/themeStore'
import api from '@/api/axios'
import type { AuthResponse, LoginRequest } from '@/types'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'

const loginSchema = z.object({
  nombreUsuario: z.string().min(1, 'Usuario requerido'),
  contrasena: z.string().min(1, 'Contrasena requerida'),
})

type LoginForm = z.infer<typeof loginSchema>

// Componente de animacion del logo
function AnimatedLogo() {
  return (
    <div className="relative w-24 h-24 mx-auto mb-6">
      {/* Circulos orbitando */}
      <div className="absolute inset-0 border-2 border-intel-accent/20 rounded-full animate-pulse" />
      <div className="absolute inset-2 border border-intel-accent/30 rounded-full" />
      <div className="absolute inset-4 border border-intel-accent/40 rounded-full" />

      {/* Linea de escaneo rotativa */}
      <div
        className="absolute inset-0 rounded-full animate-[spin_4s_linear_infinite]"
        style={{
          background: 'conic-gradient(from 0deg, transparent 0deg, rgba(14, 165, 233, 0.3) 60deg, transparent 120deg)',
        }}
      />

      {/* Icono central */}
      <div className="absolute inset-0 flex items-center justify-center">
        <div className="relative">
          <Shield className="w-10 h-10 text-intel-accent" />
          <div className="absolute -top-1 -right-1 w-3 h-3 bg-green-500 rounded-full animate-pulse" />
        </div>
      </div>

      {/* Puntos orbitando */}
      <div className="absolute inset-0 animate-[spin_8s_linear_infinite]">
        <div className="absolute top-0 left-1/2 -translate-x-1/2 w-2 h-2 bg-intel-accent rounded-full" />
      </div>
      <div className="absolute inset-0 animate-[spin_6s_linear_infinite_reverse]">
        <div className="absolute bottom-0 left-1/2 -translate-x-1/2 w-1.5 h-1.5 bg-intel-accent-secondary rounded-full" />
      </div>
    </div>
  )
}

// Iconos flotantes de fondo
function FloatingIcons() {
  return (
    <div className="absolute inset-0 overflow-hidden pointer-events-none opacity-10">
      <Fingerprint className="absolute top-[10%] left-[10%] w-16 h-16 text-intel-accent animate-float" style={{ animationDelay: '0s' }} />
      <Brain className="absolute top-[20%] right-[15%] w-12 h-12 text-intel-accent-secondary animate-float" style={{ animationDelay: '1s' }} />
      <Scan className="absolute bottom-[30%] left-[8%] w-14 h-14 text-intel-accent animate-float" style={{ animationDelay: '2s' }} />
      <Radio className="absolute bottom-[15%] right-[20%] w-10 h-10 text-intel-accent-secondary animate-float" style={{ animationDelay: '0.5s' }} />
      <Shield className="absolute top-[50%] right-[5%] w-8 h-8 text-intel-accent animate-float" style={{ animationDelay: '1.5s' }} />
    </div>
  )
}

export default function LoginPage() {
  const navigate = useNavigate()
  const { setAuth } = useAuthStore()
  const { theme } = useThemeStore()
  const [showPassword, setShowPassword] = useState(false)
  const [isLoading, setIsLoading] = useState(false)

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
  })

  const onSubmit = async (data: LoginForm) => {
    setIsLoading(true)
    try {
      const response = await api.post<AuthResponse>('/auth/login', data as LoginRequest)
      const { accessToken, refreshToken, usuario } = response.data

      setAuth(usuario, accessToken, refreshToken)
      toast.success(`Bienvenido, ${usuario.nombreCompleto}`)
      navigate('/dashboard')
    } catch (error: unknown) {
      const err = error as { response?: { data?: { mensaje?: string } } }
      toast.error(err.response?.data?.mensaje || 'Credenciales invalidas')
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-intel-bg flex flex-col items-center justify-center p-4 transition-colors duration-300">
      {/* Background effects */}
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-intel-accent/5 rounded-full blur-3xl animate-pulse" />
        <div className="absolute bottom-1/4 right-1/4 w-96 h-96 bg-intel-accent-secondary/5 rounded-full blur-3xl animate-pulse" style={{ animationDelay: '1s' }} />
      </div>

      {/* Floating icons background */}
      <FloatingIcons />

      <div className="relative w-full max-w-md z-10">
        {/* Logo animado y titulo */}
        <div className="text-center">
          <AnimatedLogo />
          <h1 className="text-4xl font-bold text-intel-text tracking-tight">
            Intel<span className="text-intel-accent">Track</span>
          </h1>
          <p className="text-intel-text-secondary mt-2 flex items-center justify-center gap-2">
            <Scan className="w-4 h-4 animate-pulse" />
            Plataforma de Inteligencia OSINT
            <Scan className="w-4 h-4 animate-pulse" />
          </p>
        </div>

        {/* Form card */}
        <div className="mt-8 bg-intel-panel border border-intel-border rounded-xl p-6 shadow-xl backdrop-blur-sm">
          <div className="flex items-center gap-2 mb-6 pb-4 border-b border-intel-border">
            <div className="p-2 bg-intel-accent/10 rounded-lg">
              <Shield className="w-5 h-5 text-intel-accent" />
            </div>
            <div>
              <h2 className="font-semibold text-intel-text">Acceso al Sistema</h2>
              <p className="text-xs text-intel-text-secondary">Ingrese sus credenciales</p>
            </div>
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
            <Input
              label="Usuario"
              placeholder="Ingrese su usuario"
              autoComplete="username"
              {...register('nombreUsuario')}
              error={errors.nombreUsuario?.message}
            />

            <div className="relative">
              <Input
                label="Contrasena"
                type={showPassword ? 'text' : 'password'}
                placeholder="Ingrese su contrasena"
                autoComplete="current-password"
                {...register('contrasena')}
                error={errors.contrasena?.message}
              />
              <button
                type="button"
                className="absolute right-3 top-8 text-intel-text-secondary hover:text-intel-text transition-colors"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
              </button>
            </div>

            <Button type="submit" className="w-full" size="lg" loading={isLoading}>
              {isLoading ? (
                <span className="flex items-center gap-2">
                  <Scan className="w-4 h-4 animate-spin" />
                  Verificando...
                </span>
              ) : (
                'Iniciar Sesion'
              )}
            </Button>
          </form>

          {/* Usuarios de prueba */}
          <div className="mt-6 pt-5 border-t border-intel-border">
            <p className="text-xs text-intel-text-secondary text-center mb-3 flex items-center justify-center gap-1">
              <Radio className="w-3 h-3" />
              Usuarios de prueba
            </p>
            <div className="grid grid-cols-3 gap-2 text-xs">
              <div className="bg-intel-card/50 p-2 rounded-lg text-center border border-intel-border/50 hover:border-intel-accent/50 transition-colors cursor-default">
                <p className="font-medium text-intel-text">admin</p>
                <p className="text-intel-text-secondary text-[10px]">Admin123!</p>
              </div>
              <div className="bg-intel-card/50 p-2 rounded-lg text-center border border-intel-border/50 hover:border-intel-accent/50 transition-colors cursor-default">
                <p className="font-medium text-intel-text">supervisor</p>
                <p className="text-intel-text-secondary text-[10px]">Super123!</p>
              </div>
              <div className="bg-intel-card/50 p-2 rounded-lg text-center border border-intel-border/50 hover:border-intel-accent/50 transition-colors cursor-default">
                <p className="font-medium text-intel-text">analista</p>
                <p className="text-intel-text-secondary text-[10px]">Analista123!</p>
              </div>
            </div>
          </div>
        </div>

        {/* Footer con autor */}
        <div className="mt-8 text-center space-y-2">
          <p className="text-sm text-intel-text-secondary">
            Desarrollado por <span className="text-intel-accent font-medium">Abel Gomez</span>
          </p>
          <p className="text-xs text-intel-text-secondary/70">
            &copy; 2026 - Todos los derechos reservados
          </p>
          <p className="text-xs text-intel-text-secondary/50">
            Sistema desarrollado con fines academicos. Todos los datos son ficticios.
          </p>
        </div>
      </div>
    </div>
  )
}
