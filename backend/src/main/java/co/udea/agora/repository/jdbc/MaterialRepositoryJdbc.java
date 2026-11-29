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
    private static final String SELECT = """
            SELECT m.*, a.nombre asignatura, p.nombre programa, u.nombre autor_nombre
            FROM material_academico m JOIN asignatura a ON a.id=m.asignatura_id
            JOIN programa_academico p ON p.id=m.programa_id JOIN usuario u ON u.id=m.autor_id
            """;
    private Resumen resumen(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        return new Resumen(rs.getLong("id"),rs.getString("titulo"),rs.getString("tipo_archivo"),
                rs.getString("asignatura"),rs.getString("programa"),rs.getString("descripcion"),
                rs.getString("nombre_archivo"),rs.getLong("tamano_bytes"),rs.getObject("autor_id",UUID.class),
                rs.getString("autor_nombre"),rs.getTimestamp("fecha").toInstant().toString());
    }
    public Optional<Resumen> detalle(Long id) {
        return jdbc.query(SELECT+" WHERE m.id=?",this::resumen,id).stream().findFirst();
    }
    public boolean eliminar(Long id, UUID autorId) {
        return jdbc.update("DELETE FROM material_academico WHERE id=? AND autor_id=?",id,autorId)==1;
    }
    private static final String FILTROS = """
            WHERE (cast(? as bigint) IS NULL OR m.asignatura_id=?)
            AND (cast(? as bigint) IS NULL OR m.programa_id=?)
            AND (cast(? as uuid) IS NULL OR m.autor_id=?)
            """;
    public List<Resumen> listar(Long asignaturaId, Long programaId, UUID autorId, int pagina, int tamano) {
        return jdbc.query(SELECT+FILTROS+" ORDER BY m.fecha DESC,m.id DESC LIMIT ? OFFSET ?",this::resumen,
                asignaturaId,asignaturaId,programaId,programaId,autorId,autorId,tamano+1,(long)(pagina-1)*tamano);
    }
    public long contar(Long asignaturaId, Long programaId, UUID autorId) {
        return jdbc.queryForObject("SELECT count(*) FROM material_academico m "+FILTROS,Long.class,
                asignaturaId,asignaturaId,programaId,programaId,autorId,autorId);
    }
    public Optional<MaterialAcademico> buscar(Long id) {
        return jdbc.query("SELECT * FROM material_academico WHERE id=?", this::mapear, id)
                .stream().findFirst();
    }
}
