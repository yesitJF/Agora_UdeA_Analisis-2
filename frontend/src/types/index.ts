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
  titulo: string
  area?: string
  estadoProyecto?: string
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
  atributos: Record<string,string>
  imagen?: string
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
  programa: string
  descripcion: string
  nombreArchivo: string
  tamanoBytes: number
  tipoArchivo: string
  asignatura: string
  autor: Autor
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

export interface Reporte {
  id: number
  titulo: string
  contenido: string
  motivo: string
  comentario?: string
  fecha: string
  reportante: string
}
export interface UsuarioAdmin {
  id: string
  nombre: string
  correo: string
  programa: string
  fecha_registro: string
  estado: string
}
