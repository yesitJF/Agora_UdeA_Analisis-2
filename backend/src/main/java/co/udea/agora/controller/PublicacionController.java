package co.udea.agora.controller;

import co.udea.agora.config.Limites;
import co.udea.agora.dto.PublicacionDtos;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.ComentarioService;
import co.udea.agora.service.PublicacionService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionController {
    private final PublicacionService publicaciones;
    private final ComentarioService comentarios;
    public PublicacionController(PublicacionService publicaciones, ComentarioService comentarios) {
        this.publicaciones = publicaciones; this.comentarios = comentarios;
    }
    @GetMapping
    public PublicacionDtos.Pagina listar(@RequestParam(defaultValue = "") String categoria,
                                         @RequestParam(defaultValue = "") String q,
                                         @RequestParam(defaultValue = "false") boolean propias,
                                         @RequestParam(defaultValue = "false") boolean vigentes,
                                         @RequestParam(defaultValue = "") String area,
                                         @RequestParam(defaultValue = "") String estado,
                                         @RequestParam(defaultValue = "1") int pagina,
                                         @RequestParam(defaultValue = "" + Limites.PAGINA_PREDETERMINADA_TAMANO) int tamano) {
        var datos = publicaciones.listar(categoria, pagina, tamano, ContextoSeguridad.obtener().id(), q, propias, vigentes, area, estado);
        boolean hayMas = datos.size() > tamano;
        return new PublicacionDtos.Pagina(datos.stream().limit(tamano).map(PublicacionDtos::resumen).toList(), hayMas);
    }
    @PostMapping
    public ResponseEntity<PublicacionDtos.Detalle> crear(@RequestBody PublicacionDtos.Crear datos) {
        Long id = publicaciones.crear(ContextoSeguridad.obtener().id(), datos.titulo(), datos.contenido(), datos.categoria(), datos.atributos(), datos.imagen());
        return ResponseEntity.status(201).body(PublicacionDtos.detalle(publicaciones.buscar(id, ContextoSeguridad.obtener().id())));
    }
    @GetMapping("/{id}")
    public PublicacionDtos.Detalle buscar(@PathVariable Long id) {
        return PublicacionDtos.detalle(publicaciones.buscar(id, ContextoSeguridad.obtener().id()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        publicaciones.eliminar(id, ContextoSeguridad.obtener().id()); return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/comentarios")
    public List<PublicacionDtos.Comentario> listarComentarios(@PathVariable Long id) {
        return comentarios.listar(id).stream().map(c -> new PublicacionDtos.Comentario(c.id(),
                new PublicacionDtos.Autor(c.autorId(), c.autorNombre()), c.contenido(), c.fecha())).toList();
    }
    @PostMapping("/{id}/comentarios")
    public ResponseEntity<PublicacionDtos.Comentario> crearComentario(@PathVariable Long id,
                                                                        @RequestBody java.util.Map<String, String> datos) {
        Long comentarioId = comentarios.crear(id, ContextoSeguridad.obtener().id(), datos.get("contenido"));
        var comentario = comentarios.listar(id).stream().filter(c -> c.id().equals(comentarioId)).findFirst().orElseThrow();
        return ResponseEntity.status(201).body(new PublicacionDtos.Comentario(comentario.id(),
                new PublicacionDtos.Autor(comentario.autorId(), comentario.autorNombre()),
                comentario.contenido(), comentario.fecha()));
    }
}
