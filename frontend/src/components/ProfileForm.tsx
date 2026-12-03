import { useState } from "react"
import {
  BYTES_POR_MB,
  FOTO_FORMATOS,
  FOTO_PERFIL_MAX_MB,
  PERFIL_DESCRIPCION_MAX,
} from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { ErrorApi } from "../services/api"
import type { Perfil, Programa } from "../types"
import { Button } from "./Button"
import { FieldError } from "./FieldError"

export function ProfileForm({
  perfil,
  programas,
  actualizar,
  cancelar,
}: {
  perfil: Perfil
  programas: Programa[]
  actualizar: (datos: FormData) => Promise<void>
  cancelar: () => void
}) {
  const programaActual =
    typeof perfil.programa === "string" ? "" : perfil.programa.id
  const [datos, setDatos] = useState({
    nombre: perfil.nombre,
    programaId: programaActual,
    semestre: String(perfil.semestre),
    intereses: perfil.intereses.join(", "),
    descripcion: perfil.descripcion,
  })
  const [foto, setFoto] = useState<File | null>(null)
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [mensaje, setMensaje] = useState("")
  const [cargando, setCargando] = useState(false)
  const seleccionarFoto = (file?: File) => {
    if (!file) return
    if (
      !FOTO_FORMATOS.includes(file.type) ||
      file.size > FOTO_PERFIL_MAX_MB * BYTES_POR_MB
    )
      return setErrores({ ...errores, foto: MENSAJES.archivoFoto })
    setFoto(file)
    setErrores({ ...errores, foto: "" })
  }
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault()
    const form = new FormData()
    Object.entries(datos).forEach(([campo, valor]) => form.append(campo, valor))
    if (foto) form.append("foto", foto)
    setCargando(true)
    setMensaje("")
    try {
      await actualizar(form)
      setMensaje(MENSAJES.perfilActualizado)
    } catch (error) {
      const err = error as ErrorApi
      setErrores({ ...err.campos, general: err.message })
    } finally {
      setCargando(false)
    }
  }
  return (
    <form className="tarjeta formulario-grande" onSubmit={enviar}>
      {mensaje && (
        <div className="alerta exito" role="status">
          {mensaje}
        </div>
      )}
      {errores.general && (
        <div className="alerta error" role="alert">
          {errores.general}
        </div>
      )}
      <label htmlFor="nombre">Nombre completo</label>
      <input
        id="nombre"
        value={datos.nombre}
        onChange={(e) => setDatos({ ...datos, nombre: e.target.value })}
      />
      <FieldError id="nombre-error" mensaje={errores.nombre} />
      <div className="rejilla-campos">
        <div>
          <label htmlFor="programaId">Programa</label>
          <select
            id="programaId"
            value={datos.programaId}
            onChange={(e) => setDatos({ ...datos, programaId: e.target.value })}
          >
            <option value="">Selecciona</option>
            {programas.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nombre}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="semestre">Semestre</label>
          <input
            id="semestre"
            type="number"
            min="1"
            value={datos.semestre}
            onChange={(e) => setDatos({ ...datos, semestre: e.target.value })}
          />
        </div>
      </div>
      <label htmlFor="intereses">
        Intereses <small>separados por comas</small>
      </label>
      <input
        id="intereses"
        value={datos.intereses}
        onChange={(e) => setDatos({ ...datos, intereses: e.target.value })}
      />
      <label htmlFor="descripcion">
        Descripción{" "}
        <span>
          {datos.descripcion.length}/{PERFIL_DESCRIPCION_MAX}
        </span>
      </label>
      <textarea
        id="descripcion"
        rows={5}
        maxLength={PERFIL_DESCRIPCION_MAX}
        value={datos.descripcion}
        onChange={(e) => setDatos({ ...datos, descripcion: e.target.value })}
      />
      <FieldError id="descripcion-error" mensaje={errores.descripcion} />
      <label htmlFor="foto">Foto de perfil</label>
      <input
        id="foto"
        type="file"
        accept="image/jpeg,image/png"
        onChange={(e) => seleccionarFoto(e.target.files?.[0])}
      />
      <FieldError id="foto-error" mensaje={errores.foto} />
      <div className="acciones-formulario">
        <Button type="button" variante="secundario" onClick={cancelar}>
          Cancelar
        </Button>
        <Button type="submit" cargando={cargando}>
          Guardar cambios
        </Button>
      </div>
    </form>
  )
}
