import type { Material } from "../types"
import { useState } from "react"
import { api, ErrorApi } from "../services/api"
import { Button } from "./Button"

export function MaterialCard({ material }: { material: Material }) {
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState("")
  const descargar = async () => {
    setCargando(true)
    setError("")
    try {
      const archivo = await api.descargarMaterial(material.id)
      const enlace = document.createElement("a")
      enlace.href = URL.createObjectURL(archivo.contenido)
      enlace.download = archivo.nombre
      enlace.click()
      URL.revokeObjectURL(enlace.href)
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
  return (
    <article className="tarjeta material-tarjeta">
      <span className="archivo-tipo">
        {material.tipoArchivo.replace(".", "").toUpperCase()}
      </span>
      <div>
        <p className="categoria">{material.asignatura}</p>
        <h2>{material.titulo}</h2>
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
      {error && <p className="error-campo">{error}</p>}
    </article>
  )
}
