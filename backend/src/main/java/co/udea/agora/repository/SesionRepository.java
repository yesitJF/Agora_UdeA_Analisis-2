package co.udea.agora.repository;

import co.udea.agora.security.UsuarioAutenticado;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.Optional;

public interface SesionRepository {
    void crear(String hash, UUID usuarioId, OffsetDateTime expiraEn);
    Optional<UsuarioAutenticado> buscarUsuarioActivo(String hash, OffsetDateTime ahora);
    void eliminar(String hash);
}
