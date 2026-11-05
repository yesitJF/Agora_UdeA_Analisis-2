package co.udea.agora.repository.jdbc;

import co.udea.agora.model.Usuario;
import co.udea.agora.repository.UsuarioRepository;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepositoryJdbc implements UsuarioRepository {

    private final JdbcTemplate jdbc;

    public UsuarioRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private Usuario mapear(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        Timestamp bloqueado = rs.getTimestamp("bloqueado_hasta");
        return new Usuario(UUID.fromString(rs.getString("id")), rs.getString("nombre"),
                rs.getString("correo"), rs.getString("contrasena_hash"), rs.getLong("programa_id"),
                rs.getString("tipo"), rs.getString("estado"), rs.getInt("intentos_fallidos"),
                bloqueado == null ? null : bloqueado.toInstant().atOffset(java.time.ZoneOffset.UTC));
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return jdbc.query("SELECT * FROM usuario WHERE LOWER(correo)=LOWER(?)",
                this::mapear, correo).stream().findFirst();
    }

    public Optional<Usuario> buscarPorId(UUID id) {
        return jdbc.query("SELECT * FROM usuario WHERE id=?", this::mapear, id).stream().findFirst();
    }

    public void registrar(String nombre, String correo, String hash, Long programaId, UUID id) {
        jdbc.update("INSERT INTO usuario(id,nombre,correo,contrasena_hash,programa_id,tipo) VALUES (?,?,?,?,?,'ESTUDIANTE')",
                id, nombre, correo, hash, programaId);
        jdbc.update("INSERT INTO perfil(usuario_id) VALUES (?)", id);
    }

    public void registrarFallo(UUID id, int intentos, OffsetDateTime bloqueadoHasta) {
        jdbc.update("UPDATE usuario SET intentos_fallidos=?, bloqueado_hasta=? WHERE id=?",
                intentos, bloqueadoHasta == null ? null : Timestamp.from(bloqueadoHasta.toInstant()), id);
    }

    public void reiniciarIntentos(UUID id) {
        jdbc.update("UPDATE usuario SET intentos_fallidos=0,bloqueado_hasta=NULL WHERE id=?", id);
    }
}
