import { useRef } from "react"
import { MATERIAL_MAX_MB } from "../constants/limites"
import { Button } from "./Button"

export function FileDropzone({
  archivo,
  seleccionar,
}: {
  archivo: File | null
  seleccionar: (archivo?: File) => void
}) {
  const inputRef = useRef<HTMLInputElement>(null)

  return (
    <div
      className="zona-archivo"
      onDragOver={(evento) => evento.preventDefault()}
      onDrop={(evento) => {
        evento.preventDefault()
        seleccionar(evento.dataTransfer.files[0])
      }}
    >
      <input
        ref={inputRef}
        type="file"
        className="sr-only"
        accept=".pdf,.docx,.pptx,.xlsx"
        onChange={(evento) => seleccionar(evento.target.files?.[0])}
      />
      <strong>{archivo ? archivo.name : "Arrastra tu archivo aquí"}</strong>
      <span>PDF, DOCX, PPTX o XLSX · máximo {MATERIAL_MAX_MB} MB</span>
      <Button
        type="button"
        variante="secundario"
        onClick={() => inputRef.current?.click()}
      >
        Seleccionar archivo
      </Button>
    </div>
  )
}
