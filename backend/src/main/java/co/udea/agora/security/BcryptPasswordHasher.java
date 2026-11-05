package co.udea.agora.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BcryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public String hash(String contrasena) {
        return bcrypt.encode(contrasena);
    }

    @Override
    public boolean matches(String contrasena, String hash) {
        return bcrypt.matches(contrasena, hash);
    }
}
