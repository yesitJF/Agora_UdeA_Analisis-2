import { useState } from "react"
import { Link, useNavigate } from "react-router"
import { CONTRASENA_MIN } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { useAuth, useProgramas } from "../hooks/useAuth"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"
import { FieldError } from "./FieldError"

export function RegisterForm() {
  const { registrarUsuario } = useAuth()
  const {
    programas,
    cargando: cargandoProgramas,
    error,
    reintentar,
  } = useProgramas()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({
    nombreCompleto: "",
    correo: "",
    programaId: "",
    contrasena: "",
  })
  const [mostrar, setMostrar] = useState(false)
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [cargando, setCargando] = useState(false)
  const enviar = async (evento: React.FormEvent) => {
    evento.preventDefault()
    const nuevos: Record<string, string> = {}
    Object.entries(datos).forEach(([campo, valor]) => {
      if (!valor.trim()) nuevos[campo] = MENSAJES.requerido
    })
    if (datos.contrasena && datos.contrasena.length < CONTRASENA_MIN)
      nuevos.contrasena = MENSAJES.contrasena
    if (Object.keys(nuevos).length) return setErrores(nuevos)
    setCargando(true)
    setErrores({})
    try {
      await registrarUsuario(datos)
      navigate("/login", { state: { mensaje: MENSAJES.registroExitoso } })
    } catch (e) {
      const err = e as ErrorApi
      setErrores({ ...err.campos, general: err.message })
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
      {error && (
        <div className="alerta error">
          {error}{" "}
          <button type="button" onClick={reintentar}>
            Reintentar
          </button>
        </div>
      )}
      <label htmlFor="nombreCompleto">Nombre completo</label>
      <input
        id="nombreCompleto"
        autoComplete="name"
        value={datos.nombreCompleto}
        onChange={(e) => setDatos({ ...datos, nombreCompleto: e.target.value })}
      />
      <FieldError id="nombre-error" mensaje={errores.nombreCompleto} />
      <label htmlFor="correo">Correo institucional</label>
      <input
        id="correo"
        type="email"
        autoComplete="email"
        value={datos.correo}
        onChange={(e) => setDatos({ ...datos, correo: e.target.value })}
      />
      <FieldError id="correo-error" mensaje={errores.correo} />
      <label htmlFor="programaId">Programa académico</label>
      <select
        id="programaId"
        disabled={cargandoProgramas}
        value={datos.programaId}
        onChange={(e) => setDatos({ ...datos, programaId: e.target.value })}
      >
        <option value="">Selecciona tu programa</option>
        {programas.map((p) => (
          <option key={p.id} value={p.id}>
            {p.nombre}
          </option>
        ))}
      </select>
      <FieldError id="programa-error" mensaje={errores.programaId} />
      <label htmlFor="contrasena">Contraseña</label>
      <div className="campo-con-accion">
        <input
          id="contrasena"
          type={mostrar ? "text" : "password"}
          autoComplete="new-password"
          value={datos.contrasena}
          onChange={(e) => setDatos({ ...datos, contrasena: e.target.value })}
        />
        <button type="button" onClick={() => setMostrar(!mostrar)}>
          {mostrar ? "Ocultar" : "Mostrar"}
        </button>
      </div>
      <FieldError id="contrasena-error" mensaje={errores.contrasena} />
      <Button type="submit" cargando={cargando} className="ancho">
        Crear cuenta
      </Button>
      <p className="alternativa">
        ¿Ya tienes cuenta? <Link to="/login">Iniciar sesión</Link>
      </p>
    </form>
  )
}
