import { Link } from "react-router"
import { obtenerSesion } from "../services/api/session"
import type { Material } from "../types"
import { useState } from "react"
import { api, ErrorApi } from "../services/api"
import { Button } from "./Button"

export function MaterialCard({ material, detalle = false, actualizar }: { material: Material; detalle?: boolean; actualizar: () => void }) {
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState("")
  const descargar = async () => {
    setCargando(true)
    setError("")
    try {
      const archivo = await api.descargarMaterial(material.id)
      const enlace = document.createElement("a")
      enlace.href = URL.createObjectURL(archivo.contenido)
      enlace.download = material.nombreArchivo || archivo.nombre
      document.body.appendChild(enlace)
      enlace.click()
      enlace.remove()
      window.setTimeout(() => URL.revokeObjectURL(enlace.href), 1000)
    } catch (e) {
      setError(
        e instanceof ErrorApi
          ? e.message
          : "No fue posible descargar el material.",
      )
    } finally {
      setCargando(false)
    }
  }
  async function eliminar() {
    if (!window.confirm("¿Eliminar este material y su archivo? Esta acción no se puede deshacer.")) return
    setCargando(true)
    try { await api.eliminarMaterial(material.id); actualizar() }
    catch (e) { setError((e as Error).message) } finally { setCargando(false) }
  }
  return (
    <article className="tarjeta material-tarjeta">
      <span className="archivo-tipo">
        {material.nombreArchivo.split(".").pop()?.toUpperCase()}
      </span>
      <div>
        <p className="categoria">{material.asignatura}</p>
        {detalle ? <h1>{material.titulo}</h1> : <h2><Link to={`/material/${material.id}`}>{material.titulo}</Link></h2>}
        {detalle && <><p>{material.descripcion}</p><p>{material.programa}</p><p>{material.nombreArchivo} · {Math.ceil(material.tamanoBytes / 1024)} KB</p></>}
        <p>Compartido por {material.autor.nombre}</p>
      </div>
      <time>
        {new Date(material.fecha).toLocaleDateString("es-CO", {
          dateStyle: "medium",
        })}
      </time>
      <Button variante="secundario" cargando={cargando} onClick={descargar}>
        Descargar
      </Button>
      {material.autor.id === obtenerSesion()?.usuario.id && <Button variante="peligro" disabled={cargando} onClick={eliminar}>Eliminar</Button>}
      {error && <p className="error-campo">{error}</p>}
    </article>
  )
}
