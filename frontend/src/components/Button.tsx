import type { ButtonHTMLAttributes, ReactNode } from "react"

interface Props extends ButtonHTMLAttributes<HTMLButtonElement> {
  children: ReactNode
  cargando?: boolean
  variante?: "primario" | "secundario" | "peligro"
}

export function Button({
  children,
  cargando,
  variante = "primario",
  className = "",
  ...props
}: Props) {
  return (
    <button
      {...props}
      disabled={cargando || props.disabled}
      className={`boton boton-${variante} ${className}`}
    >
      {cargando ? "Procesando…" : children}
    </button>
  )
}
