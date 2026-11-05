package co.udea.agora.repository;

import co.udea.agora.model.Usuario;
import java.util.UUID;
import java.util.Optional;

public interface UsuarioRepository {
    Optional<Usuario> buscarPorCorreo(String correo);
    Optional<Usuario> buscarPorId(UUID id);
    void registrar(String nombre, String correo, String contrasenaHash, Long programaId, UUID id);
    void registrarFallo(UUID id, int intentos, java.time.OffsetDateTime bloqueadoHasta);
    void reiniciarIntentos(UUID id);
}
