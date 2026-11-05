package co.udea.agora.security;

import co.udea.agora.service.AutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AutenticacionInterceptor implements HandlerInterceptor {
    private final AutenticacionService autenticacion;
    public AutenticacionInterceptor(AutenticacionService autenticacion) { this.autenticacion = autenticacion; }
    @Override
    public boolean preHandle(HttpServletRequest solicitud, HttpServletResponse respuesta, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(solicitud.getMethod())) return true;
        String ruta = solicitud.getRequestURI();
        boolean publica = ruta.equals("/api/salud") || ruta.equals("/api/auth/registro")
                || ruta.equals("/api/auth/login") || ruta.equals("/api/programas")
                || ruta.equals("/api/asignaturas") || ruta.matches("/api/usuarios/.+/foto");
        if (publica) return true;
        String encabezado = solicitud.getHeader("Authorization");
        String token = encabezado != null && encabezado.startsWith("Bearer ")
                ? encabezado.substring(7) : null;
        ContextoSeguridad.establecer(autenticacion.autenticar(token));
        return true;
    }
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        ContextoSeguridad.limpiar();
    }
}
