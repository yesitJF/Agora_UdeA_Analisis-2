import type { Comentario } from "../types"

export function CommentList({ comentarios }: { comentarios: Comentario[] }) {
  return (
    <div className="comentarios-lista">
      {comentarios.map((comentario) => (
        <article key={comentario.id} className="comentario">
          <span className="avatar">
            {comentario.autor.nombre.charAt(0).toUpperCase()}
          </span>
          <div>
            <div className="comentario-meta">
              <strong>{comentario.autor.nombre}</strong>
              <time>
                {new Date(comentario.fecha).toLocaleDateString("es-CO", {
                  dateStyle: "medium",
                })}
              </time>
            </div>
            <p>{comentario.contenido}</p>
          </div>
        </article>
      ))}
    </div>
  )
}
