import { useEffect, useState } from "react"
import { Navigate } from "react-router"
import { Button } from "../components/Button"
import { api } from "../services/api"
import { obtenerSesion } from "../services/api/session"
import type { Reporte, UsuarioAdmin } from "../types"

export function AdminPage() {
  return obtenerSesion()?.usuario.tipo === "ADMINISTRADOR" ? <Panel /> : <Navigate to="/" replace />
}

function Panel() {
  const [vista,setVista] = useState("Reportes")
  const [reportes,setReportes] = useState<Reporte[]>([])
  const [usuarios,setUsuarios] = useState<UsuarioAdmin[]>([])
  const [pagina,setPagina] = useState(1)
  const [mas,setMas] = useState(false)
  const [revision,setRevision] = useState(0)
  const [error,setError] = useState("")
  const [cargando,setCargando] = useState(true)
  useEffect(()=>{
    let activo=true
    setCargando(true)
    setError("")
    async function cargar() {
      if (vista==="Reportes") {
        const pendientes=await api.reportes()
        if(activo) setReportes(pendientes)
      } else {
        const datos=await api.usuarios(pagina)
        if(activo) { setUsuarios(datos.items); setMas(datos.hayMas) }
      }
    }
    cargar().catch(e=>{if(activo) setError(e.message)}).finally(()=>{if(activo) setCargando(false)})
    return ()=>{activo=false}
  },[vista,pagina,revision])
  async function resolver(id:number,eliminar:boolean) {
    if (eliminar && !window.confirm("¿Eliminar esta publicación y resolver sus reportes?")) return
    setCargando(true)
    try { await api.resolverReporte(id,eliminar); setRevision(r=>r+1) }
    catch(e) { setError((e as Error).message); setCargando(false) }
  }
  return <section><h1>Administración</h1>
    <div className="filtros">{["Reportes","Usuarios"].map(v=><button className={vista===v?"activo":""} key={v} onClick={()=>setVista(v)}>{v}</button>)}</div>
    {cargando ? <p>Cargando…</p> : error ? <div role="alert">{error} <button onClick={()=>setRevision(r=>r+1)}>Reintentar</button></div> :
      vista==="Reportes" ? <div className="lista">{!reportes.length && <p>No hay reportes pendientes.</p>}
        {reportes.map(r=><article key={r.id} className="tarjeta detalle-publicacion"><h2>{r.titulo}</h2><p>{r.contenido}</p>
          <p>{r.reportante} · {new Date(r.fecha).toLocaleString("es-CO")}</p><strong>{r.motivo}</strong><p>{r.comentario}</p>
          <Button variante="peligro" onClick={()=>resolver(r.id,true)}>Eliminar publicación</Button>
          <Button variante="secundario" onClick={()=>resolver(r.id,false)}>Descartar reporte</Button>
        </article>)}</div> :
      <><div className="lista">{usuarios.map(u=><article key={u.id} className="tarjeta detalle-publicacion"><h2>{u.nombre}</h2>
        <p>{u.correo} · {u.programa}</p><p>Registro {new Date(u.fecha_registro).toLocaleDateString("es-CO")} · {u.estado}</p></article>)}</div>
        <div className="acciones-formulario"><Button disabled={pagina===1} onClick={()=>setPagina(p=>p-1)}>Anterior</Button>
        <span>Página {pagina}</span><Button disabled={!mas} onClick={()=>setPagina(p=>p+1)}>Siguiente</Button></div></>}
  </section>
}
