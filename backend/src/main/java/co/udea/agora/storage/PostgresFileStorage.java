package co.udea.agora.storage;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.file-storage", havingValue = "postgres", matchIfMissing = true)
public class PostgresFileStorage implements FileStorage {

    private final JdbcTemplate jdbc;

    public PostgresFileStorage(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void guardar(Long materialId, byte[] contenido) {
        jdbc.update("INSERT INTO material_archivo(material_id,contenido) VALUES (?,?)",
                materialId, contenido);
    }

    @Override
    public byte[] obtener(Long materialId) {
        return jdbc.query("SELECT contenido FROM material_archivo WHERE material_id=?",
                (rs, fila) -> rs.getBytes("contenido"), materialId)
                .stream().findFirst().orElse(null);
    }
}
