package co.udea.agora.repository.jdbc;

import co.udea.agora.model.Publicacion;
import co.udea.agora.repository.ComentarioRepository;
import co.udea.agora.repository.PublicacionRepository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class PublicacionRepositoryJdbc implements PublicacionRepository, ComentarioRepository {
    private final JdbcTemplate jdbc;
    public PublicacionRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Long crear(UUID autorId, String titulo, String contenido, String categoria) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement("""
                    INSERT INTO publicacion(autor_id,categoria_id,titulo,contenido)
                    SELECT ?,id,?,? FROM categoria WHERE nombre=?
                    """, new String[]{"id"});
            ps.setObject(1, autorId); ps.setString(2, titulo); ps.setString(3, contenido); ps.setString(4, categoria);
            return ps;
        }, key);
        return key.getKey().longValue();
    }
    private Publicacion mapear(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        return new Publicacion(rs.getLong("id"), UUID.fromString(rs.getString("autor_id")),
                rs.getString("autor_nombre"), rs.getString("categoria"), rs.getString("titulo"),
                rs.getString("contenido"), rs.getTimestamp("fecha").toInstant().toString(),
                rs.getBoolean("es_mia"), rs.getInt("total_comentarios"));
    }
    private String consultaBase() {
        return """
                SELECT p.id,p.autor_id,u.nombre autor_nombre,c.nombre categoria,p.titulo,p.contenido,
                p.fecha,(p.autor_id=? ) es_mia,COUNT(co.id) total_comentarios
                FROM publicacion p JOIN usuario u ON u.id=p.autor_id
                JOIN categoria c ON c.id=p.categoria_id LEFT JOIN comentario co ON co.publicacion_id=p.id
                WHERE p.estado='ACTIVA' %s GROUP BY p.id,u.nombre,c.nombre ORDER BY p.fecha DESC
                LIMIT ? OFFSET ?
                """;
    }
    public List<Publicacion> listar(String categoria, int pagina, int tamano, UUID usuarioId) {
        String filtro = categoria == null || categoria.isBlank() ? "" : " AND c.nombre=?";
        int offset = (pagina - 1) * tamano;
        if (filtro.isEmpty()) return jdbc.query(consultaBase().formatted(""), this::mapear, usuarioId, tamano, offset);
        return jdbc.query(consultaBase().formatted(filtro), this::mapear, usuarioId, categoria, tamano, offset);
    }
    public Optional<Publicacion> buscar(Long id, UUID usuarioId) {
        return jdbc.query("""
                SELECT p.id,p.autor_id,u.nombre autor_nombre,c.nombre categoria,p.titulo,p.contenido,
                p.fecha,(p.autor_id=? ) es_mia,COUNT(co.id) total_comentarios
                FROM publicacion p JOIN usuario u ON u.id=p.autor_id
                JOIN categoria c ON c.id=p.categoria_id LEFT JOIN comentario co ON co.publicacion_id=p.id
                WHERE p.estado='ACTIVA' AND p.id=?
                GROUP BY p.id,u.nombre,c.nombre
                """, this::mapear, usuarioId, id).stream().findFirst();
    }
    public boolean existe(Long id) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM publicacion WHERE id=? AND estado='ACTIVA')", Boolean.class, id));
    }
    public boolean esAutor(Long id, UUID autorId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM publicacion WHERE id=? AND autor_id=? AND estado='ACTIVA')", Boolean.class, id, autorId));
    }
    public void eliminar(Long id) { jdbc.update("UPDATE publicacion SET estado='ELIMINADA' WHERE id=?", id); }
    public List<ComentarioRepository.Comentario> listarComentarios(Long id) {
        return jdbc.query("SELECT co.id,co.autor_id,u.nombre autor_nombre,co.contenido,co.fecha FROM comentario co JOIN usuario u ON u.id=co.autor_id WHERE co.publicacion_id=? ORDER BY co.fecha",
                (rs, row) -> new ComentarioRepository.Comentario(rs.getLong("id"), UUID.fromString(rs.getString("autor_id")),
                        rs.getString("autor_nombre"), rs.getString("contenido"), rs.getTimestamp("fecha").toInstant().toString()), id);
    }
    public Long crearComentario(Long id, UUID autorId, String contenido) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement("INSERT INTO comentario(publicacion_id,autor_id,contenido) VALUES (?,?,?)", new String[]{"id"});
            ps.setLong(1, id); ps.setObject(2, autorId); ps.setString(3, contenido); return ps;
        }, key);
        return key.getKey().longValue();
    }
    @Override
    public List<Comentario> listar(Long publicacionId) {
        return listarComentarios(publicacionId);
    }
    @Override
    public Long crear(Long publicacionId, UUID autorId, String contenido) {
        return crearComentario(publicacionId, autorId, contenido);
    }
}
