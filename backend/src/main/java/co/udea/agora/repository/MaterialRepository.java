package co.udea.agora.repository;

import co.udea.agora.model.MaterialAcademico;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaterialRepository {
    record Resumen(Long id, String titulo, String tipoArchivo, String asignatura,
                   java.util.UUID autorId, String autorNombre, String fecha) {}
    Long crear(MaterialAcademico material);
    List<Resumen> listar(Long asignaturaId, Long programaId, int pagina, int tamano);
    long contar(Long asignaturaId, Long programaId);
    Optional<MaterialAcademico> buscar(Long id);
}
