package co.udea.agora.controller;

import co.udea.agora.config.Limites;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.ModeracionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ModeracionController {
    private final ModeracionService servicio;
    public ModeracionController(ModeracionService servicio) { this.servicio=servicio; }
    public record Reportar(String motivo,String comentario) {}
    @PostMapping("/publicaciones/{id}/reportes")
    @ResponseStatus(HttpStatus.CREATED)
    public void reportar(@PathVariable long id,@RequestBody Reportar datos) {
        servicio.reportar(id,ContextoSeguridad.obtener(),datos.motivo(),datos.comentario());
    }
    @GetMapping("/admin/reportes")
    public List<Map<String,Object>> pendientes() { return servicio.pendientes(ContextoSeguridad.obtener()); }
    @PostMapping("/admin/reportes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resolver(@PathVariable long id,@RequestParam boolean eliminar) {
        servicio.resolver(id,eliminar,ContextoSeguridad.obtener());
    }
    @GetMapping("/admin/usuarios")
    public Map<String,Object> usuarios(@RequestParam(defaultValue="1") int pagina) {
        var filas = servicio.usuarios(ContextoSeguridad.obtener(),pagina);
        return Map.of("items",filas.stream().limit(Limites.PAGINA_PREDETERMINADA_TAMANO).toList(),"hayMas",filas.size()>Limites.PAGINA_PREDETERMINADA_TAMANO);
    }
}
