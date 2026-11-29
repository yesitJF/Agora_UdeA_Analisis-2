import { useEffect, useState } from "react"
import { useNavigate, useParams } from "react-router"
import { MaterialCard } from "../components/MaterialCard"
import { api } from "../services/api"
import type { Material } from "../types"

export function MaterialDetailPage() {
  const id = useParams().id || ""
  const navigate = useNavigate()
  const [material,setMaterial] = useState<Material>()
  const [error,setError] = useState("")
  useEffect(()=>{
    let activo=true
    setMaterial(undefined)
    setError("")
    api.obtenerMaterial(id).then(m=>{if(activo) setMaterial(m)}).catch(e=>{if(activo) setError(e.message)})
    return ()=>{activo=false}
  },[id])
  if (error) return <p role="alert">{error}</p>
  if (!material) return <p>Cargando material…</p>
  return <MaterialCard material={material} detalle actualizar={()=>navigate("/material",{state:{mensaje:"Material eliminado."}})} />
}
