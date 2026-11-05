import { useCallback, useEffect, useState } from "react"
import { MENSAJES } from "../constants/mensajes"
import { api, ErrorApi } from "../services/api"
import {
  guardarSesion,
  limpiarSesion,
  obtenerSesion,
} from "../services/api/session"
import type { Programa, Sesion } from "../types"

export function useAuth() {
  const [sesion, setSesion] = useState<Sesion | null>(obtenerSesion)

  useEffect(() => {
    const actualizar = () => setSesion(obtenerSesion())
    window.addEventListener("sesion-cambiada", actualizar)
    return () => window.removeEventListener("sesion-cambiada", actualizar)
  }, [])

  const iniciarSesion = async (correo: string, contrasena: string) => {
    const nuevaSesion = await api.iniciarSesion({ correo, contrasena })
    guardarSesion(nuevaSesion)
    return nuevaSesion
  }

  const cerrarSesion = async () => {
    try {
      await api.cerrarSesion()
    } finally {
      limpiarSesion()
    }
  }

  return {
    sesion,
    iniciarSesion,
    cerrarSesion,
    registrarUsuario: api.registrarUsuario,
  }
}

export function useProgramas() {
  const [programas, setProgramas] = useState<Programa[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState("")

  const cargar = useCallback(async () => {
    setCargando(true)
    setError("")
    try {
      setProgramas(await api.listarProgramas())
    } catch (e) {
      setError(
        e instanceof ErrorApi
          ? e.message
          : MENSAJES.errorProgramas,
      )
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => void cargar(), [cargar])
  return { programas, cargando, error, reintentar: cargar }
}
