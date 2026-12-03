package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.ModeracionRepository;
import co.udea.agora.repository.PublicacionRepository;
import co.udea.agora.security.UsuarioAutenticado;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModeracionService {
    private static final Set<String> MOTIVOS = Set.of("Contenido ofensivo", "Spam", "Información falsa", "Otro");
    private final ModeracionRepository moderacion;

    private final PublicacionRepository publicaciones;

    public ModeracionService(ModeracionRepository moderacion, PublicacionRepository publicaciones) {
        this.publicaciones = publicaciones;
        this.moderacion = moderacion;
    }

    private void exigirAdministrador(UsuarioAutenticado usuario) {
        if (!"ADMINISTRADOR".equals(usuario.tipo()))
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "Se requiere una cuenta administradora.");
    }

    @Transactional
    public void reportar(long id, UsuarioAutenticado usuario, String motivo, String comentario) {
        if (motivo == null || !MOTIVOS.contains(motivo))
            throw new ValidacionException(Map.of("motivo", "Selecciona un motivo."));
        var autor = moderacion.bloquearAutorActivo(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "NO_EXISTE", "La publicación no está disponible."));
        if (autor.equals(usuario.id()))
            throw new ApiException(HttpStatus.FORBIDDEN, "PROPIA", "Solo puedes reportar publicaciones de otros usuarios.");
        if (!moderacion.crearReporte(id, usuario.id(), motivo, comentario))
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICADO", "Ya enviaste un reporte sobre esta publicación.");
    }

    public List<Map<String, Object>> pendientes(UsuarioAutenticado usuario) {
        exigirAdministrador(usuario);
        return moderacion.pendientes();
    }

    @Transactional
    public void resolver(long reporte, boolean eliminar, UsuarioAutenticado usuario) {
        exigirAdministrador(usuario);
        var publicacion = moderacion.bloquearPublicacionReportada(reporte);
        if (publicacion.isEmpty() || !moderacion.atenderReporte(reporte, eliminar ? "RESUELTO" : "DESCARTADO"))
            throw new ApiException(HttpStatus.CONFLICT, "REVISADO", "El reporte ya fue atendido.");
        if (eliminar) publicaciones.eliminar(publicacion.get());
    }

    public List<Map<String, Object>> usuarios(UsuarioAutenticado usuario, int pagina) {
        exigirAdministrador(usuario);
        if (pagina < 1) throw new ValidacionException(Map.of("pagina", "Página inválida."));
        int tamano = Limites.PAGINA_PREDETERMINADA_TAMANO;
        return moderacion.usuarios((long) (pagina - 1) * tamano, tamano + 1);
    }
}
