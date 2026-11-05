import type { ReactNode } from "react"
import { Brand } from "./Brand"

export function AuthLayout({
  children,
  titulo,
  texto,
}: {
  children: ReactNode
  titulo: string
  texto: string
}) {
  return (
    <main className="auth-pagina">
      <section className="auth-presentacion">
        <Brand />
        <div>
          <span className="etiqueta-dorada">Comunidad universitaria</span>
          <h1>El conocimiento crece cuando lo compartimos.</h1>
          <p>
            Conecta con estudiantes, intercambia recursos y construye comunidad
            en la UdeA.
          </p>
        </div>
        <small>Universidad de Antioquia · Vigilada Mineducación</small>
      </section>
      <section className="auth-formulario">
        <div className="auth-tarjeta">
          <span className="eyebrow">Ágora UdeA</span>
          <h2>{titulo}</h2>
          <p className="subtitulo">{texto}</p>
          {children}
        </div>
      </section>
    </main>
  )
}
