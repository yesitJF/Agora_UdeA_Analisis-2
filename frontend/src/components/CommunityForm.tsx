import { useState } from "react"
import { useNavigate } from "react-router"
import { TIPOS_COMUNIDAD } from "../constants/catalogos"
import { COMUNIDAD_DESCRIPCION_MAX } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { useCrearComunidad } from "../hooks/useComunidades"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"
import { FieldError } from "./FieldError"

export function CommunityForm() {
  const { crear } = useCrearComunidad()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({
    nombre: "",
    descripcion: "",
    tipo: "Carrera",
  })
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [cargando, setCargando] = useState(false)
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault()
    const nuevos: Record<string, string> = {}
    if (!datos.nombre.trim()) nuevos.nombre = MENSAJES.requerido
    if (!datos.descripcion.trim()) nuevos.descripcion = MENSAJES.requerido
    if (Object.keys(nuevos).length) return setErrores(nuevos)
    setCargando(true)
    try {
      await crear(datos)
      navigate("/comunidades", { state: { mensaje: MENSAJES.comunidadCreada } })
    } catch (error) {
      const err = error as ErrorApi
      setErrores({ ...err.campos, general: err.message })
    } finally {
      setCargando(false)
    }
  }
  return (
    <form className="tarjeta formulario-grande" onSubmit={enviar}>
      {errores.general && (
        <div className="alerta error" role="alert">
          {errores.general}
        </div>
      )}
      <label htmlFor="nombre">Nombre de la comunidad</label>
      <input
        id="nombre"
        value={datos.nombre}
        onChange={(e) => setDatos({ ...datos, nombre: e.target.value })}
      />
      <FieldError id="nombre-error" mensaje={errores.nombre} />
      <label htmlFor="tipo">Tipo</label>
      <select
        id="tipo"
        value={datos.tipo}
        onChange={(e) => setDatos({ ...datos, tipo: e.target.value })}
      >
        {TIPOS_COMUNIDAD.map((tipo) => (
          <option key={tipo}>{tipo}</option>
        ))}
      </select>
      <label htmlFor="descripcion">
        Descripción{" "}
        <span>
          {datos.descripcion.length}/{COMUNIDAD_DESCRIPCION_MAX}
        </span>
      </label>
      <textarea
        id="descripcion"
        rows={6}
        maxLength={COMUNIDAD_DESCRIPCION_MAX}
        value={datos.descripcion}
        onChange={(e) => setDatos({ ...datos, descripcion: e.target.value })}
      />
      <FieldError id="descripcion-error" mensaje={errores.descripcion} />
      <div className="acciones-formulario">
        <Button
          type="button"
          variante="secundario"
          onClick={() => navigate(-1)}
        >
          Cancelar
        </Button>
        <Button type="submit" cargando={cargando}>
          Crear comunidad
        </Button>
      </div>
    </form>
  )
}
