package co.udea.agora.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Usuario(
        UUID id,
        String nombre,
        String correo,
        String contrasenaHash,
        Long programaId,
        String tipo,
        String estado,
        int intentosFallidos,
        OffsetDateTime bloqueadoHasta) {

    public boolean estaBloqueado(OffsetDateTime ahora) {
        return bloqueadoHasta != null && bloqueadoHasta.isAfter(ahora);
    }
}
