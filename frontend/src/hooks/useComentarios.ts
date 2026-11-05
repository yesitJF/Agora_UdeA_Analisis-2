import { useCallback, useEffect, useState } from "react"
import { MENSAJES } from "../constants/mensajes"
import { api, ErrorApi } from "../services/api"
import type { Comentario } from "../types"

export function useComentarios(publicacionId: string) {
  const [comentarios, setComentarios] = useState<Comentario[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState("")

  const cargar = useCallback(async () => {
    setCargando(true)
    setError("")
    try {
      setComentarios(await api.listarComentarios(publicacionId))
    } catch (e) {
      setError(
        e instanceof ErrorApi
          ? e.message
          : MENSAJES.errorComentarios,
      )
    } finally {
      setCargando(false)
    }
  }, [publicacionId])

  useEffect(() => void cargar(), [cargar])

  const crear = async (contenido: string) => {
    const comentario = await api.crearComentario(publicacionId, contenido)
    setComentarios((actuales) => [...actuales, comentario])
  }

  return { comentarios, cargando, error, reintentar: cargar, crear }
}
