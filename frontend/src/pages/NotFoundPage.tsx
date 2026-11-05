import { Link } from "react-router"

export function NotFoundPage() {
  return (
    <main className="estado pagina-404">
      <span className="eyebrow">Error 404</span>
      <h1>Esta página no existe</h1>
      <p>Vuelve al inicio para seguir explorando Ágora UdeA.</p>
      <Link to="/" className="boton boton-primario">
        Ir al inicio
      </Link>
    </main>
  )
}
