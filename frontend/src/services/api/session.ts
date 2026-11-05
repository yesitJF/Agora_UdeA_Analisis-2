import type { Sesion } from "../../types"

const CLAVE = "agora_udea_sesion"

export function obtenerSesion(): Sesion | null {
  const valor = localStorage.getItem(CLAVE)
  if (!valor) return null
  try {
    return JSON.parse(valor) as Sesion
  } catch {
    localStorage.removeItem(CLAVE)
    return null
  }
}

export function guardarSesion(sesion: Sesion) {
  localStorage.setItem(CLAVE, JSON.stringify(sesion))
  window.dispatchEvent(new Event("sesion-cambiada"))
}

export function limpiarSesion() {
  localStorage.removeItem(CLAVE)
  window.dispatchEvent(new Event("sesion-cambiada"))
}
