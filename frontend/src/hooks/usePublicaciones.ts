import { useCallback, useEffect, useRef, useState } from "react"
import { TAMANO_PAGINA } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { api, ErrorApi } from "../services/api"
import type { Publicacion, PublicacionResumen } from "../types"

export function usePublicaciones(categoria: string, q = "", propias = false, area = "", estado = "", vigentes = false) {
  const secuencia = useRef(0)
  const [publicaciones, setPublicaciones] = useState<PublicacionResumen[]>([])
  const [pagina, setPagina] = useState(1)
  const [hayMas, setHayMas] = useState(false)
  const [cargando, setCargando] = useState(true)
  const [cargandoMas, setCargandoMas] = useState(false)
  const [error, setError] = useState("")

  const cargar = useCallback(
    async (numero = 1, acumular = false) => {
      const turno = ++secuencia.current
      acumular ? setCargandoMas(true) : setCargando(true)
      setError("")
      try {
        const resultado = await api.listarPublicaciones(
          categoria,
          numero,
          TAMANO_PAGINA, {q, propias:String(propias), area, estado, vigentes:String(vigentes)},
        )
        if (turno !== secuencia.current) return
        setPublicaciones((actuales) =>
          acumular ? [...actuales, ...resultado.items] : resultado.items,
        )
        setHayMas(resultado.hayMas)
        setPagina(numero)
      } catch (e) {
        if (turno !== secuencia.current) return
        setError(
          e instanceof ErrorApi
            ? e.message
            : MENSAJES.errorPublicaciones,
        )
      } finally {
        if (turno !== secuencia.current) return
        setCargando(false)
        setCargandoMas(false)
      }
    },
    [categoria,q,propias,area,estado,vigentes],
  )

  useEffect(() => void cargar(), [cargar])
  return {
    publicaciones,
    hayMas,
    cargando,
    cargandoMas,
    error,
    reintentar: () => cargar(),
    cargarMas: () => cargar(pagina + 1, true),
    crearPublicacion: api.crearPublicacion,
  }
}

export function useCrearPublicacion() {
  return { crearPublicacion: api.crearPublicacion }
}

export function usePublicacion(id: string) {
  const [publicacion, setPublicacion] = useState<Publicacion | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState("")

  const cargar = useCallback(async () => {
    setCargando(true)
    setError("")
    try {
      setPublicacion(await api.obtenerPublicacion(id))
    } catch (e) {
      setError(
        e instanceof ErrorApi
          ? e.message
          : MENSAJES.errorPublicacion,
      )
    } finally {
      setCargando(false)
    }
  }, [id])

  useEffect(() => void cargar(), [cargar])
  return {
    publicacion,
    cargando,
    error,
    reintentar: cargar,
    eliminar: () => api.eliminarPublicacion(id),
  }
}
