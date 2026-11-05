package co.udea.agora.repository;

import java.util.List;

public interface CatalogoRepository {
    record Programa(Long id, String nombre) {}
    record Asignatura(Long id, String nombre, Long programaId) {}
    List<Programa> listarProgramas();
    List<Asignatura> listarAsignaturas();
}
