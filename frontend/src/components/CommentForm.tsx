import { useState } from "react"
import { COMENTARIO_MAX } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"

export function CommentForm({
  crear,
}: {
  crear: (contenido: string) => Promise<void>
}) {
  const [contenido, setContenido] = useState("")
  const [error, setError] = useState("")
  const [cargando, setCargando] = useState(false)
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!contenido.trim()) return setError(MENSAJES.requerido)
    setCargando(true)
    setError("")
    try {
      await crear(contenido)
      setContenido("")
    } catch (e) {
      const err = e as ErrorApi
      setError(err.estado === 404 ? MENSAJES.publicacionNoExiste : err.message)
    } finally {
      setCargando(false)
    }
  }
  return (
    <form className="comentario-formulario" onSubmit={enviar}>
      <label htmlFor="comentario">
        Únete a la conversación{" "}
        <span>
          {contenido.length}/{COMENTARIO_MAX}
        </span>
      </label>
      <textarea
        id="comentario"
        rows={4}
        maxLength={COMENTARIO_MAX}
        placeholder="Escribe un comentario respetuoso y constructivo…"
        value={contenido}
        onChange={(e) => setContenido(e.target.value)}
      />
      {error && (
        <p className="error-campo" role="alert">
          {error}
        </p>
      )}
      <Button type="submit" cargando={cargando}>
        Comentar
      </Button>
    </form>
  )
}
