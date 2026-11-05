import type {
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
): Promise<T> {
  const sesion = obtenerSesion()
  const esFormData = opciones.body instanceof FormData
  const respuesta = await fetch(`${API_URL}${ruta}`, {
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
      error = ((await respuesta.json()) as ErrorApiBody)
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

  if (respuesta.status === 204) return undefined as T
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
    }),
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
  listarPublicaciones: (categoria: string, pagina: number, tamano: number) =>
    solicitud<Pagina<PublicacionResumen>>(
      `/api/publicaciones${query({ categoria, pagina, tamano })}`,
    ),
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
    asignaturaId: string
    programaId: string
    pagina: number
    tamano: number
  }) => solicitud<Pagina<Material>>(`/api/materiales${query(filtros)}`),
  publicarMaterial: (datos: FormData) =>
    solicitud<Material>("/api/materiales", { method: "POST", body: datos }),
  listarComunidades: () => solicitud<Comunidad[]>("/api/comunidades"),
  crearComunidad: (datos: object) =>
    solicitud<Comunidad>("/api/comunidades", {
      method: "POST",
      body: JSON.stringify(datos),
    }),
  unirseAComunidad: (id: string) =>
    solicitud<void>(`/api/comunidades/${id}/miembros`, { method: "POST" }),
}
