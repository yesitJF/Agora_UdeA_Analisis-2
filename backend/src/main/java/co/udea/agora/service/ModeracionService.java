package co.udea.agora.service;

import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.security.UsuarioAutenticado;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModeracionService {
    private final JdbcTemplate jdbc;
    public ModeracionService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private void exigirAdministrador(UsuarioAutenticado usuario) {
        if (!"ADMINISTRADOR".equals(usuario.tipo()))
            throw new ApiException(HttpStatus.FORBIDDEN,"SIN_PERMISO","Se requiere una cuenta administradora.");
    }

    @Transactional
    public void reportar(long id, UsuarioAutenticado usuario, String motivo, String comentario) {
        if (motivo == null || !List.of("Contenido ofensivo","Spam","Información falsa","Otro").contains(motivo))
            throw new ValidacionException(Map.of("motivo","Selecciona un motivo."));
        var autores = jdbc.queryForList("SELECT autor_id FROM publicacion WHERE id=? AND estado='ACTIVA' FOR UPDATE",UUID.class,id);
        if (autores.isEmpty()) throw new ApiException(HttpStatus.NOT_FOUND,"NO_EXISTE","La publicación no está disponible.");
        if (autores.get(0).equals(usuario.id())) throw new ApiException(HttpStatus.FORBIDDEN,"PROPIA","Solo puedes reportar publicaciones de otros usuarios.");
        int creados = jdbc.update("""
                INSERT INTO reporte(publicacion_id,reportante_id,motivo,comentario) VALUES(?,?,?,?)
                ON CONFLICT(publicacion_id,reportante_id) DO NOTHING
                """,id,usuario.id(),motivo,comentario);
        if (creados==0) throw new ApiException(HttpStatus.CONFLICT,"DUPLICADO","Ya enviaste un reporte sobre esta publicación.");
    }

    public List<Map<String,Object>> pendientes(UsuarioAutenticado usuario) {
        exigirAdministrador(usuario);
        return jdbc.queryForList("""
                SELECT r.id,p.titulo,p.contenido,r.motivo,r.comentario,r.fecha,u.nombre reportante
                FROM reporte r JOIN publicacion p ON p.id=r.publicacion_id JOIN usuario u ON u.id=r.reportante_id
                WHERE r.estado='PENDIENTE' AND p.estado='ACTIVA' ORDER BY r.fecha,r.id
                """);
    }

    @Transactional
    public void resolver(long reporte, boolean eliminar, UsuarioAutenticado usuario) {
        exigirAdministrador(usuario);
        var publicaciones = jdbc.queryForList("""
                SELECT p.id FROM publicacion p JOIN reporte r ON r.publicacion_id=p.id
                WHERE r.id=? AND p.estado='ACTIVA' FOR UPDATE OF p
                """,Long.class,reporte);
        if (publicaciones.isEmpty() || jdbc.update("UPDATE reporte SET estado=? WHERE id=? AND estado='PENDIENTE'",
                eliminar?"RESUELTO":"DESCARTADO",reporte)==0)
            throw new ApiException(HttpStatus.CONFLICT,"REVISADO","El reporte ya fue atendido.");
        if (eliminar) {
            long id = publicaciones.get(0);
            jdbc.update("UPDATE publicacion SET estado='ELIMINADA' WHERE id=?",id);
            jdbc.update("UPDATE reporte SET estado='RESUELTO' WHERE publicacion_id=? AND estado='PENDIENTE'",id);
        }
    }

    public List<Map<String,Object>> usuarios(UsuarioAutenticado usuario, int pagina) {
        exigirAdministrador(usuario);
        if (pagina<1) throw new ValidacionException(Map.of("pagina","Página inválida."));
        return jdbc.queryForList("""
                SELECT u.id,u.nombre,u.correo,p.nombre programa,u.fecha_registro,u.estado
                FROM usuario u JOIN programa_academico p ON p.id=u.programa_id
                ORDER BY u.fecha_registro DESC,u.id LIMIT 11 OFFSET ?
                """,(long)(pagina-1)*10);
    }
}
