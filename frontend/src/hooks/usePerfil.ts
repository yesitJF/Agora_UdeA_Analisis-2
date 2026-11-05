import { useCallback, useEffect, useState } from "react"
import { MENSAJES } from "../constants/mensajes"
import { api, ErrorApi } from "../services/api"
import type { Perfil, Programa } from "../types"

export function usePerfil() {
  const [perfil, setPerfil] = useState<Perfil | null>(null)
  const [programas, setProgramas] = useState<Programa[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState("")

  const cargar = useCallback(async () => {
    setCargando(true)
    setError("")
    try {
      const [datos, listaProgramas] = await Promise.all([
        api.obtenerPerfil(),
        api.listarProgramas(),
      ])
      setPerfil(datos)
      setProgramas(listaProgramas)
    } catch (e) {
      setError(
        e instanceof ErrorApi ? e.message : MENSAJES.errorPerfil,
      )
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => void cargar(), [cargar])

  const actualizar = async (datos: FormData) => {
    const actualizado = await api.actualizarPerfil(datos)
    setPerfil(actualizado)
  }

  return { perfil, programas, cargando, error, reintentar: cargar, actualizar }
}
