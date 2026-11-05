package co.udea.agora.controller;

import co.udea.agora.repository.ComunidadRepository;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.ComunidadService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comunidades")
public class ComunidadController {
    private final ComunidadService comunidades;
    public ComunidadController(ComunidadService comunidades) { this.comunidades = comunidades; }
    @GetMapping
    public List<ComunidadRepository.Comunidad> listar() {
        return comunidades.listar(ContextoSeguridad.obtener().id());
    }
    @PostMapping
    public ResponseEntity<ComunidadRepository.Comunidad> crear(@RequestBody CrearComunidad datos) {
        Long id = comunidades.crear(datos.nombre(), datos.descripcion(), datos.tipo(), ContextoSeguridad.obtener().id());
        return ResponseEntity.status(201).body(comunidades.listar(ContextoSeguridad.obtener().id()).stream()
                .filter(c -> c.id().equals(id)).findFirst().orElseThrow());
    }
    @PostMapping("/{id}/miembros")
    public ResponseEntity<Void> unirse(@PathVariable Long id) {
        comunidades.unirse(id, ContextoSeguridad.obtener().id());
        return ResponseEntity.noContent().build();
    }
    public record CrearComunidad(String nombre, String descripcion, String tipo) {}
}
