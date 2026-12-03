package co.udea.agora.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ModeracionRepository {
    Optional<UUID> bloquearAutorActivo(long publicacion);
    boolean crearReporte(long publicacion, UUID reportante, String motivo, String comentario);
    List<Map<String, Object>> pendientes();
    Optional<Long> bloquearPublicacionReportada(long reporte);
    boolean atenderReporte(long reporte, String estado);
    List<Map<String, Object>> usuarios(long desplazamiento, int limite);
}
