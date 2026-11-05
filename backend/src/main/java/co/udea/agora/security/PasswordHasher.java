package co.udea.agora.security;

public interface PasswordHasher {

    String hash(String contrasena);

    boolean matches(String contrasena, String hash);
}
