import { Link, useLocation } from "react-router"
import { CommunityCard } from "../components/CommunityCard"
import { DataState } from "../components/DataState"
import { PageHeader } from "../components/PageHeader"
import { MENSAJES } from "../constants/mensajes"
import { useComunidades } from "../hooks/useComunidades"

export function CommunitiesPage() {
  const datos = useComunidades()
  const mensaje = (useLocation().state as { mensaje?: string } | null)?.mensaje
  return (
    <>
      <PageHeader
        eyebrow="Encuentra tu gente"
        titulo="Comunidades"
        descripcion="Conecta alrededor de carreras, intereses, proyectos y actividades."
        accion={
          <Link className="boton boton-primario" to="/comunidades/nueva">
            Crear comunidad
          </Link>
        }
      />
      {mensaje && <div className="alerta exito">{mensaje}</div>}
      <DataState
        cargando={datos.cargando}
        error={datos.error}
        vacio={!datos.comunidades.length}
        mensajeVacio={MENSAJES.sinComunidades}
        reintentar={datos.reintentar}
      >
        <div className="rejilla-tarjetas">
          {datos.comunidades.map((comunidad) => (
            <CommunityCard
              key={comunidad.id}
              comunidad={comunidad}
              unirse={datos.unirse}
            />
          ))}
        </div>
      </DataState>
    </>
  )
}
