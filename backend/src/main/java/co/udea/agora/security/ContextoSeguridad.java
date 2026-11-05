package co.udea.agora.security;

public final class ContextoSeguridad {

    private static final ThreadLocal<UsuarioAutenticado> USUARIO = new ThreadLocal<>();

    private ContextoSeguridad() {
    }

    public static void establecer(UsuarioAutenticado usuario) {
        USUARIO.set(usuario);
    }

    public static UsuarioAutenticado obtener() {
        return USUARIO.get();
    }

    public static void limpiar() {
        USUARIO.remove();
    }
}
