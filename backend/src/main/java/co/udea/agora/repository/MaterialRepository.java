package co.udea.agora.repository;

import co.udea.agora.model.MaterialAcademico;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaterialRepository {
    record Resumen(Long id, String titulo, String tipoArchivo, String asignatura, String programa, String descripcion, String nombreArchivo, long tamanoBytes,
                   java.util.UUID autorId, String autorNombre, String fecha) {}
    Long crear(MaterialAcademico material);
    List<Resumen> listar(Long asignaturaId, Long programaId, UUID autorId, int pagina, int tamano);
    Optional<Resumen> detalle(Long id);
    boolean eliminar(Long id, UUID autorId);
    long contar(Long asignaturaId, Long programaId, UUID autorId);
    Optional<MaterialAcademico> buscar(Long id);
}
