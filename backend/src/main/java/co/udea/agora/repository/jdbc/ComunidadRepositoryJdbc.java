package co.udea.agora.repository.jdbc;

import co.udea.agora.repository.ComunidadRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ComunidadRepositoryJdbc implements ComunidadRepository {
    private final JdbcTemplate jdbc;
    public ComunidadRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Comunidad> listar(UUID usuarioId) {
        return jdbc.query("""
                SELECT c.id,c.nombre,c.descripcion,c.tipo,COUNT(m2.usuario_id) total_miembros,
                       EXISTS(SELECT 1 FROM membresia m3 WHERE m3.comunidad_id=c.id AND m3.usuario_id=?) soy_miembro
                FROM comunidad c LEFT JOIN membresia m2 ON m2.comunidad_id=c.id
                GROUP BY c.id ORDER BY c.nombre
                """, (rs, row) -> new Comunidad(rs.getLong("id"), rs.getString("nombre"),
                        rs.getString("descripcion"), rs.getString("tipo"), rs.getInt("total_miembros"),
                        rs.getBoolean("soy_miembro")), usuarioId);
    }
    public Long crear(String nombre, String descripcion, String tipo, UUID creadorId) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement(
                    "INSERT INTO comunidad(nombre,descripcion,tipo) VALUES (?,?,?)", new String[]{"id"});
            ps.setString(1, nombre); ps.setString(2, descripcion); ps.setString(3, tipo); return ps;
        }, key);
        Long id = key.getKey().longValue();
        jdbc.update("INSERT INTO membresia(comunidad_id,usuario_id) VALUES (?,?)", id, creadorId);
        return id;
    }
    public void unirse(Long comunidadId, UUID usuarioId) {
        jdbc.update("INSERT INTO membresia(comunidad_id,usuario_id) VALUES (?,?) ON CONFLICT DO NOTHING",
                comunidadId, usuarioId);
    }
    public boolean existe(Long id) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM comunidad WHERE id=?)",
                Boolean.class, id));
    }
}
