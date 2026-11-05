import type { ReactNode } from "react"
import { MENSAJES } from "../constants/mensajes"
import { Button } from "./Button"

interface Props {
  cargando: boolean
  error: string
  vacio: boolean
  mensajeVacio: string
  reintentar: () => void
  children: ReactNode
}

export function DataState({
  cargando,
  error,
  vacio,
  mensajeVacio,
  reintentar,
  children,
}: Props) {
  if (cargando)
    return (
      <div className="estado" role="status">
        <span className="cargador" />
        <p>Cargando contenido…</p>
      </div>
    )
  if (error)
    return (
      <div className="estado">
        <p className="estado-titulo">{MENSAJES.errorTitulo}</p>
        <p>{error}</p>
        <Button variante="secundario" onClick={reintentar}>
          Reintentar
        </Button>
      </div>
    )
  if (vacio)
    return (
      <div className="estado">
        <p className="estado-titulo">Este espacio está listo para crecer</p>
        <p>{mensajeVacio}</p>
      </div>
    )
  return children
}
