import { useLocation } from "react-router"
import { AuthLayout } from "../components/AuthLayout"
import { LoginForm } from "../components/LoginForm"

export function LoginPage() {
  const mensaje = (useLocation().state as { mensaje?: string } | null)?.mensaje
  return (
    <AuthLayout
      titulo="Bienvenido de vuelta"
      texto="Ingresa con tu correo institucional para continuar."
    >
      {mensaje && (
        <div className="alerta exito" role="status">
          {mensaje}
        </div>
      )}
      <LoginForm />
    </AuthLayout>
  )
}
