import { Link } from "react-router"

export function Brand() {
  return (
    <Link to="/" className="marca" aria-label="Ágora UdeA, ir al inicio">
      <span className="marca-sello">A</span>
      <span>
        <strong>Ágora</strong>
        <small>Universidad de Antioquia</small>
      </span>
    </Link>
  )
}
