export function FieldError({ id, mensaje }: { id: string; mensaje?: string }) {
  if (!mensaje) return null
  return (
    <p id={id} className="error-campo" role="alert">
      {mensaje}
    </p>
  )
}
