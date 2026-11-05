package co.udea.agora.repository.jdbc;

import co.udea.agora.repository.CatalogoRepository;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogoRepositoryJdbc implements CatalogoRepository {
    private final JdbcTemplate jdbc;
    public CatalogoRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Programa> listarProgramas() {
        return jdbc.query("SELECT id,nombre FROM programa_academico ORDER BY nombre",
                (rs, row) -> new Programa(rs.getLong("id"), rs.getString("nombre")));
    }
    public List<Asignatura> listarAsignaturas() {
        return jdbc.query("SELECT id,nombre,programa_id FROM asignatura ORDER BY nombre",
                (rs, row) -> new Asignatura(rs.getLong("id"), rs.getString("nombre"), rs.getLong("programa_id")));
    }
}
