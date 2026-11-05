import { MaterialForm } from "../components/MaterialForm"
import { PageHeader } from "../components/PageHeader"

export function NewMaterialPage() {
  return (
    <div className="pagina-angosta">
      <PageHeader
        eyebrow="Aporta a la biblioteca"
        titulo="Compartir material"
        descripcion="Sube un recurso académico útil, claro y relacionado con su asignatura."
      />
      <MaterialForm />
    </div>
  )
}
