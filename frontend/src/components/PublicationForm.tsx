import { useState } from "react"
import { useNavigate } from "react-router"
import { CATEGORIAS_PUBLICACION } from "../constants/catalogos"
import { PUBLICACION_TITULO_MAX } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { useCrearPublicacion } from "../hooks/usePublicaciones"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"
import { FieldError } from "./FieldError"

export function PublicationForm() {
  const { crearPublicacion } = useCrearPublicacion()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({
    titulo: "",
    contenido: "",
    categoria: "General",
  })
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [cargando, setCargando] = useState(false)
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault()
    const nuevos: Record<string, string> = {}
    if (!datos.titulo.trim()) nuevos.titulo = MENSAJES.requerido
    if (!datos.contenido.trim()) nuevos.contenido = MENSAJES.requerido
    if (Object.keys(nuevos).length) return setErrores(nuevos)
    setCargando(true)
    setErrores({})
    try {
      await crearPublicacion(datos)
      navigate("/", { state: { recargar: true } })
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
          {errores.general} Puedes corregirlo y reintentar.
        </div>
      )}
      <label htmlFor="titulo">
        Título{" "}
        <span>
          {datos.titulo.length}/{PUBLICACION_TITULO_MAX}
        </span>
      </label>
      <input
        id="titulo"
        maxLength={PUBLICACION_TITULO_MAX}
        value={datos.titulo}
        onChange={(e) => setDatos({ ...datos, titulo: e.target.value })}
      />
      <FieldError id="titulo-error" mensaje={errores.titulo} />
      <label htmlFor="categoria">Categoría</label>
      <select
        id="categoria"
        value={datos.categoria}
        onChange={(e) => setDatos({ ...datos, categoria: e.target.value })}
      >
        {CATEGORIAS_PUBLICACION.map((categoria) => (
          <option key={categoria}>{categoria}</option>
        ))}
      </select>
      <label htmlFor="contenido">Contenido</label>
      <textarea
        id="contenido"
        rows={10}
        value={datos.contenido}
        onChange={(e) => setDatos({ ...datos, contenido: e.target.value })}
      />
      <FieldError id="contenido-error" mensaje={errores.contenido} />
      <div className="acciones-formulario">
        <Button
          type="button"
          variante="secundario"
          onClick={() => navigate(-1)}
        >
          Cancelar
        </Button>
        <Button type="submit" cargando={cargando}>
          Publicar
        </Button>
      </div>
    </form>
  )
}
