import { useState } from "react"
import { useNavigate } from "react-router"
import { BYTES_POR_MB, MATERIAL_FORMATOS, MATERIAL_MAX_MB } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { usePublicarMaterial } from "../hooks/useMateriales"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"
import { FieldError } from "./FieldError"
import { FileDropzone } from "./FileDropzone"

export function MaterialForm() {
  const {
    catalogos,
    publicar,
    cargandoCatalogos,
    errorCatalogos,
    reintentarCatalogos,
  } = usePublicarMaterial()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({
    titulo: "",
    descripcion: "",
    asignaturaId: "",
    programaId: "",
  })
  const [archivo, setArchivo] = useState<File | null>(null)
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [cargando, setCargando] = useState(false)

  const elegirArchivo = (file?: File) => {
    if (!file) return
    if (
      !MATERIAL_FORMATOS.includes(file.type) ||
      file.size > MATERIAL_MAX_MB * BYTES_POR_MB
    ) {
      setArchivo(null)
      return setErrores((actuales) => ({
        ...actuales,
        archivo: MENSAJES.archivoMaterial,
      }))
    }
    setErrores((actuales) => ({ ...actuales, archivo: "" }))
    setArchivo(file)
  }
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault()
    const nuevos: Record<string, string> = {}
    Object.entries(datos).forEach(([campo, valor]) => {
      if (!valor.trim()) nuevos[campo] = MENSAJES.requerido
    })
    if (!archivo) nuevos.archivo = MENSAJES.archivoMaterial
    if (Object.keys(nuevos).length) return setErrores(nuevos)
    const form = new FormData()
    Object.entries(datos).forEach(([campo, valor]) => form.append(campo, valor))
    form.append("archivo", archivo!)
    setCargando(true)
    setErrores({})
    try {
      await publicar(form)
      navigate("/material", { state: { mensaje: MENSAJES.materialPublicado } })
    } catch (error) {
      const err = error as ErrorApi
      setErrores({ ...err.campos, general: err.message })
    } finally {
      setCargando(false)
    }
  }
  return (
    <form className="tarjeta formulario-grande" onSubmit={enviar} noValidate>
      {errores.general && (
        <div className="alerta error" role="alert">
          {errores.general}
        </div>
      )}
      {errorCatalogos && (
        <div className="alerta error" role="alert">
          {errorCatalogos}{" "}
          <button type="button" onClick={reintentarCatalogos}>
            Reintentar
          </button>
        </div>
      )}
      <label htmlFor="titulo">Título del material</label>
      <input
        id="titulo"
        value={datos.titulo}
        onChange={(e) => setDatos({ ...datos, titulo: e.target.value })}
      />
      <FieldError id="titulo-error" mensaje={errores.titulo} />
      <div className="rejilla-campos">
        <div>
          <label htmlFor="programaId">Programa</label>
          <select
            id="programaId"
            disabled={cargandoCatalogos}
            value={datos.programaId}
            onChange={(e) => setDatos({ ...datos, programaId: e.target.value, asignaturaId: "" })}
          >
            <option value="">Selecciona</option>
            {catalogos.programas.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nombre}
              </option>
            ))}
          </select>
          <FieldError id="programa-error" mensaje={errores.programaId} />
        </div>
        <div>
          <label htmlFor="asignaturaId">Asignatura</label>
          <select
            id="asignaturaId"
            disabled={cargandoCatalogos}
            value={datos.asignaturaId}
            onChange={(e) =>
              setDatos({ ...datos, asignaturaId: e.target.value })
            }
          >
            <option value="">Selecciona</option>
            {catalogos.asignaturas
              .filter(
                (a) => !datos.programaId || String(a.programaId) === datos.programaId,
              )
              .map((a) => (
                <option key={a.id} value={a.id}>
                  {a.nombre}
                </option>
              ))}
          </select>
          <FieldError id="asignatura-error" mensaje={errores.asignaturaId} />
        </div>
      </div>
      <label htmlFor="descripcion">Descripción</label>
      <textarea
        id="descripcion"
        rows={5}
        value={datos.descripcion}
        onChange={(e) => setDatos({ ...datos, descripcion: e.target.value })}
      />
      <FieldError id="descripcion-error" mensaje={errores.descripcion} />
      <label>Archivo</label>
      <FileDropzone archivo={archivo} seleccionar={elegirArchivo} />
      <FieldError id="archivo-error" mensaje={errores.archivo} />
      <div className="acciones-formulario">
        <Button
          type="button"
          variante="secundario"
          onClick={() => navigate(-1)}
        >
          Cancelar
        </Button>
        <Button type="submit" cargando={cargando}>
          Publicar material
        </Button>
      </div>
    </form>
  )
}
