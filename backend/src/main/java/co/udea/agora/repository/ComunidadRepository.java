package co.udea.agora.repository;

import java.util.List;
import java.util.UUID;

public interface ComunidadRepository {
    record Comunidad(Long id, String nombre, String descripcion, String tipo,
                     int totalMiembros, boolean soyMiembro) {}
    List<Comunidad> listar(UUID usuarioId);
    Long crear(String nombre, String descripcion, String tipo, UUID creadorId);
    void unirse(Long comunidadId, UUID usuarioId);
    boolean existe(Long comunidadId);
}
