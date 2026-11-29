package co.udea.agora.model;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ValidacionException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record Publicacion(Long id, UUID autorId, String autorNombre, String categoria,
                          String titulo, String contenido, String fecha, boolean esMia,
                          int totalComentarios, Map<String,String> atributos, String imagen) {

    public static void validar(String titulo, String contenido, String categoria) {
        Map<String, String> campos = new HashMap<>();
        if (titulo == null || titulo.isBlank()) {
            campos.put("titulo", "El título es obligatorio.");
        } else if (titulo.length() > Limites.PUBLICACION_TITULO_MAX) {
            campos.put("titulo", "El título no puede superar 100 caracteres.");
        }
        if (contenido == null || contenido.isBlank()) {
            campos.put("contenido", "El contenido es obligatorio.");
        }
        if (categoria == null || !Limites.CATEGORIAS_PUBLICACION.contains(categoria)) {
            campos.put("categoria", "La categoría no es válida.");
        }
        if (!campos.isEmpty()) {
            throw new ValidacionException(campos);
        }
    }
}
