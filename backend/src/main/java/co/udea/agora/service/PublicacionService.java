package co.udea.agora.service;

import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.model.Publicacion;
import co.udea.agora.repository.PublicacionRepository;
import java.util.HashMap;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PublicacionService {
    private final PublicacionRepository publicaciones;
    public PublicacionService(PublicacionRepository publicaciones) { this.publicaciones = publicaciones; }
    public Long crear(UUID autorId, String titulo, String contenido, String categoria) {
        Publicacion.validar(titulo, contenido, categoria);
        return publicaciones.crear(autorId, titulo.trim(), contenido.trim(), categoria);
    }
    public java.util.List<Publicacion> listar(String categoria, int pagina, int tamano, UUID usuarioId) {
        if (pagina < 1 || tamano < 1 || tamano > 50) throw new ValidacionException(java.util.Map.of("pagina", "La paginación no es válida."));
        return publicaciones.listar(categoria, pagina, tamano + 1, usuarioId);
    }
    public Publicacion buscar(Long id, UUID usuarioId) {
        return publicaciones.buscar(id, usuarioId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PUBLICACION_NO_EXISTE", "La publicación no existe."));
    }
    public void eliminar(Long id, UUID autorId) {
        if (!publicaciones.existe(id)) throw new ApiException(HttpStatus.NOT_FOUND, "PUBLICACION_NO_EXISTE", "La publicación no existe.");
        if (!publicaciones.esAutor(id, autorId)) throw new ApiException(HttpStatus.FORBIDDEN, "NO_AUTORIZADO", "Solo el autor puede eliminar la publicación.");
        publicaciones.eliminar(id);
    }
}
