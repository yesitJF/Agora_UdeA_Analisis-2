package co.udea.agora.dto;

import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}
    public record Registro(String nombreCompleto, String correo, Long programaId, String contrasena) {}
    public record Login(String correo, String contrasena) {}
    public record UsuarioSesion(UUID id, String nombre, String tipo) {}
    public record RespuestaLogin(String token, UsuarioSesion usuario) {}
}
