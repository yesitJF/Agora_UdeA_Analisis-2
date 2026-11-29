package co.udea.agora.repository;

import co.udea.agora.model.Publicacion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublicacionRepository {
    Long crear(UUID autorId, String titulo, String contenido, String categoria, java.util.Map<String,String> atributos, String imagen);
    List<Publicacion> listar(String categoria, int pagina, int tamano, UUID usuarioId, String q, boolean propias, boolean vigentes, String area, String estado);
    Optional<Publicacion> buscar(Long id, UUID usuarioId);
    boolean existe(Long id);
    boolean esAutor(Long id, UUID autorId);
    void eliminar(Long id);
    List<ComentarioRepository.Comentario> listarComentarios(Long publicacionId);
    Long crearComentario(Long publicacionId, UUID autorId, String contenido);
}
