package co.udea.agora.controller;

import co.udea.agora.repository.PerfilRepository;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.PerfilService;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class PerfilController {
    private final PerfilService perfiles;
    public PerfilController(PerfilService perfiles) { this.perfiles = perfiles; }
    @GetMapping("/api/perfil/me")
    public RespuestaPerfil me() { return convertir(perfiles.buscar(ContextoSeguridad.obtener().id())); }
    @PutMapping(value = "/api/perfil/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RespuestaPerfil actualizar(@RequestParam String nombre, @RequestParam Long programaId,
                                      @RequestParam Integer semestre, @RequestParam(required = false) String intereses,
                                      @RequestParam(required = false) String descripcion,
                                      @RequestPart(required = false) MultipartFile foto) {
        return convertir(perfiles.actualizar(ContextoSeguridad.obtener().id(), nombre, programaId, semestre,
                intereses, descripcion, foto));
    }
    @GetMapping("/api/usuarios/{id}/foto")
    public ResponseEntity<ByteArrayResource> foto(@PathVariable UUID id) {
        PerfilRepository.Perfil perfil = perfiles.buscar(id);
        if (perfil.foto() == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(perfil.fotoTipo()))
                .contentLength(perfil.foto().length).body(new ByteArrayResource(perfil.foto()));
    }
    private RespuestaPerfil convertir(PerfilRepository.Perfil perfil) {
        return new RespuestaPerfil(perfil.id(), perfil.nombre(),
                perfil.foto() == null ? null : "/api/usuarios/" + perfil.id() + "/foto",
                new Programa(perfil.programaId(), perfil.programa()), perfil.semestre(),
                perfil.intereses(), perfil.descripcion());
    }
    public record Programa(Long id, String nombre) {}
    public record RespuestaPerfil(UUID id, String nombre, String fotoUrl, Programa programa,
                                  int semestre, java.util.List<String> intereses, String descripcion) {}
}
