package co.udea.agora.config;

import java.util.List;

public final class Limites {

    public static final int MIB = 1024 * 1024;
    public static final int MATERIAL_BYTES_MAX = 20 * MIB;
    public static final int FOTO_BYTES_MAX = 2 * MIB;
    public static final int IMAGEN_OFERTA_BYTES_MAX = 5 * MIB;
    public static final int PAGINA_PREDETERMINADA_TAMANO = 10;
    public static final int PAGINA_TAMANO_MAX = 50;
    public static final int BUSQUEDA_MIN = 3;
    public static final int CONTRASENA_MIN = 8;
    public static final int PUBLICACION_TITULO_MAX = 100;
    public static final int COMENTARIO_MAX = 500;
    public static final int PERFIL_DESCRIPCION_MAX = 300;
    public static final int COMUNIDAD_DESCRIPCION_MAX = 300;
    public static final int INTENTOS_MAX = 5;
    public static final int BLOQUEO_MINUTOS = 15;
    public static final List<String> CATEGORIAS_PUBLICACION =
            List.of("General", "Académico", "Anuncio", "Proyecto", "Producto o servicio");
    private Limites() {
    }
}
