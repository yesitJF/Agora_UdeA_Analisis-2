export const areas = ["Ingeniería", "Salud", "Ciencias naturales", "Ciencias sociales", "Artes y humanidades", "Otra"]
export const estadosProyecto = ["Idea", "En desarrollo", "Finalizado"]
export const tiposAnuncio = ["Evento", "Convocatoria", "Semillero", "Oportunidad académica"]
export const tableros: Record<string,string> = { Anuncio: "/anuncios", Proyecto: "/proyectos", "Producto o servicio": "/ofertas" }
export const etiquetas: Record<string,string> = {
  tipo: "Tipo", vigencia: "Vigente hasta", area: "Área de conocimiento", estado: "Estado",
  perfiles: "Perfiles o habilidades buscadas", precio: "Precio (COP)", contacto: "Contacto o enlace",
}
