// ============ Auth Types ============
export interface LoginRequest {
  nombreUsuario: string
  contrasena: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  usuario: Usuario
}

export interface Usuario {
  id: number
  nombreUsuario: string
  nombreCompleto: string
  correo: string
  rol: 'ADMINISTRADOR' | 'SUPERVISOR' | 'ANALISTA'
  esActivo?: boolean
  ultimoAcceso?: string
  fechaCreacion?: string
}

// ============ Enums ============
export type NivelRiesgo = 'BAJO' | 'MEDIO' | 'ALTO' | 'CRITICO'
export type EstadoObjetivo = 'ACTIVO' | 'INACTIVO' | 'BAJO_VIGILANCIA' | 'ARCHIVADO' | 'DETENIDO' | 'FUGADO' | 'FALLECIDO'
export type Sexo = 'M' | 'F' | 'O'
export type EstadoCaso = 'ACTIVO' | 'EN_INVESTIGACION' | 'RESUELTO' | 'ARCHIVADO' | 'JUDICIALIZADO'
export type TipoRelacion = 'FAMILIAR' | 'SOCIO' | 'EMPLEADO' | 'CONOCIDO' | 'CRIMINAL' | 'FINANCIERA' | 'ROMANTICA' | 'RIVAL' | 'OTRO'
export type TipoEvento = 'DELITO' | 'ARRESTO' | 'AVISTAMIENTO' | 'TRANSACCION' | 'COMUNICACION' | 'VIAJE' | 'REUNION' | 'TESTIMONIO' | 'EVIDENCIA' | 'ALLANAMIENTO' | 'AUDIENCIA' | 'SENTENCIA' | 'LIBERACION' | 'VINCULACION' | 'ACTIVIDAD_DIGITAL' | 'OTRO'

// ============ Personas ============
export interface Persona {
  id: number
  nombres: string
  apellidos: string
  nombreCompleto: string
  cedula?: string
  pasaporte?: string
  fechaNacimiento?: string
  lugarNacimiento?: string
  nacionalidad: string
  sexo?: Sexo
  estatura?: number
  peso?: number
  colorOjos?: string
  colorCabello?: string
  senasParticulares?: string
  fotoUrl?: string
  estado: EstadoObjetivo
  nivelRiesgo: NivelRiesgo
  direccionActual?: string
  telefonoPrincipal?: string
  correoElectronico?: string
  ocupacion?: string
  lugarTrabajo?: string
  antecedentes: boolean
  observaciones?: string
  fechaCreacion: string
  fechaActualizacion: string
  creadoPor?: string
  aliases?: AliasPersona[]
  perfilesAdn?: PerfilAdnResumen[]
}

export interface AliasPersona {
  id: number
  alias: string
  contexto?: string
}

export interface PerfilAdnResumen {
  id: number
  codigoMuestra: string
  tipoMuestra: string
  secuenciaStr: string
  calidad: string
  laboratorio?: string
  fechaAnalisis?: string
}

export interface PersonaCreateRequest {
  nombres: string
  apellidos: string
  alias?: string
  cedula?: string
  pasaporte?: string
  fechaNacimiento?: string
  nacionalidad?: string
  genero?: 'MASCULINO' | 'FEMENINO' | 'OTRO'
  direccion?: string
  ciudad?: string
  pais?: string
  telefono?: string
  correo?: string
  ocupacion?: string
  nivelRiesgo?: NivelRiesgo
  tieneAntecedentes?: boolean
  esBuscado?: boolean
  fotoUrl?: string
  notas?: string
  secuenciaAdn?: string // Cadena STR completa ej: "D3S1358:14,16;vWA:18,20;..."
}

// ============ Empresas ============
export interface Empresa {
  id: number
  razonSocial: string
  nombreComercial?: string
  ruc: string
  tipoEmpresa?: string
  sector?: string
  fechaConstitucion?: string
  paisRegistro: string
  direccionPrincipal?: string
  telefonoPrincipal?: string
  correoContacto?: string
  sitioWeb?: string
  representanteLegal?: string
  capitalSocial?: number
  empleadosAproximado?: number
  estado: EstadoObjetivo
  nivelRiesgo: NivelRiesgo
  actividadSospechosa?: string
  observaciones?: string
  fechaCreacion: string
}

// ============ Vehiculos ============
export interface Vehiculo {
  id: number
  placa: string
  marca?: string
  modelo?: string
  anio?: number
  color?: string
  tipoVehiculo?: string
  chasis?: string
  motor?: string
  propietarioActual?: string
  estado: EstadoObjetivo
  nivelRiesgo: NivelRiesgo
  observaciones?: string
  fechaCreacion: string
}

// ============ Casos ============
export interface Caso {
  id: number
  codigo: string
  titulo: string
  descripcion?: string
  tipoCaso?: string
  estado: EstadoCaso
  nivelRiesgo: NivelRiesgo
  fechaInicio: string
  fechaCierre?: string
  ubicacionPrincipal?: string
  fiscalAsignado?: string
  juezAsignado?: string
  unidadInvestigadora?: string
  confidencial: boolean
  observaciones?: string
  fechaCreacion: string
}

// ============ Investigaciones ============
export interface Investigacion {
  id: number
  codigo: string
  titulo: string
  descripcion?: string
  caso?: Caso
  liderInvestigacion?: string
  estado: EstadoCaso
  prioridad: NivelRiesgo
  fechaInicio: string
  fechaEstimadaCierre?: string
  fechaCierre?: string
  hipotesis?: string
  conclusiones?: string
  observaciones?: string
  fechaCreacion: string
}

// ============ Relaciones ============
export interface RelacionPersona {
  id: number
  personaOrigen: Persona
  personaDestino: Persona
  tipoRelacion: TipoRelacion
  descripcion?: string
  fechaInicio?: string
  fechaFin?: string
  confianza: number
  verificada: boolean
  fechaCreacion: string
}

// ============ Timeline ============
export interface EventoTimeline {
  id: number
  fechaEvento: string
  fechaFinEvento?: string
  tipoEvento: TipoEvento
  titulo: string
  descripcion?: string
  idCaso?: number
  idPersona?: number
  idEmpresa?: number
  idVehiculo?: number
  importancia: NivelRiesgo
  ubicacion?: string
  latitud?: number
  longitud?: number
  fuenteInformacion?: string
  evidenciaUrl?: string
  verificado: boolean
  verificadoPor?: string
  etiquetas?: string
  icono?: string
  color?: string
  fechaCreacion: string
}

// ============ Busqueda OSINT ============
export interface BusquedaRequest {
  termino: string
  fuentes?: string[]
  tipoObjetivo?: 'PERSONA' | 'EMPRESA' | 'VEHICULO' | 'DIGITAL' | 'GENERAL'
}

export interface ResultadoBusqueda {
  id: string
  fuente: string
  tipo: string
  titulo: string
  descripcion?: string
  datos: Record<string, unknown>
  relevancia: number
  timestamp: string
}

// ============ Grafo ============
export interface NodoGrafo {
  id: string
  tipo: 'PERSONA' | 'EMPRESA' | 'VEHICULO' | 'PROPIEDAD' | 'CASO'
  label: string // Nombre de la persona/entidad
  nivelRiesgo?: string
  puntuacionRiesgo?: number
  fotoUrl?: string
  esCentral?: boolean
  datos?: Record<string, unknown>
}

export interface EnlaceGrafo {
  id: string
  source: string
  target: string
  tipoRelacion: TipoRelacion
  descripcion?: string
  nivelConfianza?: string
  bidireccional?: boolean
  fuente?: string
}

export interface DatosGrafo {
  nodos: NodoGrafo[]
  enlaces: EnlaceGrafo[]
}

// ============ Dashboard Stats ============
export interface EstadisticasDashboard {
  totalPersonas: number
  totalEmpresas: number
  totalVehiculos: number
  totalCasos: number
  totalInvestigaciones: number
  personasAltoRiesgo: number
  casosActivos: number
  investigacionesActivas: number
}

// ============ Pagination ============
export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

// ============ API Response ============
export interface ApiError {
  mensaje: string
  codigo: string
  timestamp: string
  detalles?: Record<string, string>
}
