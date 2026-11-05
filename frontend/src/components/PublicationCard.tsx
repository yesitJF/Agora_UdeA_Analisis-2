import { Link } from "react-router"
import type { PublicacionResumen } from "../types"

export function PublicationCard({
  publicacion,
}: {
  publicacion: PublicacionResumen
}) {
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
      <p className="extracto">{publicacion.extracto}</p>
      <div className="tarjeta-pie">
        <span>{publicacion.totalComentarios} comentarios</span>
        <Link to={`/publicaciones/${publicacion.id}`}>Ver conversación</Link>
      </div>
    </article>
  )
}
