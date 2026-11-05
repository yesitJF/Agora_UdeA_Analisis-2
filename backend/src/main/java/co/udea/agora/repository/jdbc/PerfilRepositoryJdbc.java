package co.udea.agora.repository.jdbc;

import co.udea.agora.repository.PerfilRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PerfilRepositoryJdbc implements PerfilRepository {
    private final JdbcTemplate jdbc;
    public PerfilRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Optional<Perfil> buscar(UUID id) {
        return jdbc.query("""
                SELECT u.id,u.nombre,u.programa_id,p.nombre programa,pr.semestre,pr.descripcion,
                       pr.foto,pr.foto_tipo,
                       COALESCE(string_agg(pi.interes, '||' ORDER BY pi.interes), '') intereses
                FROM usuario u JOIN programa_academico p ON p.id=u.programa_id
                LEFT JOIN perfil pr ON pr.usuario_id=u.id
                LEFT JOIN perfil_interes pi ON pi.usuario_id=u.id
                WHERE u.id=? GROUP BY u.id,u.nombre,u.programa_id,p.nombre,pr.semestre,pr.descripcion,pr.foto,pr.foto_tipo
                """, (rs, row) -> new Perfil(UUID.fromString(rs.getString("id")), rs.getString("nombre"),
                        rs.getLong("programa_id"), rs.getString("programa"), rs.getInt("semestre"),
                        rs.getString("descripcion"), separar(rs.getString("intereses")),
                        rs.getBytes("foto"), rs.getString("foto_tipo")), id).stream().findFirst();
    }
    private List<String> separar(String intereses) {
        if (intereses == null || intereses.isBlank()) return List.of();
        return List.of(intereses.split("\\|\\|"));
    }
    public void actualizar(UUID id, String nombre, Long programaId, int semestre, String descripcion,
                           List<String> intereses, byte[] foto, String fotoTipo) {
        jdbc.update("UPDATE usuario SET nombre=?, programa_id=? WHERE id=?", nombre, programaId, id);
        jdbc.update("INSERT INTO perfil(usuario_id,semestre,descripcion,foto,foto_tipo) VALUES (?,?,?,?,?) " +
                "ON CONFLICT (usuario_id) DO UPDATE SET semestre=EXCLUDED.semestre,descripcion=EXCLUDED.descripcion," +
                "foto=COALESCE(EXCLUDED.foto,perfil.foto),foto_tipo=COALESCE(EXCLUDED.foto_tipo,perfil.foto_tipo)",
                id, semestre, descripcion, foto, fotoTipo);
        jdbc.update("DELETE FROM perfil_interes WHERE usuario_id=?", id);
        for (String interes : intereses) {
            if (!interes.isBlank()) jdbc.update("INSERT INTO perfil_interes(usuario_id,interes) VALUES (?,?)",
                    id, interes.trim());
        }
    }
}
