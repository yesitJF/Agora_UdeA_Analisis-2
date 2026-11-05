import { useCallback, useEffect, useState } from "react"
import { MENSAJES } from "../constants/mensajes"
import { api, ErrorApi } from "../services/api"
import type { Comunidad } from "../types"

export function useComunidades() {
  const [comunidades, setComunidades] = useState<Comunidad[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState("")

  const cargar = useCallback(async () => {
    setCargando(true)
    setError("")
    try {
      setComunidades(await api.listarComunidades())
    } catch (e) {
      setError(
        e instanceof ErrorApi
          ? e.message
          : MENSAJES.errorComunidades,
      )
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => void cargar(), [cargar])

  const unirse = async (id: string) => {
    await api.unirseAComunidad(id)
    setComunidades((actuales) =>
      actuales.map((comunidad) =>
        comunidad.id === id
          ? {
              ...comunidad,
              soyMiembro: true,
              totalMiembros: comunidad.totalMiembros + 1,
            }
          : comunidad,
      ),
    )
  }

  return {
    comunidades,
    cargando,
    error,
    reintentar: cargar,
    unirse,
    crear: api.crearComunidad,
  }
}

export function useCrearComunidad() {
  return { crear: api.crearComunidad }
}
