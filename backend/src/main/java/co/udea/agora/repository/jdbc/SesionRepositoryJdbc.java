package co.udea.agora.repository.jdbc;

import co.udea.agora.repository.SesionRepository;
import co.udea.agora.security.UsuarioAutenticado;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SesionRepositoryJdbc implements SesionRepository {
    private final JdbcTemplate jdbc;
    public SesionRepositoryJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public void crear(String hash, UUID usuarioId, OffsetDateTime expiraEn) {
        jdbc.update("INSERT INTO sesion(token_hash,usuario_id,expira_en) VALUES (?,?,?)",
                hash, usuarioId, Timestamp.from(expiraEn.toInstant()));
    }
    public Optional<UsuarioAutenticado> buscarUsuarioActivo(String hash, OffsetDateTime ahora) {
        return jdbc.query("""
                SELECT u.id,u.nombre,u.tipo FROM sesion s JOIN usuario u ON u.id=s.usuario_id
                WHERE s.token_hash=? AND s.expira_en>? AND u.estado='ACTIVO'
                """, (rs, row) -> new UsuarioAutenticado(
                    UUID.fromString(rs.getString("id")), rs.getString("nombre"), rs.getString("tipo")),
                hash, Timestamp.from(ahora.toInstant())).stream().findFirst();
    }
    public void eliminar(String hash) { jdbc.update("DELETE FROM sesion WHERE token_hash=?", hash); }
}
