import { NavLink, useNavigate } from "react-router"
import { useAuth } from "../hooks/useAuth"
import { Brand } from "./Brand"

const enlaces = [
  { to: "/", texto: "Inicio" },
  { to: "/anuncios", texto: "Anuncios" },
  { to: "/proyectos", texto: "Proyectos" },
  { to: "/ofertas", texto: "Ofertas" },
  { to: "/material", texto: "Material académico" },
  { to: "/comunidades", texto: "Comunidades" },
]

export function Header() {
  const { sesion, cerrarSesion } = useAuth()
  const navigate = useNavigate()

  const salir = async () => {
    await cerrarSesion()
    navigate("/login")
  }

  return (
    <header className="cabecera">
      <div className="contenedor cabecera-interior">
        <Brand />
        <nav aria-label="Navegación principal" className="navegacion">
          {enlaces.map((enlace) => (
            <NavLink key={enlace.to} to={enlace.to} end={enlace.to === "/"}>
              {enlace.texto}
            </NavLink>
          ))}
          {sesion?.usuario.tipo === "ADMINISTRADOR" && <NavLink to="/admin">Administración</NavLink>}
        </nav>
        <div className="usuario-menu">
          <NavLink to="/perfil" className="perfil-enlace">
            <span className="avatar-mini">
              {sesion?.usuario.nombre.charAt(0).toUpperCase()}
            </span>
            <span>Mi perfil</span>
          </NavLink>
          <button onClick={salir} className="salir">
            Cerrar sesión
          </button>
        </div>
      </div>
    </header>
  )
}
