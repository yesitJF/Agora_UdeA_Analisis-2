import type { ReactNode } from "react"

export function PageHeader({
  eyebrow,
  titulo,
  descripcion,
  accion,
}: {
  eyebrow: string
  titulo: string
  descripcion: string
  accion?: ReactNode
}) {
  return (
    <div className="encabezado-pagina">
      <div>
        <span className="eyebrow">{eyebrow}</span>
        <h1>{titulo}</h1>
        <p>{descripcion}</p>
      </div>
      {accion}
    </div>
  )
}
