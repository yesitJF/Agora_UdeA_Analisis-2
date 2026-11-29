import { useState } from "react"
import { api } from "../services/api"
import { obtenerSesion } from "../services/api/session"
import { Link } from "react-router"
import type { PublicacionResumen } from "../types"

export function PublicationCard({
  publicacion, actualizar,
}: {
  actualizar: () => void
  publicacion: PublicacionResumen
}) {
  const [error,setError] = useState("")
  const eliminar = async () => {
    if (!window.confirm("¿Eliminar esta publicación y sus comentarios? Esta acción no se puede deshacer.")) return
    try { await api.eliminarPublicacion(publicacion.id); actualizar() }
    catch (e) { setError((e as Error).message) }
  }
  return (
    <article className="tarjeta publicacion-tarjeta">
      <div className="meta">
        <span className="avatar">
          {publicacion.autor.nombre.charAt(0).toUpperCase()}
        </span>
        <div>
          <strong>{publicacion.autor.nombre}</strong>
          <span>
            {new Date(publicacion.fecha).toLocaleDateString("es-CO", {
              dateStyle: "medium",
            })}
          </span>
        </div>
        <span className="categoria">{publicacion.categoria}</span>
      </div>
      <h2><Link to={`/publicaciones/${publicacion.id}`}>{publicacion.titulo}</Link></h2>
      {publicacion.area && <p>{publicacion.area} · {publicacion.estadoProyecto}</p>}
      <p className="extracto">{publicacion.extracto}</p>
      <div className="tarjeta-pie">
        {publicacion.autor.id === obtenerSesion()?.usuario.id && <button onClick={eliminar}>Eliminar</button>}
        {error && <span role="alert">{error}</span>}
        <span>{publicacion.totalComentarios} comentarios</span>
        <Link to={`/publicaciones/${publicacion.id}`}>Ver conversación</Link>
      </div>
    </article>
  )
}
