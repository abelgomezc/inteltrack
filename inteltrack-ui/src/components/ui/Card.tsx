interface CardProps {
  children: React.ReactNode
  className?: string
  hover?: boolean
  onClick?: () => void
}

const Card = ({ children, className = '', hover = false, onClick }: CardProps) => {
  return (
    <div
      className={`
        bg-intel-card border border-intel-border rounded-lg
        ${hover ? 'hover:border-intel-accent/50 hover:shadow-lg hover:shadow-intel-accent/5 cursor-pointer transition-all' : ''}
        ${className}
      `}
      onClick={onClick}
    >
      {children}
    </div>
  )
}

export const CardHeader = ({ children, className = '' }: { children: React.ReactNode; className?: string }) => (
  <div className={`px-4 py-3 border-b border-intel-border ${className}`}>
    {children}
  </div>
)

export const CardContent = ({ children, className = '' }: { children: React.ReactNode; className?: string }) => (
  <div className={`p-4 ${className}`}>
    {children}
  </div>
)

export const CardFooter = ({ children, className = '' }: { children: React.ReactNode; className?: string }) => (
  <div className={`px-4 py-3 border-t border-intel-border ${className}`}>
    {children}
  </div>
)

export default Card
