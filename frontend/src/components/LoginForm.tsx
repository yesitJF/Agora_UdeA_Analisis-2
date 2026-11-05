import { useState } from "react"
import { Link, useNavigate } from "react-router"
import { MENSAJES } from "../constants/mensajes"
import { useAuth } from "../hooks/useAuth"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"
import { FieldError } from "./FieldError"

export function LoginForm() {
  const { iniciarSesion } = useAuth()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({ correo: "", contrasena: "" })
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [cargando, setCargando] = useState(false)
  const enviar = async (evento: React.FormEvent) => {
    evento.preventDefault()
    const nuevos: Record<string, string> = {}
    if (!datos.correo) nuevos.correo = MENSAJES.requerido
    if (!datos.contrasena) nuevos.contrasena = MENSAJES.requerido
    if (Object.keys(nuevos).length) return setErrores(nuevos)
    setCargando(true)
    setErrores({})
    try {
      await iniciarSesion(datos.correo, datos.contrasena)
      navigate("/")
    } catch (e) {
      const error = e as ErrorApi
      const mensaje =
        error.estado === 423
          ? MENSAJES.bloqueo
          : error.estado === 403
            ? MENSAJES.suspendida
            : MENSAJES.credenciales
      setErrores({ general: mensaje })
    } finally {
      setCargando(false)
    }
  }
  return (
    <form onSubmit={enviar} noValidate>
      {errores.general && (
        <div className="alerta error" role="alert">
          {errores.general}
        </div>
      )}
      <label htmlFor="correo">Correo institucional</label>
      <input
        id="correo"
        type="email"
        autoComplete="email"
        value={datos.correo}
        onChange={(e) => setDatos({ ...datos, correo: e.target.value })}
        aria-describedby="correo-error"
      />
      <FieldError id="correo-error" mensaje={errores.correo} />
      <label htmlFor="contrasena">Contraseña</label>
      <input
        id="contrasena"
        type="password"
        autoComplete="current-password"
        value={datos.contrasena}
        onChange={(e) => setDatos({ ...datos, contrasena: e.target.value })}
        aria-describedby="contrasena-error"
      />
      <FieldError id="contrasena-error" mensaje={errores.contrasena} />
      <Button type="submit" cargando={cargando} className="ancho">
        Iniciar sesión
      </Button>
      <p className="alternativa">
        ¿Aún no tienes cuenta? <Link to="/registro">Crear una cuenta</Link>
      </p>
    </form>
  )
}
