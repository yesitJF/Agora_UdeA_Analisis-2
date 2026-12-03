package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ValidacionException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

final class CamposPublicacion {
    private CamposPublicacion() {}

    static Map<String,String> validar(String categoria, Map<String,String> entrada, String imagen) {
        Map<String,String> datos = new LinkedHashMap<>();
        if (entrada != null) entrada.forEach((k,v) -> { if (v != null) datos.put(k,v.trim()); });
        var requeridos = switch (categoria) {
            case "Anuncio" -> List.of("tipo","vigencia");
            case "Proyecto" -> List.of("area","estado","perfiles");
            case "Producto o servicio" -> List.of("tipo","precio","contacto");
            default -> List.<String>of();
        };
        var permitidos = new HashSet<>(requeridos);
        if ("Anuncio".equals(categoria)) permitidos.add("contacto");
        datos.keySet().retainAll(permitidos);
        for (var campo : requeridos)
            if (datos.getOrDefault(campo,"").isBlank()) throw error(campo,"Completa este campo.");
        switch (categoria) {
            case "Anuncio" -> {
                opcion(datos,"tipo","Evento","Convocatoria","Semillero","Oportunidad académica");
                try {
                    var fecha = LocalDate.parse(datos.get("vigencia"));
                    if (fecha.isBefore(LocalDate.now(ZoneId.of("America/Bogota")))) throw error("vigencia","El anuncio ya venció.");
                } catch (java.time.format.DateTimeParseException e) { throw error("vigencia","Ingresa una fecha válida."); }
            }
            case "Proyecto" -> opcion(datos,"estado","Idea","En desarrollo","Finalizado");
            case "Producto o servicio" -> {
                opcion(datos,"tipo","Producto","Servicio");
                try {
                    if (new java.math.BigDecimal(datos.get("precio")).signum()<0) throw error("precio","El precio debe ser positivo o cero.");
                } catch (NumberFormatException e) { throw error("precio","Ingresa un precio válido."); }
            }
        }
        if (imagen != null) validarImagen(categoria, imagen);
        return datos;
    }

    private static void validarImagen(String categoria, String imagen) {
        var formatos = Map.of("data:image/jpeg;base64,", new byte[]{(byte)255,(byte)216,(byte)255},
                "data:image/png;base64,", new byte[]{(byte)137,80,78,71,13,10,26,10});
        int limite = Limites.IMAGEN_OFERTA_BYTES_MAX;
        if ("Producto o servicio".equals(categoria) && imagen.length() <= 30 + 4*((limite+2)/3)) {
            for (var formato : formatos.entrySet()) {
                if (!imagen.startsWith(formato.getKey())) continue;
                try {
                    byte[] bytes = Base64.getDecoder().decode(imagen.substring(formato.getKey().length()));
                    if (bytes.length <= limite && Arrays.equals(Arrays.copyOf(bytes,formato.getValue().length),formato.getValue())) return;
                } catch (IllegalArgumentException ignored) {}
            }
        }
        throw error("imagen","Selecciona una imagen JPG o PNG de máximo 5 MB.");
    }

    private static void opcion(Map<String,String> datos, String campo, String... opciones) {
        if (!List.of(opciones).contains(datos.get(campo))) throw error(campo,"Selecciona una opción válida.");
    }
    private static ValidacionException error(String campo, String mensaje) {
        return new ValidacionException(Map.of(campo,mensaje));
    }
}
