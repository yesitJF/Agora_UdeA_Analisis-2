import { useCallback, useEffect, useState } from "react"
import { TAMANO_PAGINA } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { api, ErrorApi } from "../services/api"
import type { Asignatura, Material, Programa } from "../types"

export function useMateriales(asignaturaId: string, programaId: string, propias = false) {
  const [materiales, setMateriales] = useState<Material[]>([])
  const [catalogos, setCatalogos] = useState<{
    programas: Programa[]
    asignaturas: Asignatura[]
  }>({
    programas: [],
    asignaturas: [],
  })
  const [pagina, setPagina] = useState(1)
  const [hayMas, setHayMas] = useState(false)
  const [cargando, setCargando] = useState(true)
  const [cargandoMas, setCargandoMas] = useState(false)
  const [error, setError] = useState("")

  const cargar = useCallback(
    async (numero = 1, acumular = false) => {
      acumular ? setCargandoMas(true) : setCargando(true)
      setError("")
      try {
        const [resultado, programas, asignaturas] = await Promise.all([
          api.listarMateriales({
            propias: String(propias),
            asignaturaId,
            programaId,
            pagina: numero,
            tamano: TAMANO_PAGINA,
          }),
          api.listarProgramas(),
          api.listarAsignaturas(),
        ])
        setMateriales((actuales) =>
          acumular ? [...actuales, ...resultado.items] : resultado.items,
        )
        setCatalogos({ programas, asignaturas })
        setHayMas(resultado.hayMas)
        setPagina(numero)
      } catch (e) {
        setError(
          e instanceof ErrorApi
            ? e.message
            : MENSAJES.errorMateriales,
        )
      } finally {
        setCargando(false)
        setCargandoMas(false)
      }
    },
    [asignaturaId, programaId, propias],
  )

  useEffect(() => void cargar(), [cargar])
  return {
    materiales,
    catalogos,
    hayMas,
    cargando,
    cargandoMas,
    error,
    reintentar: () => cargar(),
    cargarMas: () => cargar(pagina + 1, true),
    publicar: api.publicarMaterial,
  }
}

export function usePublicarMaterial() {
  const [catalogos, setCatalogos] = useState<{
    programas: Programa[]
    asignaturas: Asignatura[]
  }>({
    programas: [],
    asignaturas: [],
  })
  const [cargandoCatalogos, setCargandoCatalogos] = useState(true)
  const [errorCatalogos, setErrorCatalogos] = useState("")

  const cargarCatalogos = useCallback(async () => {
    setCargandoCatalogos(true)
    setErrorCatalogos("")
    try {
      const [programas, asignaturas] = await Promise.all([
        api.listarProgramas(),
        api.listarAsignaturas(),
      ])
      setCatalogos({ programas, asignaturas })
    } catch (e) {
      setErrorCatalogos(
        e instanceof ErrorApi
          ? e.message
          : MENSAJES.errorCatalogos,
      )
    } finally {
      setCargandoCatalogos(false)
    }
  }, [])

  useEffect(() => void cargarCatalogos(), [cargarCatalogos])
  return {
    catalogos,
    cargandoCatalogos,
    errorCatalogos,
    reintentarCatalogos: cargarCatalogos,
    publicar: api.publicarMaterial,
  }
}
