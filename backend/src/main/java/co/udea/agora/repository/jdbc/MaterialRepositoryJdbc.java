package co.udea.agora.repository.jdbc;

import co.udea.agora.model.MaterialAcademico;
import co.udea.agora.repository.MaterialRepository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class MaterialRepositoryJdbc implements MaterialRepository {
    private final JdbcTemplate jdbc;
    public MaterialRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Long crear(MaterialAcademico material) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement("""
                    INSERT INTO material_academico(autor_id,asignatura_id,programa_id,titulo,descripcion,
                    nombre_archivo,tipo_archivo,tamano_bytes) VALUES (?,?,?,?,?,?,?,?)
                    """, new String[]{"id"});
            ps.setObject(1, material.getAutorId()); ps.setLong(2, material.getAsignaturaId());
            ps.setLong(3, material.getProgramaId()); ps.setString(4, material.getTitulo());
            ps.setString(5, material.getDescripcion()); ps.setString(6, material.getNombreArchivo());
            ps.setString(7, material.getTipoArchivo()); ps.setLong(8, material.getTamanoBytes()); return ps;
        }, key);
        Long id = key.getKey().longValue();
        return id;
    }
    private MaterialAcademico mapear(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        Timestamp fecha = rs.getTimestamp("fecha");
        return MaterialAcademico.builder()
                .id(rs.getLong("id"))
                .autorId(UUID.fromString(rs.getString("autor_id")))
                .asignaturaId(rs.getLong("asignatura_id"))
                .programaId(rs.getLong("programa_id"))
                .titulo(rs.getString("titulo"))
                .descripcion(rs.getString("descripcion"))
                .nombreArchivo(rs.getString("nombre_archivo"))
                .tipoArchivo(rs.getString("tipo_archivo"))
                .tamanoBytes(rs.getLong("tamano_bytes"))
                .fecha(fecha.toInstant().atOffset(java.time.ZoneOffset.UTC))
                .build();
    }
    private String filtro(Long asignaturaId, Long programaId) {
        return (asignaturaId == null ? "" : " AND m.asignatura_id=?")
                + (programaId == null ? "" : " AND m.programa_id=?");
    }
    private Object[] parametros(Long asignaturaId, Long programaId) {
        return programaId == null && asignaturaId == null ? new Object[]{} :
                asignaturaId == null ? new Object[]{programaId} :
                programaId == null ? new Object[]{asignaturaId} : new Object[]{asignaturaId, programaId};
    }
    public List<Resumen> listar(Long asignaturaId, Long programaId, int pagina, int tamano) {
        String sql = """
                SELECT m.id,m.titulo,m.tipo_archivo,m.fecha,a.nombre asignatura,
                       u.id autor_id,u.nombre autor_nombre
                FROM material_academico m
                JOIN asignatura a ON a.id=m.asignatura_id
                JOIN usuario u ON u.id=m.autor_id
                WHERE 1=1 %s
                ORDER BY m.fecha DESC LIMIT ? OFFSET ?
                """.formatted(filtro(asignaturaId, programaId));
        Object[] base = parametros(asignaturaId, programaId);
        Object[] args = java.util.Arrays.copyOf(base, base.length + 2);
        args[base.length] = tamano; args[base.length + 1] = (pagina - 1) * tamano;
        return jdbc.query(sql, (rs, row) -> new Resumen(rs.getLong("id"), rs.getString("titulo"),
                rs.getString("tipo_archivo"), rs.getString("asignatura"),
                UUID.fromString(rs.getString("autor_id")), rs.getString("autor_nombre"),
                rs.getTimestamp("fecha").toInstant().toString()), args);
    }
    public long contar(Long asignaturaId, Long programaId) {
        String sql = "SELECT COUNT(*) FROM material_academico m WHERE 1=1 " + filtro(asignaturaId, programaId);
        return jdbc.queryForObject(sql, Long.class, parametros(asignaturaId, programaId));
    }
    public Optional<MaterialAcademico> buscar(Long id) {
        return jdbc.query("SELECT * FROM material_academico WHERE id=?", this::mapear, id)
                .stream().findFirst();
    }
}
