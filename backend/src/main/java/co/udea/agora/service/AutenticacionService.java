package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.model.Usuario;
import co.udea.agora.repository.SesionRepository;
import co.udea.agora.repository.UsuarioRepository;
import co.udea.agora.security.PasswordHasher;
import co.udea.agora.security.UsuarioAutenticado;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionService {
    private final UsuarioRepository usuarios;
    private final SesionRepository sesiones;
    private final PasswordHasher passwordHasher;
    private final SecureRandom aleatorio = new SecureRandom();
    private final String dominio;
    private final long horasSesion;

    public AutenticacionService(UsuarioRepository usuarios, SesionRepository sesiones,
                                PasswordHasher passwordHasher,
                                @Value("${app.dominio-correo:udea.edu.co}") String dominio,
                                @Value("${app.sesion-horas:8}") long horasSesion) {
        this.usuarios = usuarios;
        this.sesiones = sesiones;
        this.passwordHasher = passwordHasher;
        this.dominio = dominio;
        this.horasSesion = horasSesion;
    }
    public void registrar(String nombre, String correo, Long programaId, String contrasena) {
        var campos = new HashMap<String, String>();
        if (nombre == null || nombre.isBlank()) campos.put("nombreCompleto", "El nombre es obligatorio.");
        if (correo == null || !correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") ||
                !correo.toLowerCase().endsWith("@" + dominio.toLowerCase())) campos.put("correo", "Usa un correo institucional válido.");
        if (programaId == null) campos.put("programaId", "El programa es obligatorio.");
        if (contrasena == null || contrasena.length() < Limites.CONTRASENA_MIN) campos.put("contrasena", "La contraseña debe tener mínimo 8 caracteres.");
        if (!campos.isEmpty()) throw new ValidacionException(campos);
        if (usuarios.buscarPorCorreo(correo).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "CORREO_DUPLICADO", "El correo ya está registrado.");
        usuarios.registrar(nombre.trim(), correo.trim(), passwordHasher.hash(contrasena), programaId, UUID.randomUUID());
    }
    public LoginResult login(String correo, String contrasena) {
        Usuario usuario = usuarios.buscarPorCorreo(correo == null ? "" : correo).orElseThrow(
                () -> new ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "Las credenciales no son válidas."));
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        if ("SUSPENDIDO".equals(usuario.estado())) throw new ApiException(HttpStatus.FORBIDDEN, "CUENTA_SUSPENDIDA", "La cuenta está suspendida.");
        if (usuario.estaBloqueado(ahora)) throw new ApiException(HttpStatus.LOCKED, "CUENTA_BLOQUEADA", "La cuenta está bloqueada temporalmente.");
        if (!passwordHasher.matches(contrasena == null ? "" : contrasena, usuario.contrasenaHash())) {
            int intentos = usuario.intentosFallidos() + 1;
            OffsetDateTime bloqueo = intentos >= Limites.INTENTOS_MAX ? ahora.plusMinutes(Limites.BLOQUEO_MINUTOS) : null;
            usuarios.registrarFallo(usuario.id(), intentos, bloqueo);
            if (bloqueo != null) throw new ApiException(HttpStatus.LOCKED, "CUENTA_BLOQUEADA", "La cuenta quedó bloqueada durante 15 minutos.");
            throw new ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "Las credenciales no son válidas.");
        }
        usuarios.reiniciarIntentos(usuario.id());
        byte[] bytes = new byte[32]; aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesiones.crear(hash(token), usuario.id(), ahora.plusHours(horasSesion));
        return new LoginResult(token, new UsuarioAutenticado(usuario.id(), usuario.nombre(), usuario.tipo()));
    }
    public void logout(String token) { if (token != null) sesiones.eliminar(hash(token)); }
    public UsuarioAutenticado autenticar(String token) {
        if (token == null || token.isBlank()) throw new ApiException(HttpStatus.UNAUTHORIZED, "SESION_REQUERIDA", "Debes iniciar sesión.");
        return sesiones.buscarUsuarioActivo(hash(token), OffsetDateTime.now(ZoneOffset.UTC)).orElseThrow(
                () -> new ApiException(HttpStatus.UNAUTHORIZED, "SESION_INVALIDA", "La sesión no es válida."));
    }
    private String hash(String valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException excepcion) { throw new IllegalStateException("SHA-256 no disponible", excepcion); }
    }
    public record LoginResult(String token, UsuarioAutenticado usuario) {}
}
