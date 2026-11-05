export interface UsuarioSesion {
  id: string
  nombre: string
  tipo: string
}

export interface Sesion {
  token: string
  usuario: UsuarioSesion
}

export interface Programa {
  id: string
  nombre: string
}

export interface Asignatura {
  id: string
  nombre: string
  programaId: string
}

export interface Autor {
  id: string
  nombre: string
}

export interface PublicacionResumen {
  id: string
  autor: Autor
  categoria: string
  fecha: string
  extracto: string
  totalComentarios: number
}

export interface Publicacion extends PublicacionResumen {
  titulo: string
  contenido: string
  esMia: boolean
}

export interface Comentario {
  id: string
  autor: Autor
  contenido: string
  fecha: string
}

export interface Material {
  id: string
  titulo: string
  tipoArchivo: string
  asignatura: string
  autor: Autor | string
  fecha: string
}

export interface Comunidad {
  id: string
  nombre: string
  descripcion: string
  tipo: string
  totalMiembros: number
  soyMiembro: boolean
}

export interface Perfil {
  id: string
  nombre: string
  fotoUrl?: string
  programa: Programa | string
  semestre: number
  intereses: string[]
  descripcion: string
}

export interface Pagina<T> {
  items: T[]
  hayMas: boolean
  total?: number
}

export interface ErrorApiBody {
  codigo: string
  mensaje: string
  campos?: Record<string, string>
}

export interface EstadoDatos<T> {
  datos: T
  cargando: boolean
  error: string
}
