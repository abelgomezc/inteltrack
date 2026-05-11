import type { NivelRiesgo, EstadoObjetivo, EstadoCaso } from '@/types'

interface BadgeProps {
  children: React.ReactNode
  variant?: 'default' | 'success' | 'warning' | 'danger' | 'info'
  className?: string
}

const Badge = ({ children, variant = 'default', className = '' }: BadgeProps) => {
  const variants = {
    default: 'bg-intel-card text-intel-text-secondary border-intel-border',
    success: 'bg-green-500/20 text-green-400 border-green-500/30',
    warning: 'bg-yellow-500/20 text-yellow-400 border-yellow-500/30',
    danger: 'bg-red-500/20 text-red-400 border-red-500/30',
    info: 'bg-blue-500/20 text-blue-400 border-blue-500/30',
  }

  return (
    <span className={`inline-flex items-center px-2 py-0.5 text-xs font-medium rounded border ${variants[variant]} ${className}`}>
      {children}
    </span>
  )
}

// Badge especifico para nivel de riesgo
export const RiesgoBadge = ({ nivel }: { nivel: NivelRiesgo }) => {
  const config: Record<NivelRiesgo, { variant: BadgeProps['variant']; label: string }> = {
    BAJO: { variant: 'success', label: 'Bajo' },
    MEDIO: { variant: 'warning', label: 'Medio' },
    ALTO: { variant: 'danger', label: 'Alto' },
    CRITICO: { variant: 'danger', label: 'Critico' },
  }

  const { variant, label } = config[nivel] || config.BAJO

  return (
    <Badge variant={variant} className={nivel === 'CRITICO' ? 'animate-pulse' : ''}>
      {label}
    </Badge>
  )
}

// Badge especifico para estado de objetivo
export const EstadoBadge = ({ estado }: { estado: EstadoObjetivo }) => {
  const config: Record<EstadoObjetivo, { variant: BadgeProps['variant']; label: string }> = {
    ACTIVO: { variant: 'success', label: 'Activo' },
    INACTIVO: { variant: 'default', label: 'Inactivo' },
    BAJO_VIGILANCIA: { variant: 'warning', label: 'Bajo Vigilancia' },
    ARCHIVADO: { variant: 'default', label: 'Archivado' },
    DETENIDO: { variant: 'info', label: 'Detenido' },
    FUGADO: { variant: 'danger', label: 'Fugado' },
    FALLECIDO: { variant: 'default', label: 'Fallecido' },
  }

  const { variant, label } = config[estado] || config.ACTIVO

  return <Badge variant={variant}>{label}</Badge>
}

// Badge especifico para estado de caso
export const EstadoCasoBadge = ({ estado }: { estado: EstadoCaso }) => {
  const config: Record<EstadoCaso, { variant: BadgeProps['variant']; label: string }> = {
    ACTIVO: { variant: 'success', label: 'Activo' },
    EN_INVESTIGACION: { variant: 'info', label: 'En Investigacion' },
    RESUELTO: { variant: 'success', label: 'Resuelto' },
    ARCHIVADO: { variant: 'default', label: 'Archivado' },
    JUDICIALIZADO: { variant: 'warning', label: 'Judicializado' },
  }

  const { variant, label } = config[estado] || config.ACTIVO

  return <Badge variant={variant}>{label}</Badge>
}

export default Badge
