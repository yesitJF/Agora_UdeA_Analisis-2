package co.udea.agora.repository;

import java.util.List;
import java.util.UUID;

public interface ComentarioRepository {
    record Comentario(Long id, UUID autorId, String autorNombre, String contenido, String fecha) {}
    List<Comentario> listar(Long publicacionId);
    Long crear(Long publicacionId, UUID autorId, String contenido);
}
