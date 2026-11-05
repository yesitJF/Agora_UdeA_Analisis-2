import { useState } from "react"
import { MENSAJES } from "../constants/mensajes"
import type { Comunidad } from "../types"
import { Button } from "./Button"

export function CommunityCard({
  comunidad,
  unirse,
}: {
  comunidad: Comunidad
  unirse: (id: string) => Promise<void>
}) {
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState("")
  const manejarUnion = async () => {
    setCargando(true)
    setError("")
    try {
      await unirse(comunidad.id)
    } catch (e) {
      setError(e instanceof Error ? e.message : MENSAJES.errorUnion)
    } finally {
      setCargando(false)
    }
  }
  return (
    <article className="tarjeta comunidad-tarjeta">
      <span className="categoria">{comunidad.tipo}</span>
      <h2>{comunidad.nombre}</h2>
      <p>{comunidad.descripcion}</p>
      <div className="tarjeta-pie">
        <span>{comunidad.totalMiembros} miembros</span>
        {comunidad.soyMiembro ? (
          <span className="miembro">Miembro</span>
        ) : (
          <Button
            variante="secundario"
            cargando={cargando}
            onClick={manejarUnion}
          >
            Unirme
          </Button>
        )}
      </div>
      {error && <p className="error-campo">{error}</p>}
    </article>
  )
}
