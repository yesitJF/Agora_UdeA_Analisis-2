import { useState } from "react"
import { useNavigate, useParams } from "react-router"
import { Button } from "../components/Button"
import { CommentForm } from "../components/CommentForm"
import { CommentList } from "../components/CommentList"
import { DataState } from "../components/DataState"
import { MENSAJES } from "../constants/mensajes"
import { useComentarios } from "../hooks/useComentarios"
import { usePublicacion } from "../hooks/usePublicaciones"

export function PublicationDetailPage() {
  const id = useParams().id ?? ""
  const navigate = useNavigate()
  const detalle = usePublicacion(id)
  const comentarios = useComentarios(id)
  const [eliminando, setEliminando] = useState(false)
  const [menuAbierto, setMenuAbierto] = useState(false)
  const eliminar = async () => {
    if (
      !window.confirm(
        "¿Eliminar esta publicación? También se eliminarán todos sus comentarios.",
      )
    )
      return
    setEliminando(true)
    await detalle.eliminar()
    navigate("/")
  }
  return (
    <div className="pagina-angosta">
      <DataState
        cargando={detalle.cargando}
        error={detalle.error}
        vacio={!detalle.publicacion}
        mensajeVacio={MENSAJES.publicacionNoExiste}
        reintentar={detalle.reintentar}
      >
        {detalle.publicacion && (
          <>
            <article className="tarjeta detalle-publicacion">
              <div className="meta">
                <span className="avatar">
                  {detalle.publicacion.autor.nombre.charAt(0).toUpperCase()}
                </span>
                <div>
                  <strong>{detalle.publicacion.autor.nombre}</strong>
                  <span>
                    {new Date(detalle.publicacion.fecha).toLocaleDateString(
                      "es-CO",
                      { dateStyle: "long" },
                    )}
                  </span>
                </div>
                <span className="categoria">
                  {detalle.publicacion.categoria}
                </span>
              </div>
              {detalle.publicacion.esMia && (
                <div className="menu-propio">
                  <button
                    className="menu-puntos"
                    aria-label="Opciones de la publicación"
                    aria-expanded={menuAbierto}
                    onClick={() => setMenuAbierto(!menuAbierto)}
                  >
                    <span />
                    <span />
                    <span />
                  </button>
                  {menuAbierto && (
                    <div className="menu-desplegable">
                      <Button
                        variante="peligro"
                        cargando={eliminando}
                        onClick={eliminar}
                      >
                        Eliminar
                      </Button>
                    </div>
                  )}
                </div>
              )}
              <h1>{detalle.publicacion.titulo}</h1>
              <p className="contenido-publicacion">
                {detalle.publicacion.contenido}
              </p>
            </article>
            <section className="tarjeta seccion-comentarios">
              <h2>Conversación</h2>
              <DataState
                cargando={comentarios.cargando}
                error={comentarios.error}
                vacio={!comentarios.comentarios.length}
                mensajeVacio={MENSAJES.sinComentarios}
                reintentar={comentarios.reintentar}
              >
                <CommentList comentarios={comentarios.comentarios} />
              </DataState>
              <CommentForm crear={comentarios.crear} />
            </section>
          </>
        )}
      </DataState>
    </div>
  )
}
