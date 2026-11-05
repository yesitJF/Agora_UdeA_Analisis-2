package co.udea.agora.controller;

import co.udea.agora.dto.AuthDtos;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.AutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AutenticacionService autenticacion;
    public AuthController(AutenticacionService autenticacion) { this.autenticacion = autenticacion; }
    @PostMapping("/registro")
    public ResponseEntity<Void> registrar(@RequestBody AuthDtos.Registro datos) {
        autenticacion.registrar(datos.nombreCompleto(), datos.correo(), datos.programaId(), datos.contrasena());
        return ResponseEntity.status(201).build();
    }
    @PostMapping("/login")
    public AuthDtos.RespuestaLogin login(@RequestBody AuthDtos.Login datos) {
        var resultado = autenticacion.login(datos.correo(), datos.contrasena());
        return new AuthDtos.RespuestaLogin(resultado.token(),
                new AuthDtos.UsuarioSesion(resultado.usuario().id(), resultado.usuario().nombre(), resultado.usuario().tipo()));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest solicitud) {
        String encabezado = solicitud.getHeader("Authorization");
        autenticacion.logout(encabezado != null && encabezado.startsWith("Bearer ") ? encabezado.substring(7) : null);
        return ResponseEntity.noContent().build();
    }
}
