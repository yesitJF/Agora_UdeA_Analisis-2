import { useState } from "react"
import { api } from "../services/api"
import { Button } from "./Button"

export function ReportForm({id}:{id:string}) {
  const [mensaje,setMensaje] = useState("")
  const [enviando,setEnviando] = useState(false)
  return <details><summary>Reportar publicación</summary>
    <form className="formulario-grande" onSubmit={async e=>{
      e.preventDefault()
      const datos = new FormData(e.currentTarget)
      setEnviando(true)
      try {
        await api.reportar(id,String(datos.get("motivo")),String(datos.get("comentario")))
        setMensaje("Reporte enviado. Está pendiente de revisión.")
      } catch (err) { setMensaje((err as Error).message) }
      finally { setEnviando(false) }
    }}>
      <label>Motivo<select name="motivo" required defaultValue=""><option value="">Selecciona un motivo</option>
        {["Contenido ofensivo","Spam","Información falsa","Otro"].map(m=><option key={m}>{m}</option>)}
      </select></label>
      <label>Comentario opcional<textarea name="comentario" /></label>
      <Button type="submit" cargando={enviando}>Enviar reporte</Button>
      {mensaje && <p role="status">{mensaje}</p>}
    </form>
  </details>
}
