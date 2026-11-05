package co.udea.agora.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PerfilRepository {
    record Perfil(UUID id, String nombre, Long programaId, String programa, int semestre,
                  String descripcion, List<String> intereses, byte[] foto, String fotoTipo) {}
    Optional<Perfil> buscar(UUID usuarioId);
    void actualizar(UUID usuarioId, String nombre, Long programaId, int semestre,
                    String descripcion, List<String> intereses, byte[] foto, String fotoTipo);
}
