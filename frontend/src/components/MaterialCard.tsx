import type { Material } from "../types"

export function MaterialCard({ material }: { material: Material }) {
  const autor =
    typeof material.autor === "string" ? material.autor : material.autor.nombre
  return (
    <article className="tarjeta material-tarjeta">
      <span className="archivo-tipo">
        {material.tipoArchivo.replace(".", "").toUpperCase()}
      </span>
      <div>
        <p className="categoria">{material.asignatura}</p>
        <h2>{material.titulo}</h2>
        <p>Compartido por {autor}</p>
      </div>
      <time>
        {new Date(material.fecha).toLocaleDateString("es-CO", {
          dateStyle: "medium",
        })}
      </time>
    </article>
  )
}
