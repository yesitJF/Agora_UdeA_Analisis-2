import { AuthLayout } from "../components/AuthLayout"
import { RegisterForm } from "../components/RegisterForm"

export function RegisterPage() {
  return (
    <AuthLayout
      titulo="Crea tu cuenta"
      texto="Tu espacio para aprender, compartir y conectar con la comunidad UdeA."
    >
      <RegisterForm />
    </AuthLayout>
  )
}
