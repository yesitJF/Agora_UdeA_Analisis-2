package co.udea.agora.repository.jdbc;

import co.udea.agora.repository.ModeracionRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ModeracionRepositoryJdbc implements ModeracionRepository {
    private final JdbcTemplate jdbc;

    public ModeracionRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<UUID> bloquearAutorActivo(long publicacion) {
        return jdbc.queryForList("SELECT autor_id FROM publicacion WHERE id=? AND estado='ACTIVA' FOR UPDATE",
                UUID.class, publicacion).stream().findFirst();
    }

    public boolean crearReporte(long publicacion, UUID reportante, String motivo, String comentario) {
        return jdbc.update("""
                INSERT INTO reporte(publicacion_id,reportante_id,motivo,comentario) VALUES(?,?,?,?)
                ON CONFLICT(publicacion_id,reportante_id) DO NOTHING
                """, publicacion, reportante, motivo, comentario) == 1;
    }

    public List<Map<String, Object>> pendientes() {
        return jdbc.queryForList("""
                SELECT r.id,p.titulo,p.contenido,r.motivo,r.comentario,r.fecha,u.nombre reportante
                FROM reporte r JOIN publicacion p ON p.id=r.publicacion_id JOIN usuario u ON u.id=r.reportante_id
                WHERE r.estado='PENDIENTE' AND p.estado='ACTIVA' ORDER BY r.fecha,r.id
                """);
    }

    public Optional<Long> bloquearPublicacionReportada(long reporte) {
        return jdbc.queryForList("""
                SELECT p.id FROM publicacion p JOIN reporte r ON r.publicacion_id=p.id
                WHERE r.id=? AND p.estado='ACTIVA' FOR UPDATE OF p
                """, Long.class, reporte).stream().findFirst();
    }

    public boolean atenderReporte(long reporte, String estado) {
        return jdbc.update("UPDATE reporte SET estado=? WHERE id=? AND estado='PENDIENTE'", estado, reporte) == 1;
    }

    public List<Map<String, Object>> usuarios(long desplazamiento, int limite) {
        return jdbc.queryForList("""
                SELECT u.id,u.nombre,u.correo,p.nombre programa,u.fecha_registro,u.estado
                FROM usuario u JOIN programa_academico p ON p.id=u.programa_id
                ORDER BY u.fecha_registro DESC,u.id LIMIT ? OFFSET ?
                """, limite, desplazamiento);
    }
}
