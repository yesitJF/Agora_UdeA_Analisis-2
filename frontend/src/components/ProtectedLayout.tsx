import { Navigate, Outlet, useLocation } from "react-router"
import { obtenerSesion } from "../services/api/session"
import { Header } from "./Header"

export function ProtectedLayout() {
  const location = useLocation()
  if (!obtenerSesion())
    return <Navigate to="/login" replace state={{ from: location.pathname }} />

  return (
    <>
      <Header />
      <main className="contenedor contenido">
        <Outlet />
      </main>
    </>
  )
}
