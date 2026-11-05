import { useState } from "react"
import { Link } from "react-router"
import { Button } from "../components/Button"
import { DataState } from "../components/DataState"
import { PageHeader } from "../components/PageHeader"
import { PublicationCard } from "../components/PublicationCard"
import { CATEGORIAS_PUBLICACION } from "../constants/catalogos"
import { MENSAJES } from "../constants/mensajes"
import { usePublicaciones } from "../hooks/usePublicaciones"

export function HomePage() {
  const [categoria, setCategoria] = useState("")
  const datos = usePublicaciones(categoria)
  return (
    <>
      <PageHeader
        eyebrow="Conversaciones recientes"
        titulo="Lo que pasa en la UdeA"
        descripcion="Ideas, preguntas y oportunidades compartidas por nuestra comunidad."
        accion={
          <Link className="boton boton-primario" to="/publicaciones/nueva">
            Crear publicación
          </Link>
        }
      />
      <div className="filtros" aria-label="Filtrar por categoría">
        <button
          className={!categoria ? "activo" : ""}
          onClick={() => setCategoria("")}
        >
          Todas
        </button>
        {CATEGORIAS_PUBLICACION.map((item) => (
          <button
            key={item}
            className={categoria === item ? "activo" : ""}
            onClick={() => setCategoria(item)}
          >
            {item}
          </button>
        ))}
      </div>
      <DataState
        cargando={datos.cargando}
        error={datos.error}
        vacio={!datos.publicaciones.length}
        mensajeVacio={MENSAJES.sinPublicaciones}
        reintentar={datos.reintentar}
      >
        <div className="lista">
          {datos.publicaciones.map((publicacion) => (
            <PublicationCard key={publicacion.id} publicacion={publicacion} />
          ))}
        </div>
        {datos.hayMas && (
          <div className="centrado">
            <Button
              variante="secundario"
              cargando={datos.cargandoMas}
              onClick={datos.cargarMas}
            >
              Cargar más
            </Button>
          </div>
        )}
      </DataState>
    </>
  )
}
