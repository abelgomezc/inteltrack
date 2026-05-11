import { useState, useRef, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { HiArrowLeft, HiSave, HiPhotograph, HiX, HiBeaker } from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import { LoadingScreen, Spinner } from '@/components/ui/Spinner'
import type { Persona, PersonaCreateRequest, NivelRiesgo } from '@/types'

export default function PersonaFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const fileInputRef = useRef<HTMLInputElement>(null)
  const isEditing = id && id !== 'nuevo'

  const [formData, setFormData] = useState<PersonaCreateRequest>({
    nombres: '',
    apellidos: '',
    alias: '',
    cedula: '',
    pasaporte: '',
    fechaNacimiento: '',
    nacionalidad: 'Ecuador',
    genero: undefined,
    direccion: '',
    ciudad: '',
    pais: 'Ecuador',
    telefono: '',
    correo: '',
    ocupacion: '',
    nivelRiesgo: 'BAJO',
    tieneAntecedentes: false,
    esBuscado: false,
    fotoUrl: '',
    notas: '',
    secuenciaAdn: '',
  })

  const [fotoPreview, setFotoPreview] = useState<string | null>(null)

  // Cargar datos si es edicion
  const { data: personaData, isLoading: loadingPersona } = useQuery({
    queryKey: ['persona', id],
    queryFn: async () => {
      const res = await api.get<Persona>(`/personas/${id}`)
      return res.data
    },
    enabled: !!isEditing,
  })

  // Actualizar formulario cuando se cargan los datos
  useEffect(() => {
    if (personaData) {
      const generoMap: Record<string, 'MASCULINO' | 'FEMENINO' | 'OTRO'> = {
        'M': 'MASCULINO',
        'F': 'FEMENINO',
      }
      // Obtener secuencia ADN del primer perfil si existe
      const secuenciaAdnExistente = personaData.perfilesAdn && personaData.perfilesAdn.length > 0
        ? personaData.perfilesAdn[0].secuenciaStr
        : ''
      setFormData({
        nombres: personaData.nombres,
        apellidos: personaData.apellidos,
        alias: (personaData as any).alias || '',
        cedula: personaData.cedula || '',
        pasaporte: personaData.pasaporte || '',
        fechaNacimiento: personaData.fechaNacimiento || '',
        nacionalidad: personaData.nacionalidad || 'Ecuador',
        genero: personaData.sexo ? generoMap[personaData.sexo] : undefined,
        direccion: personaData.direccionActual || '',
        ciudad: (personaData as any).ciudad || '',
        pais: (personaData as any).pais || 'Ecuador',
        telefono: personaData.telefonoPrincipal || '',
        correo: personaData.correoElectronico || '',
        ocupacion: personaData.ocupacion || '',
        nivelRiesgo: personaData.nivelRiesgo,
        tieneAntecedentes: personaData.antecedentes,
        esBuscado: (personaData as any).esBuscado || false,
        fotoUrl: personaData.fotoUrl || '',
        notas: personaData.observaciones || '',
        secuenciaAdn: secuenciaAdnExistente,
      })
      if (personaData.fotoUrl) {
        setFotoPreview(personaData.fotoUrl)
      }
    }
  }, [personaData])

  const crearPersona = useMutation({
    mutationFn: async (data: PersonaCreateRequest) => {
      const res = await api.post<Persona>('/personas', data)
      return res.data
    },
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['personas'] })
      navigate(`/personas/${data.id}`)
    },
  })

  const actualizarPersona = useMutation({
    mutationFn: async (data: PersonaCreateRequest) => {
      const res = await api.put<Persona>(`/personas/${id}`, data)
      return res.data
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['personas'] })
      queryClient.invalidateQueries({ queryKey: ['persona', id] })
      navigate(`/personas/${id}`)
    },
  })

  const handleChange = (field: keyof PersonaCreateRequest, value: string | boolean | undefined) => {
    setFormData(prev => ({ ...prev, [field]: value }))
  }

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (file) {
      const reader = new FileReader()
      reader.onloadend = () => {
        const base64 = reader.result as string
        setFotoPreview(base64)
        setFormData(prev => ({ ...prev, fotoUrl: base64 }))
      }
      reader.readAsDataURL(file)
    }
  }

  const handleRemoveFoto = () => {
    setFotoPreview(null)
    setFormData(prev => ({ ...prev, fotoUrl: '' }))
    if (fileInputRef.current) {
      fileInputRef.current.value = ''
    }
  }

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()

    // Limpiar datos: convertir strings vacíos a undefined
    const cleanData: PersonaCreateRequest = {
      nombres: formData.nombres,
      apellidos: formData.apellidos,
      alias: formData.alias || undefined,
      cedula: formData.cedula || undefined,
      pasaporte: formData.pasaporte || undefined,
      fechaNacimiento: formData.fechaNacimiento || undefined,
      nacionalidad: formData.nacionalidad || undefined,
      genero: formData.genero || undefined,
      direccion: formData.direccion || undefined,
      ciudad: formData.ciudad || undefined,
      pais: formData.pais || undefined,
      telefono: formData.telefono || undefined,
      correo: formData.correo || undefined,
      ocupacion: formData.ocupacion || undefined,
      nivelRiesgo: formData.nivelRiesgo,
      tieneAntecedentes: formData.tieneAntecedentes,
      esBuscado: formData.esBuscado,
      fotoUrl: formData.fotoUrl || undefined,
      notas: formData.notas || undefined,
      secuenciaAdn: formData.secuenciaAdn || undefined,
    }

    if (isEditing) {
      actualizarPersona.mutate(cleanData)
    } else {
      crearPersona.mutate(cleanData)
    }
  }

  if (isEditing && loadingPersona) {
    return <LoadingScreen message="Cargando datos..." />
  }

  const isPending = crearPersona.isPending || actualizarPersona.isPending

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/personas')}>
          <HiArrowLeft className="w-5 h-5" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">
            {isEditing ? 'Editar Persona' : 'Nueva Persona'}
          </h1>
          <p className="text-intel-text-secondary">
            {isEditing ? 'Modificar datos de la persona' : 'Registrar una nueva persona en el sistema'}
          </p>
        </div>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Main form */}
          <div className="lg:col-span-2 space-y-6">
            {/* Datos basicos */}
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Datos Basicos</h3>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Nombres *
                    </label>
                    <Input
                      value={formData.nombres}
                      onChange={(e) => handleChange('nombres', e.target.value)}
                      placeholder="Juan Carlos"
                      required
                    />
                  </div>
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Apellidos *
                    </label>
                    <Input
                      value={formData.apellidos}
                      onChange={(e) => handleChange('apellidos', e.target.value)}
                      placeholder="Perez Garcia"
                      required
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-sm text-intel-text-secondary mb-1">
                    Alias (apodo conocido)
                  </label>
                  <Input
                    value={formData.alias}
                    onChange={(e) => handleChange('alias', e.target.value)}
                    placeholder="El Chino"
                  />
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Cedula
                    </label>
                    <Input
                      value={formData.cedula}
                      onChange={(e) => handleChange('cedula', e.target.value)}
                      placeholder="0912345678"
                    />
                  </div>
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Pasaporte
                    </label>
                    <Input
                      value={formData.pasaporte}
                      onChange={(e) => handleChange('pasaporte', e.target.value)}
                      placeholder="AB1234567"
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Fecha Nacimiento
                    </label>
                    <Input
                      type="date"
                      value={formData.fechaNacimiento}
                      onChange={(e) => handleChange('fechaNacimiento', e.target.value)}
                    />
                  </div>
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Nacionalidad
                    </label>
                    <Input
                      value={formData.nacionalidad}
                      onChange={(e) => handleChange('nacionalidad', e.target.value)}
                      placeholder="Ecuador"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-sm text-intel-text-secondary mb-1">
                    Genero
                  </label>
                  <div className="flex gap-4">
                    {[
                      { value: 'MASCULINO', label: 'Masculino' },
                      { value: 'FEMENINO', label: 'Femenino' },
                      { value: 'OTRO', label: 'Otro' },
                    ].map((opt) => (
                      <label key={opt.value} className="flex items-center gap-2 cursor-pointer">
                        <input
                          type="radio"
                          name="genero"
                          value={opt.value}
                          checked={formData.genero === opt.value}
                          onChange={(e) => handleChange('genero', e.target.value as any)}
                          className="w-4 h-4 accent-intel-accent"
                        />
                        <span>{opt.label}</span>
                      </label>
                    ))}
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Ubicacion y Contacto */}
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Ubicacion y Contacto</h3>
              </CardHeader>
              <CardContent className="space-y-4">
                <div>
                  <label className="block text-sm text-intel-text-secondary mb-1">
                    Direccion
                  </label>
                  <Input
                    value={formData.direccion}
                    onChange={(e) => handleChange('direccion', e.target.value)}
                    placeholder="Av. Principal 123"
                  />
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Ciudad
                    </label>
                    <Input
                      value={formData.ciudad}
                      onChange={(e) => handleChange('ciudad', e.target.value)}
                      placeholder="Guayaquil"
                    />
                  </div>
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Pais
                    </label>
                    <Input
                      value={formData.pais}
                      onChange={(e) => handleChange('pais', e.target.value)}
                      placeholder="Ecuador"
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Telefono
                    </label>
                    <Input
                      value={formData.telefono}
                      onChange={(e) => handleChange('telefono', e.target.value)}
                      placeholder="0991234567"
                    />
                  </div>
                  <div>
                    <label className="block text-sm text-intel-text-secondary mb-1">
                      Correo Electronico
                    </label>
                    <Input
                      type="email"
                      value={formData.correo}
                      onChange={(e) => handleChange('correo', e.target.value)}
                      placeholder="ejemplo@email.com"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-sm text-intel-text-secondary mb-1">
                    Ocupacion
                  </label>
                  <Input
                    value={formData.ocupacion}
                    onChange={(e) => handleChange('ocupacion', e.target.value)}
                    placeholder="Comerciante"
                  />
                </div>
              </CardContent>
            </Card>

            {/* Notas */}
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Notas</h3>
              </CardHeader>
              <CardContent>
                <textarea
                  value={formData.notas}
                  onChange={(e) => handleChange('notas', e.target.value)}
                  placeholder="Informacion adicional sobre la persona..."
                  className="w-full px-3 py-2 bg-intel-card border border-intel-border rounded-lg resize-none h-32"
                />
              </CardContent>
            </Card>

            {/* Perfil ADN */}
            <Card>
              <CardHeader>
                <div className="flex items-center gap-2">
                  <HiBeaker className="w-5 h-5 text-purple-400" />
                  <h3 className="font-semibold">Perfil ADN (Opcional)</h3>
                  {personaData?.perfilesAdn && personaData.perfilesAdn.length > 0 && (
                    <span className="text-xs bg-purple-500/20 text-purple-400 px-2 py-0.5 rounded">
                      {personaData.perfilesAdn.length} perfil(es) registrado(s)
                    </span>
                  )}
                </div>
              </CardHeader>
              <CardContent className="space-y-3">
                {/* Mostrar perfiles existentes */}
                {personaData?.perfilesAdn && personaData.perfilesAdn.length > 0 && (
                  <div className="bg-purple-500/10 border border-purple-500/30 rounded-lg p-3 mb-3">
                    <p className="text-xs text-purple-400 font-medium mb-2">Perfil ADN existente:</p>
                    {personaData.perfilesAdn.map((perfil) => (
                      <div key={perfil.id} className="text-xs text-intel-text-secondary">
                        <span className="font-mono">{perfil.codigoMuestra}</span>
                        <span className="mx-2">•</span>
                        <span>{perfil.tipoMuestra}</span>
                        <span className="mx-2">•</span>
                        <span className="text-green-400">{perfil.calidad}</span>
                      </div>
                    ))}
                  </div>
                )}
                <p className="text-sm text-intel-text-secondary">
                  {isEditing && personaData?.perfilesAdn?.length
                    ? 'Si ingresas una nueva secuencia, se creará un perfil adicional.'
                    : 'Pega la secuencia STR completa. El sistema la procesará automáticamente.'}
                </p>
                <textarea
                  value={formData.secuenciaAdn}
                  onChange={(e) => handleChange('secuenciaAdn', e.target.value)}
                  placeholder="D3S1358:14,16; vWA:18,20; D16S539:9,13; CSF1PO:10,12; TPOX:8,11; D8S1179:13,14; D21S11:29,30; D18S51:15,17; D2S441:11,14; D19S433:13,14; TH01:6,9.3; FGA:22,24; D22S1045:15,16; D5S818:11,12; D13S317:8,12; D7S820:10,11; SE33:19,28.2; D10S1248:13,15; D1S1656:12,15.3; D12S391:18,21; D2S1338:17,23"
                  className="w-full px-3 py-2 bg-intel-card border border-intel-border rounded-lg resize-none h-24 font-mono text-xs"
                />
                <div className="text-xs text-intel-text-secondary">
                  <p className="font-medium mb-1">Formatos aceptados:</p>
                  <ul className="list-disc list-inside space-y-0.5 text-intel-text-secondary/70">
                    <li>D3S1358:14,16; vWA:18,20; ...</li>
                    <li>D3S1358=14,16 | vWA=18,20 | ...</li>
                    <li>Separados por punto y coma, pipe o tabulador</li>
                  </ul>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            {/* Foto */}
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Fotografia</h3>
              </CardHeader>
              <CardContent className="flex flex-col items-center">
                {fotoPreview ? (
                  <div className="relative">
                    <img
                      src={fotoPreview}
                      alt="Preview"
                      className="w-40 h-40 rounded-full object-cover border-4 border-intel-border"
                    />
                    <button
                      type="button"
                      onClick={handleRemoveFoto}
                      className="absolute -top-2 -right-2 p-1 bg-red-500 rounded-full text-white hover:bg-red-600"
                    >
                      <HiX className="w-4 h-4" />
                    </button>
                  </div>
                ) : (
                  <div
                    onClick={() => fileInputRef.current?.click()}
                    className="w-40 h-40 rounded-full bg-intel-panel border-2 border-dashed border-intel-border flex flex-col items-center justify-center cursor-pointer hover:border-intel-accent transition-colors"
                  >
                    <HiPhotograph className="w-10 h-10 text-intel-text-secondary" />
                    <span className="text-sm text-intel-text-secondary mt-2">Subir foto</span>
                  </div>
                )}
                <input
                  ref={fileInputRef}
                  type="file"
                  accept="image/*"
                  onChange={handleFileChange}
                  className="hidden"
                />
                <Button
                  type="button"
                  variant="secondary"
                  size="sm"
                  className="mt-4"
                  onClick={() => fileInputRef.current?.click()}
                >
                  <HiPhotograph className="w-4 h-4 mr-2" />
                  {fotoPreview ? 'Cambiar foto' : 'Seleccionar foto'}
                </Button>
              </CardContent>
            </Card>

            {/* Clasificacion */}
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Clasificacion</h3>
              </CardHeader>
              <CardContent className="space-y-4">
                <div>
                  <label className="block text-sm text-intel-text-secondary mb-1">
                    Nivel de Riesgo
                  </label>
                  <select
                    value={formData.nivelRiesgo}
                    onChange={(e) => handleChange('nivelRiesgo', e.target.value as NivelRiesgo)}
                    className="w-full px-3 py-2 bg-intel-card border border-intel-border rounded-lg"
                  >
                    <option value="BAJO">Bajo</option>
                    <option value="MEDIO">Medio</option>
                    <option value="ALTO">Alto</option>
                    <option value="CRITICO">Critico</option>
                  </select>
                </div>

                <div>
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="checkbox"
                      checked={formData.tieneAntecedentes}
                      onChange={(e) => handleChange('tieneAntecedentes', e.target.checked)}
                      className="w-4 h-4 accent-intel-accent"
                    />
                    <span>Tiene antecedentes penales</span>
                  </label>
                </div>

                <div>
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="checkbox"
                      checked={formData.esBuscado}
                      onChange={(e) => handleChange('esBuscado', e.target.checked)}
                      className="w-4 h-4 accent-red-500"
                    />
                    <span className="text-red-400">Es persona buscada</span>
                  </label>
                </div>
              </CardContent>
            </Card>

            {/* Acciones */}
            <Card>
              <CardContent className="space-y-2">
                <Button type="submit" className="w-full" disabled={isPending}>
                  {isPending ? (
                    <>
                      <Spinner size="sm" className="mr-2" />
                      Guardando...
                    </>
                  ) : (
                    <>
                      <HiSave className="w-4 h-4 mr-2" />
                      {isEditing ? 'Guardar Cambios' : 'Crear Persona'}
                    </>
                  )}
                </Button>
                <Button
                  type="button"
                  variant="secondary"
                  className="w-full"
                  onClick={() => navigate('/personas')}
                >
                  Cancelar
                </Button>
              </CardContent>
            </Card>
          </div>
        </div>
      </form>
    </div>
  )
}
