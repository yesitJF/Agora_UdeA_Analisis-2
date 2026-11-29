import { useState } from "react"
import { HomePage } from "./HomePage"
import { MaterialsPage } from "./MaterialsPage"
import { Button } from "../components/Button"
import { DataState } from "../components/DataState"
import { PageHeader } from "../components/PageHeader"
import { ProfileForm } from "../components/ProfileForm"
import { MENSAJES } from "../constants/mensajes"
import { usePerfil } from "../hooks/usePerfil"
import { urlApi } from "../services/api"

export function ProfilePage() {
  const datos = usePerfil()
  const [editando, setEditando] = useState(false)
  return (
    <div className="pagina-angosta">
      <PageHeader
        eyebrow="Tu identidad en Ágora"
        titulo="Mi perfil"
        descripcion="Presenta quién eres y los temas que te interesa compartir."
      />
      <DataState
        cargando={datos.cargando}
        error={datos.error}
        vacio={!datos.perfil}
        mensajeVacio={MENSAJES.perfilVacio}
        reintentar={datos.reintentar}
      >
        {datos.perfil &&
          (editando ? (
            <ProfileForm
              perfil={datos.perfil}
              programas={datos.programas}
              actualizar={datos.actualizar}
              cancelar={() => setEditando(false)}
            />
          ) : (
            <article className="tarjeta perfil-tarjeta">
              {datos.perfil.fotoUrl ? (
                <img
                  src={urlApi(datos.perfil.fotoUrl)}
                  alt=""
                  className="foto-perfil"
                />
              ) : (
                <span className="foto-perfil inicial">
                  {datos.perfil.nombre.charAt(0).toUpperCase()}
                </span>
              )}
              <div className="perfil-principal">
                <span className="eyebrow">Estudiante UdeA</span>
                <h2>{datos.perfil.nombre}</h2>
                <p>
                  {typeof datos.perfil.programa === "string"
                    ? datos.perfil.programa
                    : datos.perfil.programa.nombre}{" "}
                  · Semestre {datos.perfil.semestre}
                </p>
              </div>
              <Button variante="secundario" onClick={() => setEditando(true)}>
                Editar perfil
              </Button>
              <div className="perfil-detalle">
                <h3>Sobre mí</h3>
                <p>
                  {datos.perfil.descripcion ||
                    "Aún no has agregado una descripción."}
                </p>
                <h3>Intereses</h3>
                <div className="intereses">
                  {datos.perfil.intereses.map((interes) => (
                    <span key={interes}>{interes}</span>
                  ))}
                </div>
              </div>
            </article>
          ))}
      </DataState>
      <HomePage propias />
      <MaterialsPage propias />
    </div>
  )
}
