import { useState } from "react"
import { areas, estadosProyecto, etiquetas, tableros, tiposAnuncio } from "../constants/publicaciones"
import { useNavigate, useSearchParams } from "react-router"
import { CATEGORIAS_PUBLICACION } from "../constants/catalogos"
import { BYTES_POR_MB, FOTO_FORMATOS, IMAGEN_OFERTA_MAX_MB, PUBLICACION_TITULO_MAX } from "../constants/limites"
import { MENSAJES } from "../constants/mensajes"
import { useCrearPublicacion } from "../hooks/usePublicaciones"
import { ErrorApi } from "../services/api"
import { Button } from "./Button"
import { FieldError } from "./FieldError"

export function PublicationForm() {
  const { crearPublicacion } = useCrearPublicacion()
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const inicial = params.get("categoria") || "General"
  const [atributos,setAtributos] = useState<Record<string,string>>({})
  const [imagen,setImagen] = useState<File | null>(null)
  const [datos, setDatos] = useState({
    titulo: "",
    contenido: "",
    categoria: CATEGORIAS_PUBLICACION.some(c=>c===inicial) ? inicial : "General",
  })
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [cargando, setCargando] = useState(false)
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault()
    const nuevos: Record<string, string> = {}
    if (!datos.titulo.trim()) nuevos.titulo = MENSAJES.requerido
    if (!datos.contenido.trim()) nuevos.contenido = MENSAJES.requerido
    if (Object.keys(nuevos).length) return setErrores(nuevos)
    setCargando(true)
    setErrores({})
    try {
      let contenidoImagen: string | undefined
      if (imagen && datos.categoria === "Producto o servicio") {
        if (!FOTO_FORMATOS.includes(imagen.type) || imagen.size > IMAGEN_OFERTA_MAX_MB * BYTES_POR_MB)
          throw new Error("Selecciona una imagen JPG o PNG de máximo 5 MB.")
        contenidoImagen = await new Promise<string>((resolve,reject)=>{
          const lector = new FileReader()
          lector.onload = () => resolve(String(lector.result))
          lector.onerror = () => reject(new Error("No se pudo leer la imagen."))
          lector.readAsDataURL(imagen)
        })
      }
      await crearPublicacion({...datos, atributos, imagen: contenidoImagen})
      navigate(tableros[datos.categoria] || "/", { state: { mensaje: "Publicación creada correctamente." } })
    } catch (error) {
      const err = error as ErrorApi
      setErrores({ ...err.campos, general: err.message })
    } finally {
      setCargando(false)
    }
  }
  function campo(nombre: string, opciones?: string[], tipo="text", obligatorio=true) {
    const comun = {value: atributos[nombre] || "", required: obligatorio,
      onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => setAtributos({...atributos,[nombre]:e.target.value})}
    return <label>{etiquetas[nombre]}{!obligatorio && " (opcional)"}
      {opciones ? <select {...comun}><option value="">Selecciona una opción</option>{opciones.map(x=><option key={x}>{x}</option>)}</select>
        : <input {...comun} type={tipo} min={tipo==="number" ? 0 : undefined} step={tipo==="number" ? "any" : undefined} />}
      <FieldError id={nombre+"-error"} mensaje={errores[nombre]} />
    </label>
  }
  return (
    <form className="tarjeta formulario-grande" onSubmit={enviar}>
      {errores.general && (
        <div className="alerta error" role="alert">
          {errores.general} Puedes corregirlo y reintentar.
        </div>
      )}
      <label htmlFor="titulo">
        Título{" "}
        <span>
          {datos.titulo.length}/{PUBLICACION_TITULO_MAX}
        </span>
      </label>
      <input
        id="titulo"
        maxLength={PUBLICACION_TITULO_MAX}
        value={datos.titulo}
        onChange={(e) => setDatos({ ...datos, titulo: e.target.value })}
      />
      <FieldError id="titulo-error" mensaje={errores.titulo} />
      <label htmlFor="categoria">Categoría</label>
      <select
        id="categoria"
        value={datos.categoria}
        onChange={(e) => { setDatos({ ...datos, categoria: e.target.value }); setAtributos({}); setImagen(null) }}
      >
        {CATEGORIAS_PUBLICACION.map((categoria) => (
          <option key={categoria}>{categoria}</option>
        ))}
      </select>
      <label htmlFor="contenido">Contenido</label>
      <textarea
        id="contenido"
        rows={10}
        value={datos.contenido}
        onChange={(e) => setDatos({ ...datos, contenido: e.target.value })}
      />
      <FieldError id="contenido-error" mensaje={errores.contenido} />
      {datos.categoria === "Anuncio" && <>{campo("tipo",tiposAnuncio)}{campo("vigencia",undefined,"date")}{campo("contacto",undefined,"text",false)}</>}
      {datos.categoria === "Proyecto" && <>{campo("area",areas)}{campo("estado",estadosProyecto)}{campo("perfiles")}</>}
      {datos.categoria === "Producto o servicio" && <>{campo("tipo",["Producto","Servicio"])}{campo("precio",undefined,"number")}{campo("contacto")}
        <label>Imagen opcional (JPG o PNG, hasta 5 MB)<input type="file" accept="image/jpeg,image/png" onChange={e=>setImagen(e.target.files?.[0] ?? null)} /></label>
        <FieldError id="imagen-error" mensaje={errores.imagen} />
      </>}
      <div className="acciones-formulario">
        <Button
          type="button"
          variante="secundario"
          onClick={() => navigate(-1)}
        >
          Cancelar
        </Button>
        <Button type="submit" cargando={cargando}>
          Publicar
        </Button>
      </div>
    </form>
  )
}
