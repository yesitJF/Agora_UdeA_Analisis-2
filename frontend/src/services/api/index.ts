import type {
  Reporte, UsuarioAdmin,
  Asignatura,
  Comentario,
  Comunidad,
  ErrorApiBody,
  Material,
  Pagina,
  Perfil,
  Programa,
  Publicacion,
  PublicacionResumen,
  Sesion,
} from "../../types"
import { MENSAJES } from "../../constants/mensajes"
import { limpiarSesion, obtenerSesion } from "./session"

const API_URL = (import.meta.env.VITE_API_URL ?? "").replace(/\/$/, "")

export function urlApi(ruta: string) {
  return `${API_URL}${ruta}`
}

export class ErrorApi extends Error {
  constructor(
    public codigo: string,
    mensaje: string,
    public campos: Record<string, string> = {},
    public estado?: number,
  ) {
    super(mensaje)
  }
}

async function solicitud<T>(
  ruta: string,
  opciones: RequestInit = {},
  sinCuerpo = false,
): Promise<T> {
  const sesion = obtenerSesion()
  const esFormData = opciones.body instanceof FormData
  const respuesta = await fetch(urlApi(ruta), {
    ...opciones,
    headers: {
      ...(!esFormData && opciones.body
        ? { "Content-Type": "application/json" }
        : {}),
      ...(sesion ? { Authorization: `Bearer ${sesion.token}` } : {}),
      ...opciones.headers,
    },
  })

  if (respuesta.status === 401) {
    limpiarSesion()
    if (window.location.pathname !== "/login") window.location.assign("/login")
  }

  if (!respuesta.ok) {
    let error: ErrorApiBody = {
      codigo: "DESCONOCIDO",
      mensaje: MENSAJES.errorInesperado,
    }
    try {
      error = (await respuesta.json()) as ErrorApiBody
    } catch {
      // La respuesta no cumple el contrato; se conserva el error normalizado.
    }
    throw new ErrorApi(
      error.codigo,
      error.mensaje,
      error.campos,
      respuesta.status,
    )
  }

  if (sinCuerpo || respuesta.status === 204) return undefined as T
  return respuesta.json() as Promise<T>
}

function query(parametros: Record<string, string | number | undefined>) {
  const valores = Object.entries(parametros).filter(
    ([, valor]) => valor !== "" && valor !== undefined,
  )
  return valores.length
    ? `?${new URLSearchParams(valores.map(([k, v]) => [k, String(v)])).toString()}`
    : ""
}

export const api = {
  registrarUsuario: (datos: object) =>
    solicitud<void>("/api/auth/registro", {
      method: "POST",
      body: JSON.stringify(datos),
    }, true),
  iniciarSesion: (datos: { correo: string; contrasena: string }) =>
    solicitud<Sesion>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify(datos),
    }),
  cerrarSesion: () => solicitud<void>("/api/auth/logout", { method: "POST" }),
  listarProgramas: () => solicitud<Programa[]>("/api/programas"),
  listarAsignaturas: () => solicitud<Asignatura[]>("/api/asignaturas"),
  obtenerPerfil: () => solicitud<Perfil>("/api/perfil/me"),
  actualizarPerfil: (datos: FormData) =>
    solicitud<Perfil>("/api/perfil/me", { method: "PUT", body: datos }),
  listarPublicaciones: (categoria: string, pagina: number, tamano: number, filtros: Record<string,string> = {}) =>
    solicitud<Pagina<PublicacionResumen>>(
      `/api/publicaciones${query({ categoria, pagina, tamano, ...filtros })}`,
    ),
  reportar: (id: string, motivo: string, comentario: string) =>
    solicitud<void>(`/api/publicaciones/${id}/reportes`, { method: "POST", body: JSON.stringify({motivo,comentario}) }, true),
  reportes: () => solicitud<Reporte[]>("/api/admin/reportes"),
  resolverReporte: (id: number, eliminar: boolean) =>
    solicitud<void>(`/api/admin/reportes/${id}?eliminar=${eliminar}`, {method:"POST"}),
  usuarios: (pagina: number) => solicitud<Pagina<UsuarioAdmin>>(`/api/admin/usuarios?pagina=${pagina}`),
  crearPublicacion: (datos: object) =>
    solicitud<Publicacion>("/api/publicaciones", {
      method: "POST",
      body: JSON.stringify(datos),
    }),
  obtenerPublicacion: (id: string) =>
    solicitud<Publicacion>(`/api/publicaciones/${id}`),
  eliminarPublicacion: (id: string) =>
    solicitud<void>(`/api/publicaciones/${id}`, { method: "DELETE" }),
  listarComentarios: (id: string) =>
    solicitud<Comentario[]>(`/api/publicaciones/${id}/comentarios`),
  crearComentario: (id: string, contenido: string) =>
    solicitud<Comentario>(`/api/publicaciones/${id}/comentarios`, {
      method: "POST",
      body: JSON.stringify({ contenido }),
    }),
  listarMateriales: (filtros: {
    propias?: string
    asignaturaId: string
    programaId: string
    pagina: number
    tamano: number
  }) => solicitud<Pagina<Material>>(`/api/materiales${query(filtros)}`),
  obtenerMaterial: (id: string) => solicitud<Material>(`/api/materiales/${id}`),
  eliminarMaterial: (id: string) => solicitud<void>(`/api/materiales/${id}`, { method: "DELETE" }),
  publicarMaterial: (datos: FormData) =>
    solicitud<void>("/api/materiales", { method: "POST", body: datos }, true),
  descargarMaterial: async (id: string) => {
    const sesion = obtenerSesion()
    const respuesta = await fetch(urlApi(`/api/materiales/${id}/archivo`), {
      headers: sesion ? { Authorization: `Bearer ${sesion.token}` } : {},
    })
    if (respuesta.status === 401) {
      limpiarSesion()
      if (window.location.pathname !== "/login") window.location.assign("/login")
    }
    if (!respuesta.ok) {
      throw new ErrorApi(
        "DESCARGA_INVALIDA",
        "No fue posible descargar el material.",
        {},
        respuesta.status,
      )
    }
    return {
      contenido: await respuesta.blob(),
      nombre:
        respuesta.headers
          .get("Content-Disposition")
          ?.match(/filename="([^"]+)"/)?.[1] ?? `material-${id}`,
    }
  },
  listarComunidades: () => solicitud<Comunidad[]>("/api/comunidades"),
  crearComunidad: (datos: object) =>
    solicitud<Comunidad>("/api/comunidades", {
      method: "POST",
      body: JSON.stringify(datos),
    }),
  unirseAComunidad: (id: string) =>
    solicitud<void>(`/api/comunidades/${id}/miembros`, { method: "POST" }),
}
