package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.ComentarioRepository;
import co.udea.agora.repository.PublicacionRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ComentarioService {
    private final ComentarioRepository comentarios;
    private final PublicacionRepository publicaciones;
    public ComentarioService(ComentarioRepository comentarios, PublicacionRepository publicaciones) {
        this.comentarios = comentarios; this.publicaciones = publicaciones;
    }
    public java.util.List<ComentarioRepository.Comentario> listar(Long publicacionId) {
        if (!publicaciones.existe(publicacionId)) throw new ApiException(HttpStatus.NOT_FOUND, "PUBLICACION_NO_EXISTE", "La publicación no existe.");
        return comentarios.listar(publicacionId);
    }
    public Long crear(Long publicacionId, UUID autorId, String contenido) {
        if (!publicaciones.existe(publicacionId)) throw new ApiException(HttpStatus.NOT_FOUND, "PUBLICACION_NO_EXISTE", "La publicación no existe.");
        if (contenido == null || contenido.isBlank() || contenido.length() > Limites.COMENTARIO_MAX)
            throw new ValidacionException(Map.of("contenido", "El comentario es obligatorio y no puede superar 500 caracteres."));
        return comentarios.crear(publicacionId, autorId, contenido.trim());
    }
}
