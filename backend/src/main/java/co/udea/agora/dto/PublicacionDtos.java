package co.udea.agora.dto;

import co.udea.agora.model.Publicacion;
import java.util.UUID;

public final class PublicacionDtos {
    private PublicacionDtos() {}
    public record Crear(String titulo, String contenido, String categoria, java.util.Map<String,String> atributos, String imagen) {}
    public record Autor(UUID id, String nombre) {}
    public record Resumen(Long id, Autor autor, String categoria, String titulo, String area, String estadoProyecto, String fecha, String extracto, int totalComentarios) {}
    public record Detalle(Long id, Autor autor, String categoria, String titulo, String contenido, String fecha, boolean esMia, java.util.Map<String,String> atributos, String imagen) {}
    public record Pagina(java.util.List<Resumen> items, boolean hayMas) {}
    public record Comentario(Long id, Autor autor, String contenido, String fecha) {}
    public static Resumen resumen(Publicacion p) {
        String extracto = p.contenido().length() > 220 ? p.contenido().substring(0, 220) : p.contenido();
        return new Resumen(p.id(), new Autor(p.autorId(), p.autorNombre()), p.categoria(), p.titulo(), p.atributos().get("area"), p.atributos().get("estado"), p.fecha(), extracto, p.totalComentarios());
    }
    public static Detalle detalle(Publicacion p) {
        return new Detalle(p.id(), new Autor(p.autorId(), p.autorNombre()), p.categoria(), p.titulo(), p.contenido(), p.fecha(), p.esMia(), p.atributos(), p.imagen());
    }
}
