import { PageHeader } from "../components/PageHeader"
import { PublicationForm } from "../components/PublicationForm"

export function NewPublicationPage() {
  return (
    <div className="pagina-angosta">
      <PageHeader
        eyebrow="Nueva conversación"
        titulo="Comparte con la comunidad"
        descripcion="Publica una idea, pregunta o información útil para otros estudiantes."
      />
      <PublicationForm />
    </div>
  )
}
