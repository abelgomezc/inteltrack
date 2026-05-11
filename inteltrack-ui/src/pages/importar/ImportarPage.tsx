import { useState, useRef } from 'react'
import { useMutation } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import {
  HiUpload,
  HiDocumentText,
  HiCheckCircle,
  HiXCircle,
  HiInformationCircle,
} from 'react-icons/hi'
import api from '@/api/axios'
import Card, { CardContent, CardHeader } from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Select from '@/components/ui/Select'
import Spinner from '@/components/ui/Spinner'

interface ImportResult {
  exitosos: number
  fallidos: number
  errores: string[]
}

const tipoImportacion = [
  { value: 'personas', label: 'Personas' },
  { value: 'empresas', label: 'Empresas' },
  { value: 'vehiculos', label: 'Vehiculos' },
  { value: 'casos', label: 'Casos' },
]

const formatoArchivo = [
  { value: 'csv', label: 'CSV (Separado por comas)' },
  { value: 'json', label: 'JSON' },
  { value: 'excel', label: 'Excel (.xlsx)' },
]

export default function ImportarPage() {
  const [tipo, setTipo] = useState('personas')
  const [formato, setFormato] = useState('csv')
  const [archivo, setArchivo] = useState<File | null>(null)
  const [resultado, setResultado] = useState<ImportResult | null>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)

  const importMutation = useMutation({
    mutationFn: async (formData: FormData) => {
      const res = await api.post<ImportResult>(`/importacion/${tipo}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      })
      return res.data
    },
    onSuccess: (data) => {
      setResultado(data)
      if (data.exitosos > 0) {
        toast.success(`${data.exitosos} registros importados correctamente`)
      }
      if (data.fallidos > 0) {
        toast.error(`${data.fallidos} registros fallaron`)
      }
    },
    onError: () => {
      toast.error('Error al importar archivo')
    },
  })

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (file) {
      setArchivo(file)
      setResultado(null)
    }
  }

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault()
    const file = e.dataTransfer.files[0]
    if (file) {
      setArchivo(file)
      setResultado(null)
    }
  }

  const handleImport = () => {
    if (!archivo) return

    const formData = new FormData()
    formData.append('archivo', archivo)
    formData.append('formato', formato)

    importMutation.mutate(formData)
  }

  const getPlantillaUrl = () => {
    return `/api/v1/importacion/plantilla/${tipo}?formato=${formato}`
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Importar Datos</h1>
        <p className="text-intel-text-secondary">
          Carga masiva de datos desde archivos externos
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Import form */}
        <div className="lg:col-span-2 space-y-6">
          <Card>
            <CardHeader>
              <h3 className="font-semibold">Configuracion de Importacion</h3>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <Select
                  label="Tipo de datos"
                  options={tipoImportacion}
                  value={tipo}
                  onChange={(e) => setTipo(e.target.value)}
                />
                <Select
                  label="Formato del archivo"
                  options={formatoArchivo}
                  value={formato}
                  onChange={(e) => setFormato(e.target.value)}
                />
              </div>

              {/* Dropzone */}
              <div
                className={`
                  border-2 border-dashed rounded-lg p-8 text-center transition-colors
                  ${archivo ? 'border-intel-accent bg-intel-accent/5' : 'border-intel-border hover:border-intel-accent/50'}
                `}
                onDrop={handleDrop}
                onDragOver={(e) => e.preventDefault()}
                onClick={() => fileInputRef.current?.click()}
              >
                <input
                  ref={fileInputRef}
                  type="file"
                  accept=".csv,.json,.xlsx,.xls"
                  onChange={handleFileChange}
                  className="hidden"
                />

                {archivo ? (
                  <div className="flex flex-col items-center gap-2">
                    <HiDocumentText className="w-12 h-12 text-intel-accent" />
                    <p className="font-medium">{archivo.name}</p>
                    <p className="text-sm text-intel-text-secondary">
                      {(archivo.size / 1024).toFixed(2)} KB
                    </p>
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation()
                        setArchivo(null)
                        setResultado(null)
                      }}
                    >
                      Cambiar archivo
                    </Button>
                  </div>
                ) : (
                  <div className="flex flex-col items-center gap-2">
                    <HiUpload className="w-12 h-12 text-intel-text-secondary" />
                    <p className="font-medium">Arrastra un archivo aqui</p>
                    <p className="text-sm text-intel-text-secondary">
                      o haz clic para seleccionar
                    </p>
                    <p className="text-xs text-intel-text-secondary mt-2">
                      Formatos aceptados: CSV, JSON, Excel
                    </p>
                  </div>
                )}
              </div>

              <div className="flex gap-4">
                <Button
                  onClick={handleImport}
                  disabled={!archivo || importMutation.isPending}
                  className="flex-1"
                >
                  {importMutation.isPending ? (
                    <>
                      <Spinner size="sm" className="mr-2" />
                      Importando...
                    </>
                  ) : (
                    <>
                      <HiUpload className="w-4 h-4 mr-2" />
                      Importar Datos
                    </>
                  )}
                </Button>
                <Button
                  variant="secondary"
                  onClick={() => window.open(getPlantillaUrl(), '_blank')}
                >
                  Descargar Plantilla
                </Button>
              </div>
            </CardContent>
          </Card>

          {/* Results */}
          {resultado && (
            <Card>
              <CardHeader>
                <h3 className="font-semibold">Resultado de la Importacion</h3>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-2 gap-4 mb-4">
                  <div className="flex items-center gap-3 p-4 bg-green-500/10 rounded-lg border border-green-500/20">
                    <HiCheckCircle className="w-8 h-8 text-green-400" />
                    <div>
                      <p className="text-2xl font-bold text-green-400">{resultado.exitosos}</p>
                      <p className="text-sm text-intel-text-secondary">Registros exitosos</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-3 p-4 bg-red-500/10 rounded-lg border border-red-500/20">
                    <HiXCircle className="w-8 h-8 text-red-400" />
                    <div>
                      <p className="text-2xl font-bold text-red-400">{resultado.fallidos}</p>
                      <p className="text-sm text-intel-text-secondary">Registros fallidos</p>
                    </div>
                  </div>
                </div>

                {resultado.errores.length > 0 && (
                  <div className="bg-red-500/10 border border-red-500/20 rounded-lg p-4">
                    <p className="font-medium text-red-400 mb-2">Errores encontrados:</p>
                    <ul className="list-disc list-inside space-y-1 text-sm text-intel-text-secondary">
                      {resultado.errores.slice(0, 10).map((error, index) => (
                        <li key={index}>{error}</li>
                      ))}
                      {resultado.errores.length > 10 && (
                        <li>... y {resultado.errores.length - 10} errores mas</li>
                      )}
                    </ul>
                  </div>
                )}
              </CardContent>
            </Card>
          )}
        </div>

        {/* Instructions sidebar */}
        <div className="space-y-6">
          <Card>
            <CardHeader>
              <h3 className="font-semibold flex items-center gap-2">
                <HiInformationCircle className="w-5 h-5 text-intel-accent" />
                Instrucciones
              </h3>
            </CardHeader>
            <CardContent className="space-y-4 text-sm">
              <div>
                <p className="font-medium mb-1">Formato CSV</p>
                <p className="text-intel-text-secondary">
                  Primera fila debe contener los nombres de las columnas.
                  Separador: coma (,). Codificacion: UTF-8.
                </p>
              </div>
              <div>
                <p className="font-medium mb-1">Formato JSON</p>
                <p className="text-intel-text-secondary">
                  Array de objetos. Cada objeto representa un registro.
                </p>
              </div>
              <div>
                <p className="font-medium mb-1">Formato Excel</p>
                <p className="text-intel-text-secondary">
                  Primera fila debe contener los nombres de las columnas.
                  Solo se procesa la primera hoja.
                </p>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <h3 className="font-semibold">Campos Requeridos</h3>
            </CardHeader>
            <CardContent>
              {tipo === 'personas' && (
                <ul className="list-disc list-inside space-y-1 text-sm text-intel-text-secondary">
                  <li>nombres</li>
                  <li>apellidos</li>
                  <li>cedula (opcional)</li>
                  <li>nacionalidad</li>
                </ul>
              )}
              {tipo === 'empresas' && (
                <ul className="list-disc list-inside space-y-1 text-sm text-intel-text-secondary">
                  <li>razonSocial</li>
                  <li>ruc</li>
                  <li>paisRegistro</li>
                </ul>
              )}
              {tipo === 'vehiculos' && (
                <ul className="list-disc list-inside space-y-1 text-sm text-intel-text-secondary">
                  <li>placa</li>
                  <li>marca</li>
                  <li>modelo</li>
                </ul>
              )}
              {tipo === 'casos' && (
                <ul className="list-disc list-inside space-y-1 text-sm text-intel-text-secondary">
                  <li>codigo</li>
                  <li>titulo</li>
                  <li>fechaInicio</li>
                </ul>
              )}
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  )
}
