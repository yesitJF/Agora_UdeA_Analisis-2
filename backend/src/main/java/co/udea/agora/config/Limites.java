package co.udea.agora.config;

import java.util.List;

public final class Limites {

    public static final int CONTRASENA_MIN = 8;
    public static final int PUBLICACION_TITULO_MAX = 100;
    public static final int COMENTARIO_MAX = 500;
    public static final int PERFIL_DESCRIPCION_MAX = 300;
    public static final int COMUNIDAD_DESCRIPCION_MAX = 300;
    public static final int INTENTOS_MAX = 5;
    public static final int BLOQUEO_MINUTOS = 15;
    public static final List<String> CATEGORIAS_PUBLICACION =
            List.of("General", "Académico", "Anuncio", "Proyecto", "Producto o servicio");
    public static final List<String> TIPOS_ARCHIVO_MATERIAL =
            List.of("application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private Limites() {
    }
}
