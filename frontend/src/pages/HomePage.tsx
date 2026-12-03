import { BUSQUEDA_MIN } from "../constants/limites"
import { useState } from "react"
import { areas, estadosProyecto } from "../constants/publicaciones"
import { Link, useLocation } from "react-router"
import { Button } from "../components/Button"
import { DataState } from "../components/DataState"
import { PageHeader } from "../components/PageHeader"
import { PublicationCard } from "../components/PublicationCard"
import { CATEGORIAS_PUBLICACION } from "../constants/catalogos"
import { MENSAJES } from "../constants/mensajes"
import { usePublicaciones } from "../hooks/usePublicaciones"

export function HomePage({ seccion = "", propias = false }: { seccion?: string; propias?: boolean }) {
  const [texto,setTexto] = useState("")
  const [q,setQ] = useState("")
  const [area,setArea] = useState("")
  const [estado,setEstado] = useState("")
  const mensaje = useLocation().state?.mensaje
  const [categoria, setCategoria] = useState("")
  const datos = usePublicaciones(seccion || categoria, q, propias, area, estado, seccion === "Anuncio")
  return (
    <>
      {propias ? <h2 className="titulo-perfil">Mis publicaciones</h2> : <PageHeader
        eyebrow={seccion ? "Tablero estudiantil" : "Conversaciones recientes"}
        titulo={({ Anuncio: "Anuncios vigentes", Proyecto: "Proyectos estudiantiles", "Producto o servicio": "Productos y servicios" }[seccion] || "Lo que pasa en la UdeA")}
        descripcion={seccion === "Anuncio" ? "Eventos y convocatorias que todavía están vigentes." : seccion === "Proyecto" ? "Explora iniciativas por área y conoce los perfiles que buscan." : seccion ? "Productos y servicios ofrecidos por estudiantes." : "Ideas, preguntas y oportunidades compartidas por nuestra comunidad."}
        accion={
          <Link className="boton boton-primario" to={`/publicaciones/nueva?categoria=${encodeURIComponent(seccion || categoria)}`}>
            Crear publicación
          </Link>
        }
      />}
      {mensaje && !propias && <div className="alerta exito" role="status">{mensaje}</div>}
      <form className="filtros-select" onSubmit={e => { e.preventDefault(); setQ(texto.trim()) }}>
        <label>Buscar en título o contenido
          <input type="search" value={texto} minLength={BUSQUEDA_MIN} onChange={e=>{setTexto(e.target.value); e.target.setCustomValidity(e.target.value.trim().length>0 && e.target.value.trim().length < BUSQUEDA_MIN ? "Ingresa al menos 3 caracteres." : ""); if (!e.target.value) setQ("")}} />
        </label>
        <Button type="submit">Buscar</Button>
      </form>
      {seccion === "Proyecto" && <div className="filtros-select">
        <label>Área de conocimiento<select value={area} onChange={e=>setArea(e.target.value)}><option value="">Todas</option>{areas.map(a=><option key={a}>{a}</option>)}</select></label>
        <label>Estado<select value={estado} onChange={e=>setEstado(e.target.value)}><option value="">Todos</option>{estadosProyecto.map(s=><option key={s}>{s}</option>)}</select></label>
      </div>}
      {!seccion && <div className="filtros" aria-label="Filtrar por categoría">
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
      </div>}
      <DataState
        cargando={datos.cargando}
        error={datos.error}
        vacio={!datos.publicaciones.length}
        mensajeVacio={q ? "No se encontraron resultados. Revisa los términos ingresados." : seccion === "Anuncio" ? "No hay anuncios vigentes." : seccion === "Proyecto" ? "No hay proyectos para mostrar." : MENSAJES.sinPublicaciones}
        reintentar={datos.reintentar}
      >
        <div className="lista">
          {datos.publicaciones.map((publicacion) => (
            <PublicationCard key={publicacion.id} publicacion={publicacion} actualizar={datos.reintentar} />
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
