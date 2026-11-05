import { CommunityForm } from "../components/CommunityForm"
import { PageHeader } from "../components/PageHeader"

export function NewCommunityPage() {
  return (
    <div className="pagina-angosta">
      <PageHeader
        eyebrow="Nuevo espacio"
        titulo="Crear comunidad"
        descripcion="Reúne a estudiantes alrededor de un propósito compartido."
      />
      <CommunityForm />
    </div>
  )
}
