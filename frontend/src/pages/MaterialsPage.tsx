import { useState } from "react"
import { Link, useLocation } from "react-router"
import { Button } from "../components/Button"
import { DataState } from "../components/DataState"
import { MaterialCard } from "../components/MaterialCard"
import { PageHeader } from "../components/PageHeader"
import { MENSAJES } from "../constants/mensajes"
import { useMateriales } from "../hooks/useMateriales"

export function MaterialsPage({ propias = false }: { propias?: boolean }) {
  const [programaId, setProgramaId] = useState("")
  const [asignaturaId, setAsignaturaId] = useState("")
  const datos = useMateriales(asignaturaId, programaId, propias)
  const mensaje = (useLocation().state as { mensaje?: string } | null)?.mensaje
  return (
    <>
      {propias ? <h2 className="titulo-perfil">Mis materiales académicos</h2> : <PageHeader
        eyebrow="Biblioteca colaborativa"
        titulo="Material académico"
        descripcion="Recursos compartidos por estudiantes para aprender mejor, juntos."
        accion={
          <Link className="boton boton-primario" to="/material/nuevo">
            Compartir material
          </Link>
        }
      />}
      {mensaje && <div className="alerta exito">{mensaje}</div>}
      <div className="filtros-select">
        <div>
          <label htmlFor="programa-filtro">Programa</label>
          <select
            id="programa-filtro"
            value={programaId}
            onChange={(e) => {
              setProgramaId(e.target.value)
              setAsignaturaId("")
            }}
          >
            <option value="">Todos los programas</option>
            {datos.catalogos.programas.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nombre}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="asignatura-filtro">Asignatura</label>
          <select
            id="asignatura-filtro"
            value={asignaturaId}
            onChange={(e) => setAsignaturaId(e.target.value)}
          >
            <option value="">Todas las asignaturas</option>
            {datos.catalogos.asignaturas
              .filter((a) => !programaId || String(a.programaId) === programaId)
              .map((a) => (
                <option key={a.id} value={a.id}>
                  {a.nombre}
                </option>
              ))}
          </select>
        </div>
      </div>
      <DataState
        cargando={datos.cargando}
        error={datos.error}
        vacio={!datos.materiales.length}
        mensajeVacio={MENSAJES.sinMateriales}
        reintentar={datos.reintentar}
      >
        <div className="rejilla-tarjetas">
          {datos.materiales.map((material) => (
            <MaterialCard key={material.id} material={material} actualizar={datos.reintentar} />
          ))}
        </div>
        {datos.hayMas && (
          <div className="centrado">
            <Button
              variante="secundario"
              cargando={datos.cargandoMas}
              onClick={datos.cargarMas}
            >
              Cargar más
            </Button>
          </div>
        )}
      </DataState>
    </>
  )
}
