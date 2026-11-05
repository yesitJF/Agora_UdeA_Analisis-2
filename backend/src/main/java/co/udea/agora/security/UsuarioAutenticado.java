package co.udea.agora.security;

import java.util.UUID;

public record UsuarioAutenticado(UUID id, String nombre, String tipo) {
}
